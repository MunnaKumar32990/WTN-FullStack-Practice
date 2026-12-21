package com.wipro.talentnext.studentmanagement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * End-to-end tests for the JPA-backed REST endpoints, including the
 * three custom-finder search endpoints. Runs against H2 in MySQL
 * compatibility mode; the application itself targets MySQL.
 */
@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    private long createStudent(String name, String department, String email, double marks)
            throws Exception {
        MvcResult result = mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"%s","department":"%s","email":"%s","marks":%s}
                                """.formatted(name, department, email, marks)))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        return body.get("studentId").asLong();
    }

    @Test
    void createStudentSavesToDatabaseAndReturns201() throws Exception {
        MvcResult result = mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Rahul Verma","department":"CSE",
                                 "email":"rahul@example.com","marks":85.0}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.studentId").isNumber())
                .andExpect(jsonPath("$.studentName").value("Rahul Verma"))
                .andReturn();

        long id = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("studentId").asLong();
        // The record really is in the database, not just in the response.
        org.assertj.core.api.Assertions.assertThat(studentRepository.findById(id)).isPresent();

        mockMvc.perform(get("/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("rahul@example.com"));
    }

    @Test
    void getAllAndGetByIdUseFindAllAndFindById() throws Exception {
        long id = createStudent("Munna Kumar", "CSE", "munna@example.com", 92.5);
        createStudent("Ananya Sharma", "ECE", "ananya@example.com", 88.0);

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].studentName", hasItem("Munna Kumar")))
                .andExpect(jsonPath("$[*].studentName", hasItem("Ananya Sharma")));

        mockMvc.perform(get("/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(92.5));

        mockMvc.perform(get("/students/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateStudentPersistsChanges() throws Exception {
        long id = createStudent("Rahul Verma", "CSE", "rahul@example.com", 85.0);

        mockMvc.perform(put("/students/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Rahul Verma","department":"CSE",
                                 "email":"rahul@example.com","marks":91.0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(91.0));

        org.assertj.core.api.Assertions.assertThat(
                studentRepository.findById(id).orElseThrow().getMarks()).isEqualTo(91.0);

        mockMvc.perform(put("/students/999998")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Ghost","department":"CSE",
                                 "email":"ghost@example.com","marks":10.0}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteStudentRemovesRecordFromDatabase() throws Exception {
        long id = createStudent("To Delete", "EEE", "delete@example.com", 70.0);

        mockMvc.perform(delete("/students/" + id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/students/" + id))
                .andExpect(status().isNotFound());
        org.assertj.core.api.Assertions.assertThat(studentRepository.findById(id)).isEmpty();

        mockMvc.perform(delete("/students/999997"))
                .andExpect(status().isNotFound());
    }

    @Test
    void customFinderEndpointsReturnMatchingStudents() throws Exception {
        createStudent("Munna Kumar", "CSE", "munna@example.com", 92.5);
        createStudent("Ananya Sharma", "ECE", "ananya@example.com", 88.0);
        createStudent("Rahul Verma", "CSE", "rahul@example.com", 91.0);

        // findByDepartment
        mockMvc.perform(get("/students/department/CSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].studentName", hasItem("Munna Kumar")))
                .andExpect(jsonPath("$[*].studentName", hasItem("Rahul Verma")));

        // findByStudentName
        mockMvc.perform(get("/students/name/{studentName}", "Ananya Sharma"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].department").value("ECE"));

        // findByMarksGreaterThan
        mockMvc.perform(get("/students/marks/90"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[*].studentName", hasItem("Munna Kumar")))
                .andExpect(jsonPath("$[*].studentName", hasItem("Rahul Verma")));
    }
}
