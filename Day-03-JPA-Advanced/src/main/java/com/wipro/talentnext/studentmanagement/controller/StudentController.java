package com.wipro.talentnext.studentmanagement.controller;

import com.wipro.talentnext.studentmanagement.dto.PageResponse;
import com.wipro.talentnext.studentmanagement.dto.StudentSummary;
import com.wipro.talentnext.studentmanagement.model.Course;
import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * Day 03 endpoints.
 *
 * <pre>
 * Exercise 1 - pagination and sorting
 * GET  /students/page?page=0&size=2        students page by page
 * GET  /students/sort/name                 sorted by name (A-Z)
 * GET  /students/sort/marks                sorted by marks (high-low)
 * GET  /students/department/{name}         students of one department
 *
 * Exercise 2 - entity relationships
 * GET  /students/{id}                      full student: address (One-to-One),
 *                                          department (Many-to-One), courses
 * GET  /departments                        departments with their students
 *                                          (One-to-Many)
 * GET  /students/{id}/courses              courses of a student (Many-to-Many)
 * POST /students/{id}/courses/{courseId}   enrol student in a course
 * GET  /courses                            all courses
 *
 * Exercise 3 - custom JPQL queries
 * GET  /students/jpql/marks/{marks}        JPQL: marks greater than value
 * GET  /students/jpql/department/{name}    JPQL: join on department name
 * GET  /students/jpql/average-marks        JPQL: AVG(marks)
 * GET  /students/jpql/top?limit=3          JPQL: ORDER BY marks DESC, top N
 *
 * CRUD basics from Day 02: GET/POST /students, DELETE /students/{id}
 * </pre>
 */
@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // --- Exercise 1: pagination and sorting ---

    @GetMapping("/page")
    public ResponseEntity<PageResponse> getStudentsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "2") int size) {
        return ResponseEntity.ok(PageResponse.from(
                studentService.getStudentsPage(page, size).map(StudentSummary::from)));
    }

    @GetMapping("/sort/name")
    public ResponseEntity<List<StudentSummary>> sortByName() {
        return ResponseEntity.ok(summaries(studentService.getStudentsSortedByName()));
    }

    @GetMapping("/sort/marks")
    public ResponseEntity<List<StudentSummary>> sortByMarks() {
        return ResponseEntity.ok(summaries(studentService.getStudentsSortedByMarks()));
    }

    @GetMapping("/department/{departmentName}")
    public ResponseEntity<List<StudentSummary>> getByDepartment(
            @PathVariable String departmentName) {
        return ResponseEntity.ok(summaries(studentService.getStudentsByDepartment(departmentName)));
    }

    // --- Exercise 3: JPQL ---

    @GetMapping("/jpql/marks/{marks}")
    public ResponseEntity<List<StudentSummary>> jpqlMarksGreaterThan(@PathVariable double marks) {
        return ResponseEntity.ok(summaries(studentService.getStudentsWithMarksGreaterThan(marks)));
    }

    @GetMapping("/jpql/department/{departmentName}")
    public ResponseEntity<List<StudentSummary>> jpqlByDepartment(
            @PathVariable String departmentName) {
        return ResponseEntity.ok(summaries(studentService.getStudentsByDepartment(departmentName)));
    }

    @GetMapping("/jpql/average-marks")
    public ResponseEntity<Map<String, Double>> jpqlAverageMarks() {
        return ResponseEntity.ok(Map.of("averageMarks", studentService.getAverageMarks()));
    }

    @GetMapping("/jpql/top")
    public ResponseEntity<List<StudentSummary>> jpqlTopStudents(
            @RequestParam(defaultValue = "3") int limit) {
        return ResponseEntity.ok(summaries(studentService.getTopStudents(limit)));
    }

    // --- Exercise 2: relationships ---

    @GetMapping("/{id}/courses")
    public ResponseEntity<List<Course>> getCoursesOfStudent(@PathVariable Long id) {
        return studentService.getCoursesOfStudent(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/courses/{courseId}")
    public ResponseEntity<Student> enrol(@PathVariable Long id, @PathVariable Long courseId) {
        return studentService.enrolStudentInCourse(id, courseId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // --- CRUD basics ---

    @GetMapping
    public ResponseEntity<List<StudentSummary>> getAllStudents() {
        return ResponseEntity.ok(summaries(studentService.getAllStudents()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return studentService.getStudentById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        Student created = studentService.createStudent(student);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getStudentId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (studentService.deleteStudent(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private List<StudentSummary> summaries(List<Student> students) {
        return students.stream().map(StudentSummary::from).toList();
    }
}
