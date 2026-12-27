package com.wipro.talentnext.studentservice.controller;

import com.wipro.talentnext.studentservice.dto.EnrolmentResponse;
import com.wipro.talentnext.studentservice.exception.CourseNotFoundException;
import com.wipro.talentnext.studentservice.exception.DuplicateStudentException;
import com.wipro.talentnext.studentservice.exception.StudentNotFoundException;
import com.wipro.talentnext.studentservice.model.Student;
import com.wipro.talentnext.studentservice.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
@Tag(name = "Students", description = "Student registration and enrolment")
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @Operation(summary = "List all students")
    @GetMapping
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @Operation(summary = "Get a student by id")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Student found"),
            @ApiResponse(responseCode = "404", description = "Student not found")})
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @Operation(summary = "Register a student (publishes a student-events Kafka event)")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Student registered"),
            @ApiResponse(responseCode = "400", description = "Invalid student data"),
            @ApiResponse(responseCode = "409", description = "Email already registered")})
    @PostMapping
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentService.createStudent(student));
    }

    /**
     * Enrolment triggers the inter-service call to course-service,
     * protected by a circuit breaker. 200 when enrolled; 202 when
     * the fallback answered because the course-service is down and
     * the enrolment is still pending.
     */
    @Operation(summary = "Enrol a student in a course (circuit-breaker protected)")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Enrolled"),
            @ApiResponse(responseCode = "202", description = "Course service unavailable, enrolment pending"),
            @ApiResponse(responseCode = "404", description = "Student or course not found")})
    @PostMapping("/{id}/enroll/{courseId}")
    public ResponseEntity<EnrolmentResponse> enrolStudent(@PathVariable Long id,
                                                          @PathVariable Long courseId) {
        EnrolmentResponse response = studentService.enrolStudent(id, courseId);
        HttpStatus status = "ENROLLED".equals(response.status())
                ? HttpStatus.OK : HttpStatus.ACCEPTED;
        return ResponseEntity.status(status).body(response);
    }

    @Operation(summary = "Delete a student")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "Student not found")})
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(DuplicateStudentException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateStudentException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("status", 409, "error", "Conflict", "message", ex.getMessage()));
    }

    @ExceptionHandler({StudentNotFoundException.class, CourseNotFoundException.class})
    public ResponseEntity<Map<String, Object>> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("status", 404, "error", "Not Found", "message", ex.getMessage()));
    }
}
