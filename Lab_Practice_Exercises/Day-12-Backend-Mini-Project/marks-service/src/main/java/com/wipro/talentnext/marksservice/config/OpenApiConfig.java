package com.wipro.talentnext.marksservice.config;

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
                        .title("Marks Service API")
                        .description("Marks management and consumed student-event endpoints of the Student Management Microservices application.")
                        .version("1.0.0")
                        .contact(new Contact().name("Munna Kumar")))
                .addServersItem(new Server()
                        .url("http://localhost:8083")
                        .description("Local marks-service"));
    }
}
