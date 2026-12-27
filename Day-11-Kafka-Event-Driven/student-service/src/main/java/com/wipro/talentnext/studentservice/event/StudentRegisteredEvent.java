package com.wipro.talentnext.studentservice.event;

import java.time.Instant;

/**
 * Event published to the student-events topic when a student
 * registers. It carries only the details other services need, so
 * they never have to read this service's database.
 */
public record StudentRegisteredEvent(
        Long studentId,
        String studentName,
        String email,
        String department,
        Instant registeredAt) {
}
