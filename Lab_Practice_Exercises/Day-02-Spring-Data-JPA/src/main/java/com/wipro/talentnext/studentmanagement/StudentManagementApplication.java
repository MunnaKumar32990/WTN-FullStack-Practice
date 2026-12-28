package com.wipro.talentnext.studentmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 02 - Spring Data JPA and Database Connectivity.
 *
 * Entry point of the Student Management application. Unlike Day 01
 * (in-memory storage), students are now persisted in the MySQL
 * database {@code studentdb} through Spring Data JPA.
 */
@SpringBootApplication
public class StudentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApplication.class, args);
    }
}
