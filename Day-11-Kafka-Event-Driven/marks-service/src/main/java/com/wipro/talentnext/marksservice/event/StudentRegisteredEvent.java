package com.wipro.talentnext.marksservice.event;

import java.time.Instant;

/**
 * Student registration event received from the student-events topic.
 * The field names match the JSON published by the student-service.
 */
public record StudentRegisteredEvent(
        Long studentId,
        String studentName,
        String email,
        String department,
        Instant registeredAt) {
}
