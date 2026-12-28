package com.wipro.talentnext.studentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Student microservice (port 8081, database studentdb).
 * Registers with Eureka as "student-service" and calls the
 * course-service through an OpenFeign client, so no host or port
 * of the course-service is hard-coded here.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class StudentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentServiceApplication.class, args);
    }
}
