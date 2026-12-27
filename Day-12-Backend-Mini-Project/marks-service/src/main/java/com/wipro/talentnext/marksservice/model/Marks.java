package com.wipro.talentnext.marksservice.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Marks obtained by a student in a subject")
@Entity
@Table(name = "marks")
public class Marks {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long marksId;

    // Reference to a student in the student-service, not a foreign key.
    @Schema(description = "Student id (reference only)", example = "1")
    @NotNull
    @Column(nullable = false)
    private Long studentId;

    @Schema(description = "Subject name", example = "Spring Boot")
    @NotBlank
    @Column(nullable = false)
    private String subject;

    @NotNull
    @DecimalMin("0.0")
    @Column(nullable = false)
    private Double marksObtained;

    @NotNull
    @DecimalMin("1.0")
    @DecimalMax("1000.0")
    @Column(nullable = false)
    private Double maxMarks;

    public Marks() {
    }

    public Marks(Long studentId, String subject, Double marksObtained, Double maxMarks) {
        this.studentId = studentId;
        this.subject = subject;
        this.marksObtained = marksObtained;
        this.maxMarks = maxMarks;
    }

    public Long getMarksId() { return marksId; }
    public void setMarksId(Long marksId) { this.marksId = marksId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public Double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(Double marksObtained) { this.marksObtained = marksObtained; }
    public Double getMaxMarks() { return maxMarks; }
    public void setMaxMarks(Double maxMarks) { this.maxMarks = maxMarks; }
}
