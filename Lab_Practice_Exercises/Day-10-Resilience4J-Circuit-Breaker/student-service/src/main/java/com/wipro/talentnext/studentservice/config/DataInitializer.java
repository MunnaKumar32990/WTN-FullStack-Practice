package com.wipro.talentnext.studentservice.config;

import com.wipro.talentnext.studentservice.model.Student;
import com.wipro.talentnext.studentservice.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/** Seeds sample students on first startup. */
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
