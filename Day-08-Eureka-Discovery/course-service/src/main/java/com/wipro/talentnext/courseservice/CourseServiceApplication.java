package com.wipro.talentnext.courseservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Course microservice (port 8082, database coursedb).
 * Split out of the Student Management monolith on Day 08; it owns
 * course data and serves it to other services over REST.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class CourseServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CourseServiceApplication.class, args);
    }
}
