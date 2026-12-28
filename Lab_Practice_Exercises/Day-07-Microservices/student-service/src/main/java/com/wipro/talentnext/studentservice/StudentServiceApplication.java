package com.wipro.talentnext.studentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Student microservice (port 8081, database studentdb).
 * Split out of the Student Management monolith on Day 07; course
 * data now lives in the separate course-service.
 */
@SpringBootApplication
public class StudentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentServiceApplication.class, args);
    }
}
