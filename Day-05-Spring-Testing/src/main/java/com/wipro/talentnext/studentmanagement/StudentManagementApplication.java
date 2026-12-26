package com.wipro.talentnext.studentmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Day 05 - Spring Testing and Mocking: JUnit tests for the service
 * layer, Mockito for mocking the repository, and MockMvc tests for
 * the REST endpoints, on the MySQL database studentdb.
 */
@SpringBootApplication
public class StudentManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentManagementApplication.class, args);
    }
}
