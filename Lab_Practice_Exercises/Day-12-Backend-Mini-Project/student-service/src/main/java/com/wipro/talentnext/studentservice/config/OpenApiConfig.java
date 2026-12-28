package com.wipro.talentnext.studentservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI document details shown in Swagger UI (/swagger-ui.html). */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Service API")
                        .description("Student registration and enrolment endpoints of the Student Management Microservices application.")
                        .version("1.0.0")
                        .contact(new Contact().name("Munna Kumar")))
                .addServersItem(new Server()
                        .url("http://localhost:8081")
                        .description("Local student-service"));
    }
}
