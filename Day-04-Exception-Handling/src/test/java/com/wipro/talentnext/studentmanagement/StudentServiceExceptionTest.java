package com.wipro.talentnext.studentmanagement;

import com.wipro.talentnext.studentmanagement.dto.StudentRequest;
import com.wipro.talentnext.studentmanagement.exception.DuplicateStudentException;
import com.wipro.talentnext.studentmanagement.exception.InvalidMarksException;
import com.wipro.talentnext.studentmanagement.exception.StudentNotFoundException;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import com.wipro.talentnext.studentmanagement.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Service-level tests: the custom exceptions themselves, including
 * InvalidMarksException, which guards the service even when a caller
 * bypasses @Valid at the API boundary.
 */
@SpringBootTest
class StudentServiceExceptionTest {

    @Autowired
    private StudentService studentService;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    private StudentRequest request(String name, String email, double marks) {
        StudentRequest request = new StudentRequest();
        request.setStudentName(name);
        request.setDepartment("CSE");
        request.setEmail(email);
        request.setMarks(marks);
        return request;
    }

    @Test
    void invalidMarksThrowsCustomException() {
        assertThatThrownBy(() -> studentService.createStudent(
                request("Too Many", "many@example.com", 150.0)))
                .isInstanceOf(InvalidMarksException.class)
                .hasMessage("Marks must be between 0 and 100, but was: 150.0");

        assertThatThrownBy(() -> studentService.createStudent(
                request("Negative", "negative@example.com", -1.0)))
                .isInstanceOf(InvalidMarksException.class);
    }

    @Test
    void boundaryMarksAreAccepted() {
        studentService.createStudent(request("Zero", "zero@example.com", 0.0));
        studentService.createStudent(request("Hundred", "hundred@example.com", 100.0));
    }

    @Test
    void duplicateEmailThrowsCustomException() {
        studentService.createStudent(request("First", "same@example.com", 80.0));

        assertThatThrownBy(() -> studentService.createStudent(
                request("Second", "same@example.com", 85.0)))
                .isInstanceOf(DuplicateStudentException.class)
                .hasMessage("Student already exists with email: same@example.com");
    }

    @Test
    void missingStudentThrowsCustomException() {
        assertThatThrownBy(() -> studentService.getStudentById(424242L))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student not found with id: 424242");

        assertThatThrownBy(() -> studentService.deleteStudent(424242L))
                .isInstanceOf(StudentNotFoundException.class);
    }
}
