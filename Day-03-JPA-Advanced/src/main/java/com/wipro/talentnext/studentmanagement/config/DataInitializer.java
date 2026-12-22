package com.wipro.talentnext.studentmanagement.config;

import com.wipro.talentnext.studentmanagement.model.Address;
import com.wipro.talentnext.studentmanagement.model.Course;
import com.wipro.talentnext.studentmanagement.model.Department;
import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.repository.CourseRepository;
import com.wipro.talentnext.studentmanagement.repository.DepartmentRepository;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Seeds departments, courses and 8 students (with addresses and course
 * enrolments) the first time the application runs against an empty
 * students table, so pagination, sorting, relationships and JPQL can
 * all be demonstrated immediately. Existing data is never overwritten.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;

    public DataInitializer(StudentRepository studentRepository,
                           DepartmentRepository departmentRepository,
                           CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (studentRepository.count() > 0) {
            return;
        }

        Department cse = departmentRepository.save(new Department("CSE"));
        Department ece = departmentRepository.save(new Department("ECE"));
        Department mech = departmentRepository.save(new Department("MECH"));

        Course java = courseRepository.save(new Course("Java Programming", 4));
        Course springBoot = courseRepository.save(new Course("Spring Boot", 4));
        Course dbms = courseRepository.save(new Course("DBMS", 3));
        Course dataStructures = courseRepository.save(new Course("Data Structures", 4));

        Student munna = new Student("Munna Kumar", "munna@example.com", 92.5, cse,
                new Address("Hyderabad", "Telangana", "500001"));
        munna.setCourses(List.of(springBoot, dbms));

        Student ananya = new Student("Ananya Sharma", "ananya@example.com", 88.0, ece,
                new Address("Chennai", "Tamil Nadu", "600001"));
        ananya.setCourses(List.of(java));

        Student rahul = new Student("Rahul Verma", "rahul@example.com", 91.0, cse,
                new Address("Pune", "Maharashtra", "411001"));
        rahul.setCourses(List.of(java, springBoot));

        Student priya = new Student("Priya Nair", "priya@example.com", 95.0, cse,
                new Address("Bengaluru", "Karnataka", "560001"));
        priya.setCourses(List.of(dbms, dataStructures));

        Student arjun = new Student("Arjun Singh", "arjun@example.com", 76.0, mech,
                new Address("Delhi", "Delhi", "110001"));
        arjun.setCourses(List.of(dbms));

        Student sneha = new Student("Sneha Reddy", "sneha@example.com", 89.0, ece,
                new Address("Kochi", "Kerala", "682001"));
        sneha.setCourses(List.of(java, springBoot));

        Student kiran = new Student("Kiran Patel", "kiran@example.com", 82.0, mech,
                new Address("Jaipur", "Rajasthan", "302001"));
        kiran.setCourses(List.of(dataStructures));

        Student divya = new Student("Divya Rao", "divya@example.com", 90.5, cse,
                new Address("Hyderabad", "Telangana", "500002"));
        divya.setCourses(List.of(springBoot));

        studentRepository.saveAll(List.of(
                munna, ananya, rahul, priya, arjun, sneha, kiran, divya));
    }
}
