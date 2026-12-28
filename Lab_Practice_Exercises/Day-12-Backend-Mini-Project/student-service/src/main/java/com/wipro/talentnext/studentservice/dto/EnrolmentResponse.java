package com.wipro.talentnext.studentservice.dto;

/**
 * Response after an enrolment attempt: the student plus the course
 * details fetched from the course-service. The status is ENROLLED
 * when the course was validated and stored, or
 * PENDING_COURSE_SERVICE when the circuit breaker fallback answered
 * because the course-service could not be reached - in that case
 * nothing is stored and the enrolment can be retried later.
 */
public record EnrolmentResponse(Long studentId, String studentName,
                                Long courseId, String courseName, int credits,
                                String status) {
}
