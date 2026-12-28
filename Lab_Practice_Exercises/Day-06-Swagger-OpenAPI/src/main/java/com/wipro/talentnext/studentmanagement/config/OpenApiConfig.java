package com.wipro.talentnext.studentmanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI document metadata shown at the top of Swagger UI:
 * title, description, version, contact and server URL.
 *
 * <p>Swagger UI: http://localhost:8080/swagger-ui.html<br>
 * OpenAPI JSON: http://localhost:8080/v3/api-docs</p>
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentManagementOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Management API")
                        .description("REST API for managing students, built with Spring Boot, "
                                + "Spring Data JPA and MySQL. Covers CRUD operations with "
                                + "validation and standard error responses.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Munna Kumar")
                                .email("munna@example.com"))
                        .license(new License()
                                .name("Wipro TalentNext Lab Practice")))
                .servers(List.of(new Server()
                        .url("http://localhost:8080")
                        .description("Local development server")));
    }
}
