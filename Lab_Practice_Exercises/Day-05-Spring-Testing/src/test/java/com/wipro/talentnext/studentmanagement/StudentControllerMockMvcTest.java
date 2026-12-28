package com.wipro.talentnext.studentmanagement;

import com.wipro.talentnext.studentmanagement.controller.StudentController;
import com.wipro.talentnext.studentmanagement.dto.StudentRequest;
import com.wipro.talentnext.studentmanagement.exception.DuplicateStudentException;
import com.wipro.talentnext.studentmanagement.exception.StudentNotFoundException;
import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.service.StudentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exercise 3 - MockMvc tests for the REST endpoints.
 *
 * <p>{@code @WebMvcTest} loads only the web layer (controller,
 * validation, exception handler) and {@code @MockitoBean} replaces
 * the service with a mock, so each test checks the HTTP contract -
 * status code, JSON body and headers - without a database or a
 * running server.</p>
 */
@WebMvcTest(StudentController.class)
class StudentControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    private Student munna() {
        Student student = new Student("Munna Kumar", "CSE", "munna@example.com", 92.5);
        student.setStudentId(1L);
        return student;
    }

    @Test
    @DisplayName("GET /students returns 200 with the student list")
    void getAllStudentsReturns200() throws Exception {
        when(studentService.getAllStudents()).thenReturn(List.of(munna()));

        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Munna Kumar"))
                .andExpect(jsonPath("$[0].marks").value(92.5));
    }

    @Test
    @DisplayName("GET /students/{id} returns 200 for an existing student")
    void getStudentByIdReturns200() throws Exception {
        when(studentService.getStudentById(1L)).thenReturn(munna());

        mockMvc.perform(get("/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.email").value("munna@example.com"));
    }

    @Test
    @DisplayName("GET /students/{id} returns 404 with the error body for a missing student")
    void getStudentByIdReturns404() throws Exception {
        when(studentService.getStudentById(9999L))
                .thenThrow(new StudentNotFoundException(9999L));

        mockMvc.perform(get("/students/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student not found with id: 9999"));
    }

    @Test
    @DisplayName("POST /students returns 201 with a Location header for a valid student")
    void createStudentReturns201() throws Exception {
        Student created = new Student("Rahul Verma", "CSE", "rahul@example.com", 91.0);
        created.setStudentId(3L);
        when(studentService.createStudent(any(StudentRequest.class))).thenReturn(created);

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Rahul Verma","department":"CSE",
                                 "email":"rahul@example.com","marks":91.0}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/students/3"))
                .andExpect(jsonPath("$.studentName").value("Rahul Verma"));
    }

    @Test
    @DisplayName("POST /students returns 409 for a duplicate email")
    void createStudentReturns409ForDuplicate() throws Exception {
        when(studentService.createStudent(any(StudentRequest.class)))
                .thenThrow(new DuplicateStudentException("munna@example.com"));

        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Copy","department":"CSE",
                                 "email":"munna@example.com","marks":80.0}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Student already exists with email: munna@example.com"));
    }

    @Test
    @DisplayName("POST /students returns 400 with field errors for invalid input")
    void createStudentReturns400ForInvalidInput() throws Exception {
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"","department":"CSE",
                                 "email":"not-an-email","marks":150.0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.studentName")
                        .value("Student name cannot be empty"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email must be valid"))
                .andExpect(jsonPath("$.fieldErrors.marks")
                        .value("Marks must be between 0 and 100"));
    }

    @Test
    @DisplayName("PUT /students/{id} returns 200 for a valid update")
    void updateStudentReturns200() throws Exception {
        Student updated = munna();
        updated.setMarks(95.0);
        when(studentService.updateStudent(eq(1L), any(StudentRequest.class)))
                .thenReturn(updated);

        mockMvc.perform(put("/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentName":"Munna Kumar","department":"CSE",
                                 "email":"munna@example.com","marks":95.0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(95.0));
    }

    @Test
    @DisplayName("DELETE /students/{id} returns 204 and calls the service")
    void deleteStudentReturns204() throws Exception {
        mockMvc.perform(delete("/students/1"))
                .andExpect(status().isNoContent());

        verify(studentService).deleteStudent(1L);
    }
}
