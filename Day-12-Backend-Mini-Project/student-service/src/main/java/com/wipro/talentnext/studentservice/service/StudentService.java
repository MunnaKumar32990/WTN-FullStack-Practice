package com.wipro.talentnext.studentservice.service;

import com.wipro.talentnext.studentservice.client.CourseClient;
import com.wipro.talentnext.studentservice.dto.CourseDto;
import com.wipro.talentnext.studentservice.dto.EnrolmentResponse;
import com.wipro.talentnext.studentservice.exception.CourseNotFoundException;
import com.wipro.talentnext.studentservice.exception.DuplicateStudentException;
import com.wipro.talentnext.studentservice.exception.StudentNotFoundException;
import com.wipro.talentnext.studentservice.kafka.StudentEventProducer;
import com.wipro.talentnext.studentservice.model.Student;
import com.wipro.talentnext.studentservice.repository.StudentRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentService.class);

    private final StudentRepository studentRepository;
    private final CourseClient courseClient;
    private final StudentEventProducer studentEventProducer;

    public StudentService(StudentRepository studentRepository, CourseClient courseClient,
                          StudentEventProducer studentEventProducer) {
        this.studentRepository = studentRepository;
        this.courseClient = courseClient;
        this.studentEventProducer = studentEventProducer;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
    }

    public Student createStudent(Student student) {
        // Check the unique email up front so a duplicate registration
        // is a clear 409 instead of a database constraint failure.
        if (studentRepository.existsByEmail(student.getEmail())) {
            throw new DuplicateStudentException(student.getEmail());
        }
        student.setStudentId(null);
        student.setCourseId(null);
        Student saved = studentRepository.save(student);
        // Announce the registration on Kafka. Other services (marks)
        // react to the event instead of being called directly, so
        // registration does not wait for them. A broker failure is
        // logged inside the producer and does not fail this request.
        studentEventProducer.publishStudentRegistered(saved);
        return saved;
    }

    public void deleteStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new StudentNotFoundException(studentId);
        }
        studentRepository.deleteById(studentId);
    }

    /**
     * Enrols a student in a course. The course is validated with a
     * REST call to the course-service, then only its id is stored
     * here - each service keeps its own data.
     *
     * The call is protected by the "courseService" circuit breaker
     * (configured in application.properties). If the course-service
     * is down or too many recent calls have failed, the fallback
     * answers instead of letting the failure cascade. A missing
     * student or course is a client error, not a service failure,
     * so those exceptions are ignored by the breaker (see
     * ignoreExceptions in the configuration) and still return 404.
     */
    @CircuitBreaker(name = "courseService", fallbackMethod = "enrolStudentFallback")
    public EnrolmentResponse enrolStudent(Long studentId, Long courseId) {
        Student student = getStudentById(studentId);
        CourseDto course = courseClient.getCourseById(courseId);
        student.setCourseId(course.courseId());
        studentRepository.save(student);
        return new EnrolmentResponse(
                student.getStudentId(), student.getStudentName(),
                course.courseId(), course.courseName(), course.credits(),
                "ENROLLED");
    }

    /**
     * Fallback for enrolStudent: runs when the course-service call
     * fails or the circuit is OPEN. The enrolment is not stored -
     * the response says so plainly so the caller can retry once the
     * course-service is back.
     */
    public EnrolmentResponse enrolStudentFallback(Long studentId, Long courseId,
                                                  Throwable failure) {
        // Client errors are not service failures: never mask a 404
        // behind a fallback response.
        if (failure instanceof CourseNotFoundException
                || failure instanceof StudentNotFoundException) {
            throw (RuntimeException) failure;
        }
        log.warn("Course service unavailable, enrolment pending for student {} "
                + "in course {}: {}", studentId, courseId, failure.toString());
        Student student = getStudentById(studentId);
        return new EnrolmentResponse(
                student.getStudentId(), student.getStudentName(),
                courseId, "Course service unavailable - enrolment pending", 0,
                "PENDING_COURSE_SERVICE");
    }
}
