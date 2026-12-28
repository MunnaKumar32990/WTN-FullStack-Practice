package com.wipro.talentnext.studentmanagement.config;

import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seeds two sample students the first time the application runs against
 * an empty {@code students} table, so the records can be verified in
 * MySQL straight away (Exercise 3). Existing data is never overwritten.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final StudentRepository studentRepository;

    public DataInitializer(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    public void run(String... args) {
        if (studentRepository.count() == 0) {
            studentRepository.saveAll(List.of(
                    new Student("Munna Kumar", "CSE", "munna@example.com", 92.5),
                    new Student("Ananya Sharma", "ECE", "ananya@example.com", 88.0)
            ));
        }
    }
}
