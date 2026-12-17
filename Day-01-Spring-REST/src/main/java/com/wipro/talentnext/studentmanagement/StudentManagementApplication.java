package com.wipro.talentnext.studentmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 01 - Spring REST API Fundamentals.
 *
 * Entry point of the Student Management application. The
 * {@code @SpringBootApplication} annotation enables auto-configuration,
 * component scanning and Spring Boot configuration in one annotation.
 */
@SpringBootApplication
public class StudentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApplication.class, args);
    }
}
