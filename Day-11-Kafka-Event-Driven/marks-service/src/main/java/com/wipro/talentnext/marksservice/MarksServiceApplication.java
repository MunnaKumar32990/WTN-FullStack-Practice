package com.wipro.talentnext.marksservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Marks microservice (port 8083, database marksdb).
 * Owns the marks data and registers with Eureka as "marks-service".
 * studentId is only a reference value - student data lives in the
 * student-service, so there is no cross-service foreign key.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class MarksServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MarksServiceApplication.class, args);
    }
}
