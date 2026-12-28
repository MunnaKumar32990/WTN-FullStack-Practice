package com.wipro.talentnext.studentservice.dto;

/**
 * Local copy of the course data returned by the course-service.
 * Each service defines its own DTO for data it consumes; the JSON
 * contract is what the services share, not Java classes.
 */
public record CourseDto(Long courseId, String courseName, int credits) {
}
