package com.wipro.talentnext.studentmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 04 - Exception Handling and REST API Validation: custom
 * exceptions, global handling with @ControllerAdvice, and Bean
 * Validation with @Valid, on the MySQL database studentdb.
 */
@SpringBootApplication
public class StudentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApplication.class, args);
    }
}
