package com.wipro.talentnext.studentmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for every Day 01 REST endpoint, using MockMvc.
 * Each test uses its own student id so tests do not depend on run order.
 */
@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static String studentJson(long id, String name, String department,
                                      String email, double marks) {
        return """
                {
                  "studentId": %d,
                  "studentName": "%s",
                  "department": "%s",
                  "email": "%s",
                  "marks": %s
                }
                """.formatted(id, name, department, email, marks);
    }

    @Test
    void getAllStudentsReturnsSeededStudents() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[*].studentId", hasItem(1)))
                .andExpect(jsonPath("$[*].studentId", hasItem(2)));
    }

    @Test
    void getStudentByIdReturnsStudent() throws Exception {
        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.studentName").value("Munna Kumar"))
                .andExpect(jsonPath("$.department").value("CSE"))
                .andExpect(jsonPath("$.marks").value(92.5));
    }

    @Test
    void getStudentByIdReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/students/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createStudentReturns201AndLocation() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson(201, "Rahul Verma", "CSE", "rahul@example.com", 85.0)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/students/201")))
                .andExpect(jsonPath("$.studentId").value(201))
                .andExpect(jsonPath("$.studentName").value("Rahul Verma"));

        mockMvc.perform(get("/students/201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("rahul@example.com"));
    }

    @Test
    void createStudentWithoutIdGeneratesId() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentName": "Priya Nair",
                                  "department": "IT",
                                  "email": "priya@example.com",
                                  "marks": 90.0
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").isNumber())
                .andExpect(jsonPath("$.studentName").value("Priya Nair"));
    }

    @Test
    void createStudentWithDuplicateIdReturns409() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson(1, "Duplicate", "CSE", "duplicate@example.com", 50.0)))
                .andExpect(status().isConflict());
    }

    @Test
    void updateStudentReturnsUpdatedStudent() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson(202, "Old Name", "MECH", "old@example.com", 60.0)))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/students/202")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson(202, "New Name", "CSE", "new@example.com", 95.5)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(202))
                .andExpect(jsonPath("$.studentName").value("New Name"))
                .andExpect(jsonPath("$.department").value("CSE"))
                .andExpect(jsonPath("$.marks").value(95.5));
    }

    @Test
    void updateMissingStudentReturns404() throws Exception {
        mockMvc.perform(put("/students/999998")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson(999998, "Ghost", "CSE", "ghost@example.com", 10.0)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteStudentReturns204Then404() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(studentJson(203, "To Delete", "EEE", "delete@example.com", 70.0)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/students/203"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/students/203"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteMissingStudentReturns404() throws Exception {
        mockMvc.perform(delete("/students/999997"))
                .andExpect(status().isNotFound());
    }
}
