package com.wipro.talentnext.studentservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Student entity, stored in this service's own database (studentdb).
 *
 * <p>courseId is only a reference to a course owned by the
 * course-service: there is no foreign key across service databases,
 * so the enrolment is validated with a REST call instead.</p>
 */
@Schema(description = "A registered student")
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "student_id")
    private Long studentId;

    @Schema(description = "Full name", example = "Munna Kumar")
    @NotBlank(message = "Student name cannot be empty")
    @Column(name = "student_name", nullable = false)
    private String studentName;

    @Schema(description = "Department", example = "CSE")
    @Column(name = "department")
    private String department;

    @Schema(description = "Unique email address", example = "munna@example.com")
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid")
    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Schema(description = "Marks between 0 and 100", example = "92.5")
    @DecimalMin(value = "0.0", message = "Marks must be between 0 and 100")
    @DecimalMax(value = "100.0", message = "Marks must be between 0 and 100")
    @Column(name = "marks", nullable = false)
    private double marks;

    @Schema(description = "Enrolled course id (reference only, set by enrolment)", example = "2")
    @Column(name = "course_id")
    private Long courseId;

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

    public Long getCourseId() {
        return courseId;
    }

    public void setCourseId(Long courseId) {
        this.courseId = courseId;
    }
}
