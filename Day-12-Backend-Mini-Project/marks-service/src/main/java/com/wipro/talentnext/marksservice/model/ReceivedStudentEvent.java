package com.wipro.talentnext.marksservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * A student registration event this service has received from Kafka.
 * Storing it makes consumption visible through the API and lets the
 * consumer stay idempotent: Kafka delivers at least once, so the
 * same event can arrive again and must not be stored twice.
 */
@Entity
@Table(name = "received_student_events")
public class ReceivedStudentEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long studentId;

    @Column(nullable = false)
    private String studentName;

    @Column(nullable = false)
    private String email;

    private String department;

    @Column(nullable = false)
    private Instant registeredAt;

    @Column(nullable = false)
    private Instant receivedAt;

    public ReceivedStudentEvent() {
    }

    public ReceivedStudentEvent(Long studentId, String studentName, String email,
                                String department, Instant registeredAt, Instant receivedAt) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.email = email;
        this.department = department;
        this.registeredAt = registeredAt;
        this.receivedAt = receivedAt;
    }

    public Long getId() { return id; }
    public Long getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public Instant getRegisteredAt() { return registeredAt; }
    public Instant getReceivedAt() { return receivedAt; }
}
