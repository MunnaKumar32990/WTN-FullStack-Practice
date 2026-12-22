package com.wipro.talentnext.studentmanagement;

import com.wipro.talentnext.studentmanagement.model.Address;
import com.wipro.talentnext.studentmanagement.model.Course;
import com.wipro.talentnext.studentmanagement.model.Department;
import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.repository.CourseRepository;
import com.wipro.talentnext.studentmanagement.repository.DepartmentRepository;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Day 03 repository tests: pagination, sorting, all three entity
 * relationships and every custom JPQL query. Runs on H2 in MySQL
 * compatibility mode; the application itself targets MySQL.
 */
@DataJpaTest
class StudentRepositoryAdvancedTest {

    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private EntityManager entityManager;

    private Department cse;
    private Course springBoot;

    @BeforeEach
    void setUp() {
        cse = departmentRepository.save(new Department("CSE"));
        Department ece = departmentRepository.save(new Department("ECE"));
        Department mech = departmentRepository.save(new Department("MECH"));

        Course java = courseRepository.save(new Course("Java Programming", 4));
        springBoot = courseRepository.save(new Course("Spring Boot", 4));
        Course dbms = courseRepository.save(new Course("DBMS", 3));

        save("Munna Kumar", 92.5, cse, "Hyderabad", List.of(springBoot, dbms));
        save("Ananya Sharma", 88.0, ece, "Chennai", List.of(java));
        save("Rahul Verma", 91.0, cse, "Pune", List.of(java, springBoot));
        save("Priya Nair", 95.0, cse, "Bengaluru", List.of(dbms));
        save("Arjun Singh", 76.0, mech, "Delhi", List.of(dbms));
        save("Sneha Reddy", 89.0, ece, "Kochi", List.of(java));
        save("Kiran Patel", 82.0, mech, "Jaipur", List.of(java));
        save("Divya Rao", 90.5, cse, "Hyderabad", List.of(springBoot));
        entityManager.flush();
        entityManager.clear();
    }

    private Student save(String name, double marks, Department department,
                         String city, List<Course> courses) {
        Student student = new Student(name,
                name.toLowerCase().replace(' ', '.') + "@example.com",
                marks, department, new Address(city, "State", "500001"));
        student.setCourses(courses);
        return studentRepository.save(student);
    }

    // --- Exercise 1: pagination and sorting ---

    @Test
    void paginationReturnsStudentsPageByPage() {
        Page<Student> firstPage = studentRepository.findAll(PageRequest.of(0, 2));
        Page<Student> lastPage = studentRepository.findAll(PageRequest.of(3, 2));

        assertThat(firstPage.getContent()).hasSize(2);
        assertThat(firstPage.getTotalElements()).isEqualTo(8);
        assertThat(firstPage.getTotalPages()).isEqualTo(4);
        assertThat(firstPage.isFirst()).isTrue();
        assertThat(lastPage.getContent()).hasSize(2);
        assertThat(lastPage.isLast()).isTrue();
    }

    @Test
    void sortingByNameAndByMarks() {
        List<Student> byName = studentRepository.findAll(
                Sort.by(Sort.Direction.ASC, "studentName"));
        assertThat(byName).extracting(Student::getStudentName)
                .containsExactly("Ananya Sharma", "Arjun Singh", "Divya Rao",
                        "Kiran Patel", "Munna Kumar", "Priya Nair",
                        "Rahul Verma", "Sneha Reddy");

        List<Student> byMarks = studentRepository.findAll(
                Sort.by(Sort.Direction.DESC, "marks"));
        assertThat(byMarks.get(0).getStudentName()).isEqualTo("Priya Nair");
        assertThat(byMarks.get(7).getStudentName()).isEqualTo("Arjun Singh");
        assertThat(byMarks).extracting(Student::getMarks)
                .containsExactly(95.0, 92.5, 91.0, 90.5, 89.0, 88.0, 82.0, 76.0);
    }

    // --- Exercise 2: relationships ---

    @Test
    void oneToOneAddressIsSavedAndLoadedWithStudent() {
        Student munna = studentRepository.findStudentsByDepartmentName("CSE").stream()
                .filter(s -> s.getStudentName().equals("Munna Kumar"))
                .findFirst().orElseThrow();

        assertThat(munna.getAddress()).isNotNull();
        assertThat(munna.getAddress().getCity()).isEqualTo("Hyderabad");
        assertThat(munna.getAddress().getAddressId()).isNotNull();
    }

    @Test
    void oneToManyDepartmentHasItsStudents() {
        Department department = departmentRepository.findById(cse.getDepartmentId()).orElseThrow();

        assertThat(department.getStudents()).hasSize(4)
                .extracting(Student::getStudentName)
                .containsExactlyInAnyOrder("Munna Kumar", "Rahul Verma", "Priya Nair", "Divya Rao");
    }

    @Test
    void manyToManyStudentCoursesThroughJoinTable() {
        Student munna = studentRepository.findAll().stream()
                .filter(s -> s.getStudentName().equals("Munna Kumar"))
                .findFirst().orElseThrow();
        assertThat(munna.getCourses()).extracting(Course::getCourseName)
                .containsExactlyInAnyOrder("Spring Boot", "DBMS");

        Course course = courseRepository.findById(springBoot.getCourseId()).orElseThrow();
        assertThat(course.getStudents()).hasSize(3)
                .extracting(Student::getStudentName)
                .containsExactlyInAnyOrder("Munna Kumar", "Rahul Verma", "Divya Rao");
    }

    // --- Exercise 3: JPQL ---

    @Test
    void jpqlMarksGreaterThan() {
        List<Student> result = studentRepository.findStudentsWithMarksGreaterThan(90);

        assertThat(result).extracting(Student::getStudentName)
                .containsExactly("Priya Nair", "Munna Kumar", "Rahul Verma", "Divya Rao");
    }

    @Test
    void jpqlByDepartmentName() {
        List<Student> result = studentRepository.findStudentsByDepartmentName("ECE");

        assertThat(result).extracting(Student::getStudentName)
                .containsExactly("Ananya Sharma", "Sneha Reddy");
    }

    @Test
    void jpqlAverageMarks() {
        Double average = studentRepository.findAverageMarks();

        // (92.5 + 88 + 91 + 95 + 76 + 89 + 82 + 90.5) / 8 = 88.0
        assertThat(average).isEqualTo(88.0);
    }

    @Test
    void jpqlTopStudents() {
        List<Student> top3 = studentRepository.findTopStudents(PageRequest.of(0, 3));

        assertThat(top3).extracting(Student::getStudentName)
                .containsExactly("Priya Nair", "Munna Kumar", "Rahul Verma");
    }
}
