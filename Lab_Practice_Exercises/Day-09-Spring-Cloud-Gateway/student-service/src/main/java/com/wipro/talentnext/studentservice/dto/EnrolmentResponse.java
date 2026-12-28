package com.wipro.talentnext.studentservice.dto;

/** Response after enrolling: the student plus the course details
 *  fetched from the course-service. */
public record EnrolmentResponse(Long studentId, String studentName,
                                Long courseId, String courseName, int credits) {
}
