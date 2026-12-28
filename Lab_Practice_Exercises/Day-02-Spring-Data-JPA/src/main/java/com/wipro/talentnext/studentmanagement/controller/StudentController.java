package com.wipro.talentnext.studentmanagement.controller;

import com.wipro.talentnext.studentmanagement.model.Student;
import com.wipro.talentnext.studentmanagement.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * REST endpoints over the JPA-backed student service. The Day 01 CRUD
 * endpoints stay the same; Day 02 adds search endpoints for the three
 * custom repository methods.
 *
 * <pre>
 * GET    /students                          - findAll()                (200)
 * GET    /students/{id}                     - findById()               (200 / 404)
 * POST   /students                          - save()                   (201 / 409)
 * PUT    /students/{id}                     - findById() + save()      (200 / 404)
 * DELETE /students/{id}                     - deleteById()             (204 / 404)
 * GET    /students/department/{department}  - findByDepartment()       (200)
 * GET    /students/name/{studentName}       - findByStudentName()      (200)
 * GET    /students/marks/{marks}            - findByMarksGreaterThan() (200)
 * </pre>
 */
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
        return studentService.getStudentById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        try {
            Student created = studentService.createStudent(student);
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(created.getStudentId())
                    .toUri();
            return ResponseEntity.created(location).body(created);
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id,
                                                 @RequestBody Student student) {
        return studentService.updateStudent(id, student)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        if (studentService.deleteStudent(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/department/{department}")
    public ResponseEntity<List<Student>> getStudentsByDepartment(
            @PathVariable String department) {
        return ResponseEntity.ok(studentService.getStudentsByDepartment(department));
    }

    @GetMapping("/name/{studentName}")
    public ResponseEntity<List<Student>> getStudentsByName(
            @PathVariable String studentName) {
        return ResponseEntity.ok(studentService.getStudentsByName(studentName));
    }

    @GetMapping("/marks/{marks}")
    public ResponseEntity<List<Student>> getStudentsWithMarksGreaterThan(
            @PathVariable double marks) {
        return ResponseEntity.ok(studentService.getStudentsWithMarksGreaterThan(marks));
    }
}
