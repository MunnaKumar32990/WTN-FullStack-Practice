package com.wipro.talentnext.studentservice.controller;

import com.wipro.talentnext.studentservice.dto.EnrolmentResponse;
import com.wipro.talentnext.studentservice.exception.CourseNotFoundException;
import com.wipro.talentnext.studentservice.exception.StudentNotFoundException;
import com.wipro.talentnext.studentservice.model.Student;
import com.wipro.talentnext.studentservice.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Student REST endpoints (port 8081). */
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentService.createStudent(student));
    }

    /**
     * Enrolment triggers the inter-service call to course-service,
     * protected by a circuit breaker. 200 when enrolled; 202 when
     * the fallback answered because the course-service is down and
     * the enrolment is still pending.
     */
    @PostMapping("/{id}/enroll/{courseId}")
    public ResponseEntity<EnrolmentResponse> enrolStudent(@PathVariable Long id,
                                                          @PathVariable Long courseId) {
        EnrolmentResponse response = studentService.enrolStudent(id, courseId);
        HttpStatus status = "ENROLLED".equals(response.status())
                ? HttpStatus.OK : HttpStatus.ACCEPTED;
        return ResponseEntity.status(status).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler({StudentNotFoundException.class, CourseNotFoundException.class})
    public ResponseEntity<Map<String, Object>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("status", 404, "error", "Not Found", "message", ex.getMessage()));
    }
}
