package com.wipro.talentnext.studentmanagement.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Student entity mapped to the students table in studentdb.
 * The email column is unique, which backs the duplicate-student check.
 */
@Schema(description = "Student stored in the students table")
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    @Schema(description = "Generated student id", example = "1")
    private Long studentId;

    @Column(name = "student_name", nullable = false)
    @Schema(description = "Student name", example = "Munna Kumar")
    private String studentName;

    @Column(name = "department")
    @Schema(description = "Department", example = "CSE")
    private String department;

    @Column(name = "email", nullable = false, unique = true)
    @Schema(description = "Unique email address", example = "munna@example.com")
    private String email;

    @Column(name = "marks", nullable = false)
    @Schema(description = "Marks between 0 and 100", example = "92.5")
    private double marks;

    public Student() {
    }

    public Student(String studentName, String department, String email, double marks) {
        this.studentName = studentName;
        this.department = department;
        this.email = email;
        this.marks = marks;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }
}
