package com.wipro.talentnext.studentmanagement;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Endpoint tests for Day 03 against the seeded data (8 students,
 * CSE/ECE/MECH, 4 courses). Runs on H2 in MySQL compatibility mode;
 * the application itself targets MySQL studentdb.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class StudentControllerAdvancedTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Order(1)
    void paginationEndpointReturnsPageMetadata() throws Exception {
        mockMvc.perform(get("/students/page").param("page", "0").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(2))
                .andExpect(jsonPath("$.totalElements").value(8))
                .andExpect(jsonPath("$.totalPages").value(4))
                .andExpect(jsonPath("$.first").value(true));

        mockMvc.perform(get("/students/page").param("page", "3").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    @Order(2)
    void sortingEndpoints() throws Exception {
        mockMvc.perform(get("/students/sort/name"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Ananya Sharma"))
                .andExpect(jsonPath("$[7].studentName").value("Sneha Reddy"));

        mockMvc.perform(get("/students/sort/marks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Priya Nair"))
                .andExpect(jsonPath("$[0].marks").value(95.0))
                .andExpect(jsonPath("$[7].studentName").value("Arjun Singh"));
    }

    @Test
    @Order(3)
    void departmentEndpointReturnsOnlyThatDepartment() throws Exception {
        mockMvc.perform(get("/students/department/CSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[*].department", hasItem("CSE")));
    }

    @Test
    @Order(4)
    void studentDetailShowsAllRelationships() throws Exception {
        // Seeded first student: Munna Kumar, CSE, Hyderabad, Spring Boot + DBMS.
        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Munna Kumar"))
                .andExpect(jsonPath("$.address.city").value("Hyderabad"))
                .andExpect(jsonPath("$.department.departmentName").value("CSE"))
                .andExpect(jsonPath("$.courses.length()").value(2))
                .andExpect(jsonPath("$.courses[*].courseName", hasItem("Spring Boot")));
    }

    @Test
    @Order(5)
    void departmentsEndpointShowsOneToMany() throws Exception {
        mockMvc.perform(get("/departments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[?(@.departmentName=='CSE')].studentCount").value(hasItem(4)));
    }

    @Test
    @Order(7)
    void enrolStudentInCourse() throws Exception {
        // Ananya (id 2) starts with Java only; enrol her in Spring Boot (id 2).
        mockMvc.perform(post("/students/2/courses/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courses.length()").value(2));

        mockMvc.perform(get("/students/2/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].courseName", hasItem("Spring Boot")));

        mockMvc.perform(post("/students/9999/courses/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(6)
    void jpqlEndpoints() throws Exception {
        mockMvc.perform(get("/students/jpql/marks/90"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].studentName").value("Priya Nair"));

        mockMvc.perform(get("/students/jpql/department/ECE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/students/jpql/average-marks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageMarks").value(88.0));

        mockMvc.perform(get("/students/jpql/top").param("limit", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].studentName").value("Priya Nair"));
    }

    @Test
    @Order(8)
    void createStudentWithRelationships() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Test Student","email":"test@example.com","marks":77.0,
                                 "department":{"departmentName":"CSE"},
                                 "address":{"city":"Vizag","state":"Andhra Pradesh","pinCode":"530001"},
                                 "courses":[{"courseName":"Spring Boot","credits":4}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.department.departmentName").value("CSE"))
                .andExpect(jsonPath("$.address.city").value("Vizag"))
                .andExpect(jsonPath("$.courses.length()").value(1));
    }
}
