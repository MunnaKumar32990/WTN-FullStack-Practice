package com.wipro.talentnext.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway: the single entry point for clients.
 *
 * All external requests come to this application on port 8080 and are
 * routed to the student, course and marks services using the routes
 * configured in application.yml. The gateway registers itself
 * with Eureka and resolves lb:// route URIs through the registry, so
 * it never needs hard-coded service host names or ports.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
