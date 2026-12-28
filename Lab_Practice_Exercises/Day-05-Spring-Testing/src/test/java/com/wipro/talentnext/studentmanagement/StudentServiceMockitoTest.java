package com.wipro.talentnext.studentmanagement;

import com.wipro.talentnext.studentmanagement.dto.StudentRequest;
import com.wipro.talentnext.studentmanagement.exception.DuplicateStudentException;
import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.repository.StudentRepository;
import com.wipro.talentnext.studentmanagement.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Exercise 2 - Mockito: mocking the repository.
 *
 * <p>{@code @Mock} creates a fake StudentRepository and
 * {@code @InjectMocks} injects it into a real StudentService.
 * {@code when(...).thenReturn(...)} stubs what the mock returns, and
 * {@code verify(...)} checks how the service used it - including
 * {@code verify(..., never())} to prove save() is not called when a
 * business rule rejects the request.</p>
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceMockitoTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    private StudentRequest request;

    @BeforeEach
    void setUp() {
        request = new StudentRequest();
        request.setStudentName("Rahul Verma");
        request.setDepartment("CSE");
        request.setEmail("rahul@example.com");
        request.setMarks(91.0);
    }

    @Test
    @DisplayName("when/thenReturn stubs the repository, verify checks save() was called once")
    void createStudentVerifiesSaveCalledOnce() {
        when(studentRepository.existsByEmail("rahul@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        studentService.createStudent(request);

        verify(studentRepository, times(1)).existsByEmail("rahul@example.com");
        verify(studentRepository, times(1)).save(any(Student.class));
        verifyNoMoreInteractions(studentRepository);
    }

    @Test
    @DisplayName("ArgumentCaptor checks the exact student passed to save()")
    void createStudentCapturesSavedStudent() {
        when(studentRepository.existsByEmail("rahul@example.com")).thenReturn(false);
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        studentService.createStudent(request);

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(captor.capture());
        Student saved = captor.getValue();
        assertThat(saved.getStudentName()).isEqualTo("Rahul Verma");
        assertThat(saved.getDepartment()).isEqualTo("CSE");
        assertThat(saved.getEmail()).isEqualTo("rahul@example.com");
        assertThat(saved.getMarks()).isEqualTo(91.0);
    }

    @Test
    @DisplayName("verify(never()) proves save() is not called for a duplicate email")
    void duplicateEmailNeverSaves() {
        when(studentRepository.existsByEmail("rahul@example.com")).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(request))
                .isInstanceOf(DuplicateStudentException.class);

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("verify(never()) proves save() is not called for invalid marks")
    void invalidMarksNeverSaves() {
        request.setMarks(-5.0);

        assertThatThrownBy(() -> studentService.createStudent(request))
                .isInstanceOf(RuntimeException.class);

        verify(studentRepository, never()).save(any(Student.class));
        verify(studentRepository, never()).existsByEmail(any());
    }

    @Test
    @DisplayName("getStudentById verifies findById() is called with the requested id")
    void getStudentByIdVerifiesRepositoryCall() {
        Student munna = new Student("Munna Kumar", "CSE", "munna@example.com", 92.5);
        munna.setStudentId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(munna));

        Student found = studentService.getStudentById(1L);

        assertThat(found.getStudentName()).isEqualTo("Munna Kumar");
        verify(studentRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("deleteStudent verifies deleteById() is called for an existing student")
    void deleteStudentVerifiesDeleteCall() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        studentService.deleteStudent(1L);

        verify(studentRepository, times(1)).existsById(1L);
        verify(studentRepository, times(1)).deleteById(1L);
    }
}
