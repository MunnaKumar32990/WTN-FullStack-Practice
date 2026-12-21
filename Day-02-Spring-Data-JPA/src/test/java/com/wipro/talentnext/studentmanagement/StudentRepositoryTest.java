package com.wipro.talentnext.studentmanagement;

import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * JPA repository tests: the built-in JpaRepository operations from
 * Exercise 1 (save, findAll, findById, deleteById) and the custom
 * derived queries from Exercise 2. Runs on H2 in MySQL compatibility
 * mode (see src/test/resources/application.properties).
 */
@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    private Student munna;
    private Student ananya;
    private Student rahul;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        munna = studentRepository.save(
                new Student("Munna Kumar", "CSE", "munna@example.com", 92.5));
        ananya = studentRepository.save(
                new Student("Ananya Sharma", "ECE", "ananya@example.com", 88.0));
        rahul = studentRepository.save(
                new Student("Rahul Verma", "CSE", "rahul@example.com", 91.0));
    }

    @Test
    void saveGeneratesIdAndPersistsStudent() {
        Student saved = studentRepository.save(
                new Student("Priya Nair", "IT", "priya@example.com", 90.0));

        assertThat(saved.getStudentId()).isNotNull();
        assertThat(studentRepository.findById(saved.getStudentId()))
                .isPresent()
                .get()
                .extracting(Student::getStudentName)
                .isEqualTo("Priya Nair");
    }

    @Test
    void findAllReturnsEveryStudent() {
        List<Student> students = studentRepository.findAll();

        assertThat(students).hasSize(3)
                .extracting(Student::getStudentName)
                .containsExactlyInAnyOrder("Munna Kumar", "Ananya Sharma", "Rahul Verma");
    }

    @Test
    void findByIdReturnsStudentOrEmpty() {
        assertThat(studentRepository.findById(munna.getStudentId()))
                .isPresent()
                .get()
                .extracting(Student::getDepartment)
                .isEqualTo("CSE");

        assertThat(studentRepository.findById(999999L)).isEqualTo(Optional.empty());
    }

    @Test
    void deleteByIdRemovesStudent() {
        studentRepository.deleteById(rahul.getStudentId());

        assertThat(studentRepository.findById(rahul.getStudentId())).isEmpty();
        assertThat(studentRepository.count()).isEqualTo(2);
    }

    @Test
    void findByDepartmentReturnsMatchingStudents() {
        List<Student> cseStudents = studentRepository.findByDepartment("CSE");

        assertThat(cseStudents).hasSize(2)
                .extracting(Student::getStudentName)
                .containsExactlyInAnyOrder("Munna Kumar", "Rahul Verma");
        assertThat(studentRepository.findByDepartment("MECH")).isEmpty();
    }

    @Test
    void findByStudentNameReturnsMatchingStudents() {
        List<Student> result = studentRepository.findByStudentName("Ananya Sharma");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStudentId()).isEqualTo(ananya.getStudentId());
        assertThat(studentRepository.findByStudentName("Nobody")).isEmpty();
    }

    @Test
    void findByMarksGreaterThanReturnsOnlyHigherMarks() {
        List<Student> result = studentRepository.findByMarksGreaterThan(90);

        assertThat(result).hasSize(2)
                .extracting(Student::getStudentName)
                .containsExactlyInAnyOrder("Munna Kumar", "Rahul Verma");
        // Strictly greater than: 92.5 itself is not included for 92.5.
        assertThat(studentRepository.findByMarksGreaterThan(92.5)).isEmpty();
    }
}
