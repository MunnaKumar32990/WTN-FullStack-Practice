package com.wipro.talentnext.studentmanagement;

import com.wipro.talentnext.studentmanagement.dto.StudentRequest;
import com.wipro.talentnext.studentmanagement.exception.DuplicateStudentException;
import com.wipro.talentnext.studentmanagement.exception.InvalidMarksException;
import com.wipro.talentnext.studentmanagement.exception.StudentNotFoundException;
import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import com.wipro.talentnext.studentmanagement.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Exercise 1 - JUnit tests for StudentService.
 *
 * <p>Each test follows Arrange-Act-Assert: stub the repository,
 * call the service, then assert the result or the exception.
 * No database or Spring context is started, so the tests run in
 * milliseconds.</p>
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private Student munna;
    private StudentRequest rahulRequest;

    @BeforeEach
    void setUp() {
        munna = new Student("Munna Kumar", "CSE", "munna@example.com", 92.5);
        munna.setStudentId(1L);

        rahulRequest = new StudentRequest();
        rahulRequest.setStudentName("Rahul Verma");
        rahulRequest.setDepartment("CSE");
        rahulRequest.setEmail("rahul@example.com");
        rahulRequest.setMarks(91.0);
    }

    @Test
    @DisplayName("createStudent saves and returns the new student")
    void createStudentReturnsSavedStudent() {
        // Arrange
        when(studentRepository.existsByEmail("rahul@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> {
            Student student = invocation.getArgument(0);
            student.setStudentId(3L);
            return student;
        });

        // Act
        Student created = studentService.createStudent(rahulRequest);

        // Assert
        assertThat(created.getStudentId()).isEqualTo(3L);
        assertThat(created.getStudentName()).isEqualTo("Rahul Verma");
        assertThat(created.getMarks()).isEqualTo(91.0);
    }

    @Test
    @DisplayName("getStudentById returns the student when the id exists")
    void getStudentByIdReturnsStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(munna));

        Student found = studentService.getStudentById(1L);

        assertThat(found.getStudentName()).isEqualTo("Munna Kumar");
        assertThat(found.getEmail()).isEqualTo("munna@example.com");
    }

    @Test
    @DisplayName("getStudentById throws StudentNotFoundException for a missing id")
    void getStudentByIdThrowsWhenMissing() {
        when(studentRepository.findById(9999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(9999L))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student not found with id: 9999");
    }

    @Test
    @DisplayName("getAllStudents returns every student")
    void getAllStudentsReturnsList() {
        Student ananya = new Student("Ananya Sharma", "ECE", "ananya@example.com", 88.0);
        when(studentRepository.findAll()).thenReturn(List.of(munna, ananya));

        List<Student> students = studentService.getAllStudents();

        assertThat(students).hasSize(2);
        assertThat(students).extracting(Student::getStudentName)
                .containsExactly("Munna Kumar", "Ananya Sharma");
    }

    @Test
    @DisplayName("updateStudent changes the stored fields")
    void updateStudentChangesFields() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(munna));
        when(studentRepository.existsByEmailAndStudentIdNot("munna@example.com", 1L))
                .thenReturn(false);
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StudentRequest update = new StudentRequest();
        update.setStudentName("Munna Kumar");
        update.setDepartment("CSE");
        update.setEmail("munna@example.com");
        update.setMarks(95.0);

        Student updated = studentService.updateStudent(1L, update);

        assertThat(updated.getMarks()).isEqualTo(95.0);
    }

    @Test
    @DisplayName("deleteStudent removes an existing student")
    void deleteStudentRemovesExisting() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        studentService.deleteStudent(1L);
    }

    @Test
    @DisplayName("deleteStudent throws StudentNotFoundException for a missing id")
    void deleteStudentThrowsWhenMissing() {
        when(studentRepository.existsById(9999L)).thenReturn(false);

        assertThatThrownBy(() -> studentService.deleteStudent(9999L))
                .isInstanceOf(StudentNotFoundException.class);
    }

    @Test
    @DisplayName("createStudent rejects marks outside 0-100")
    void createStudentRejectsInvalidMarks() {
        rahulRequest.setMarks(150.0);

        assertThatThrownBy(() -> studentService.createStudent(rahulRequest))
                .isInstanceOf(InvalidMarksException.class)
                .hasMessage("Marks must be between 0 and 100, but was: 150.0");
    }

    @Test
    @DisplayName("createStudent rejects a duplicate email")
    void createStudentRejectsDuplicateEmail() {
        when(studentRepository.existsByEmail("rahul@example.com")).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(rahulRequest))
                .isInstanceOf(DuplicateStudentException.class)
                .hasMessage("Student already exists with email: rahul@example.com");
    }
}
