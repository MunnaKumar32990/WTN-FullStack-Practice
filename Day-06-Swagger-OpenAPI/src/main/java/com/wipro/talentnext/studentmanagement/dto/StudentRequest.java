package com.wipro.talentnext.studentmanagement.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

/**
 * Request body for creating and updating a student.
 *
 * <p>Validation rules (Exercise 3), checked automatically when the
 * controller parameter is annotated with {@code @Valid}:</p>
 * <ul>
 *   <li>Student name cannot be empty - {@code @NotBlank}</li>
 *   <li>Email must be valid - {@code @Email}</li>
 *   <li>Marks must be between 0 and 100 -
 *       {@code @DecimalMin} / {@code @DecimalMax}</li>
 * </ul>
 */
@Schema(description = "Request body for creating or updating a student")
public class StudentRequest {

    @Schema(description = "Student name", example = "Rahul Verma")
    @NotBlank(message = "Student name cannot be empty")
    private String studentName;

    @Schema(description = "Department", example = "CSE")
    @NotBlank(message = "Department cannot be empty")
    private String department;

    @Schema(description = "Unique email address", example = "rahul@example.com")
    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid")
    private String email;

    @Schema(description = "Marks between 0 and 100", example = "91.0")
    @NotNull(message = "Marks cannot be empty")
    @DecimalMin(value = "0.0", message = "Marks must be between 0 and 100")
    @DecimalMax(value = "100.0", message = "Marks must be between 0 and 100")
    private Double marks;

    public StudentRequest() {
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

    public Double getMarks() {
        return marks;
    }

    public void setMarks(Double marks) {
        this.marks = marks;
    }
}
