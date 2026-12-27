package com.wipro.talentnext.studentservice;

import com.wipro.talentnext.studentservice.client.CourseClient;
import com.wipro.talentnext.studentservice.dto.CourseDto;
import com.wipro.talentnext.studentservice.dto.EnrolmentResponse;
import com.wipro.talentnext.studentservice.exception.CourseNotFoundException;
import com.wipro.talentnext.studentservice.kafka.StudentEventProducer;
import com.wipro.talentnext.studentservice.model.Student;
import com.wipro.talentnext.studentservice.repository.StudentRepository;
import com.wipro.talentnext.studentservice.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Enrolment tests: the course-service call is mocked through
 * CourseClient, so the student-service logic is tested without
 * running the other service.
 */
@ExtendWith(MockitoExtension.class)
class StudentServiceEnrolmentTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseClient courseClient;

    @Mock
    private StudentEventProducer studentEventProducer;

    @InjectMocks
    private StudentService studentService;

    private Student munna;

    @BeforeEach
    void setUp() {
        munna = new Student("Munna Kumar", "CSE", "munna@example.com", 92.5);
        munna.setStudentId(1L);
    }

    @Test
    @DisplayName("enrolStudent validates the course over REST and stores its id")
    void enrolStudentStoresCourseId() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(munna));
        when(courseClient.getCourseById(2L))
                .thenReturn(new CourseDto(2L, "Spring Boot", 4));
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EnrolmentResponse response = studentService.enrolStudent(1L, 2L);

        assertThat(response.studentName()).isEqualTo("Munna Kumar");
        assertThat(response.courseName()).isEqualTo("Spring Boot");
        assertThat(response.status()).isEqualTo("ENROLLED");
        assertThat(munna.getCourseId()).isEqualTo(2L);
        verify(courseClient).getCourseById(2L);
    }

    @Test
    @DisplayName("enrolStudent propagates CourseNotFoundException and does not save")
    void enrolStudentWithMissingCourseDoesNotSave() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(munna));
        when(courseClient.getCourseById(9999L))
                .thenThrow(new CourseNotFoundException(9999L));

        assertThatThrownBy(() -> studentService.enrolStudent(1L, 9999L))
                .isInstanceOf(CourseNotFoundException.class);

        verify(studentRepository, never()).save(any(Student.class));
    }

    @Test
    @DisplayName("createStudent clears any supplied id and course reference")
    void createStudentClearsIds() {
        Student input = new Student("Rahul Verma", "CSE", "rahul@example.com", 91.0);
        input.setStudentId(99L);
        input.setCourseId(5L);
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student created = studentService.createStudent(input);

        assertThat(created.getStudentId()).isNull();
        assertThat(created.getCourseId()).isNull();
    }
}
