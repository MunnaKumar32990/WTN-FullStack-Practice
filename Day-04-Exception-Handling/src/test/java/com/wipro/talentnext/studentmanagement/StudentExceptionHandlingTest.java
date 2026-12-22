package com.wipro.talentnext.studentmanagement;

import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tests for the Day 04 behaviour: every custom exception and every
 * validation rule, checked through the HTTP status and the standard
 * error response body produced by GlobalExceptionHandler.
 */
@SpringBootTest
@AutoConfigureMockMvc
class StudentExceptionHandlingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    private void createRahul() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Rahul Verma","department":"CSE",
                                 "email":"rahul@example.com","marks":91.0}
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void validStudentIsCreated() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Rahul Verma","department":"CSE",
                                 "email":"rahul@example.com","marks":91.0}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName").value("Rahul Verma"));
    }

    @Test
    void studentNotFoundReturns404WithErrorBody() throws Exception {
        mockMvc.perform(get("/students/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Student not found with id: 9999"))
                .andExpect(jsonPath("$.path").value("/students/9999"));
    }

    @Test
    void duplicateEmailReturns409() throws Exception {
        createRahul();

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Another Rahul","department":"ECE",
                                 "email":"rahul@example.com","marks":80.0}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Student already exists with email: rahul@example.com"));
    }

    @Test
    void marksAbove100FailsValidation() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Too Many Marks","department":"CSE",
                                 "email":"marks@example.com","marks":150.0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.marks")
                        .value("Marks must be between 0 and 100"));
    }

    @Test
    void negativeMarksFailsValidation() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Negative Marks","department":"CSE",
                                 "email":"negative@example.com","marks":-5.0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.marks")
                        .value("Marks must be between 0 and 100"));
    }

    @Test
    void emptyNameFailsValidation() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"","department":"CSE",
                                 "email":"noname@example.com","marks":70.0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.studentName")
                        .value("Student name cannot be empty"));
    }

    @Test
    void invalidEmailFailsValidation() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Bad Email","department":"CSE",
                                 "email":"not-an-email","marks":70.0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email")
                        .value("Email must be valid"));
    }

    @Test
    void multipleValidationErrorsAreReportedTogether() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"","department":"CSE",
                                 "email":"bad","marks":500.0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.studentName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.marks").exists());
    }

    @Test
    void updateAndDeleteOfMissingStudentReturn404() throws Exception {
        mockMvc.perform(put("/students/9998")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Ghost","department":"CSE",
                                 "email":"ghost@example.com","marks":10.0}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student not found with id: 9998"));

        mockMvc.perform(delete("/students/9998"))
                .andExpect(status().isNotFound());
    }
}
