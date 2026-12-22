package com.wipro.talentnext.studentmanagement.controller;

import com.wipro.talentnext.studentmanagement.dto.DepartmentResponse;
import com.wipro.talentnext.studentmanagement.model.Course;
import com.wipro.talentnext.studentmanagement.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Read endpoints for the relationship partners: departments (with their
 * students, showing One-to-Many) and courses (Many-to-Many side).
 */
@RestController
public class DepartmentCourseController {

    private final StudentService studentService;

    public DepartmentCourseController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/departments")
    public ResponseEntity<List<DepartmentResponse>> getDepartments() {
        return ResponseEntity.ok(studentService.getAllDepartments().stream()
                .map(DepartmentResponse::from)
                .toList());
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getCourses() {
        return ResponseEntity.ok(studentService.getAllCourses());
    }
}
