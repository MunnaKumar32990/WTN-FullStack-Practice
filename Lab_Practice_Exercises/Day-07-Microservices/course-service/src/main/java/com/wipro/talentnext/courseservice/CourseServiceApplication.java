package com.wipro.talentnext.courseservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Course microservice (port 8082, database coursedb).
 * Split out of the Student Management monolith on Day 07; it owns
 * course data and serves it to other services over REST.
 */
@SpringBootApplication
public class CourseServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class, args);
    }
}
