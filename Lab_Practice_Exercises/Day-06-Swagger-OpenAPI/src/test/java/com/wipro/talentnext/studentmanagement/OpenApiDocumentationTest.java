package com.wipro.talentnext.studentmanagement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Day 06 tests: the OpenAPI document and Swagger UI are served and
 * describe the Student Management API correctly.
 */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /v3/api-docs returns the OpenAPI document with API info")
    void apiDocsReturnsInfo() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").value(containsString("3.")))
                .andExpect(jsonPath("$.info.title").value("Student Management API"))
                .andExpect(jsonPath("$.info.version").value("1.0.0"))
                .andExpect(jsonPath("$.info.contact.name").value("Munna Kumar"));
    }

    @Test
    @DisplayName("OpenAPI document lists every student endpoint")
    void apiDocsListsEndpoints() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/students'].get.summary")
                        .value("Get all students"))
                .andExpect(jsonPath("$.paths['/students'].post.summary")
                        .value("Create a student"))
                .andExpect(jsonPath("$.paths['/students/{id}'].get.summary")
                        .value("Get a student by id"))
                .andExpect(jsonPath("$.paths['/students/{id}'].put.summary")
                        .value("Update a student"))
                .andExpect(jsonPath("$.paths['/students/{id}'].delete.summary")
                        .value("Delete a student"));
    }

    @Test
    @DisplayName("OpenAPI document describes success and error responses")
    void apiDocsDescribesResponses() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/students'].post.responses['201'].description")
                        .value("Student created"))
                .andExpect(jsonPath("$.paths['/students'].post.responses['400'].description")
                        .value("Validation failed"))
                .andExpect(jsonPath("$.paths['/students'].post.responses['409'].description")
                        .value("Duplicate email"))
                .andExpect(jsonPath("$.paths['/students/{id}'].get.responses['404'].description")
                        .value("Student not found"))
                .andExpect(jsonPath("$.components.schemas.StudentRequest"
                        + ".properties.marks.example").value(91.0));
    }

    @Test
    @DisplayName("Swagger UI page is served")
    void swaggerUiIsServed() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Swagger UI")));
    }
}
