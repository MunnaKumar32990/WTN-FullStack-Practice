package com.wipro.talentnext.studentservice;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Swagger/OpenAPI documentation and registration validation checks
 * for the mini-project. Runs on the in-memory test database; the
 * service itself uses MySQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /v3/api-docs returns the OpenAPI document")
    void apiDocsAreServed() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Student Service API"))
                .andExpect(jsonPath("$.paths['/students']").exists())
                .andExpect(jsonPath("$.paths['/students/{id}/enroll/{courseId}']").exists());
    }

    @Test
    @DisplayName("Swagger UI page is served")
    void swaggerUiIsServed() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Swagger UI")));
    }

    @Test
    @DisplayName("Registering with an invalid email returns 400")
    void invalidEmailIsRejected() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Test Student","department":"CSE",
                                 "email":"not-an-email","marks":80.0}"""))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Registering a duplicate email returns 409")
    void duplicateEmailIsRejected() throws Exception {
        // munna@example.com is seeded by DataInitializer.
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Munna Kumar","department":"CSE",
                                 "email":"munna@example.com","marks":92.5}"""))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}
