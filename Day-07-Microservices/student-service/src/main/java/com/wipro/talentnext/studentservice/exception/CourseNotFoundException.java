package com.wipro.talentnext.studentservice.exception;

/**
 * Thrown when the course-service reports that a course id does not
 * exist (its 404 response). Mapped to HTTP 404 here as well.
 */
public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(Long courseId) {
        super("Course not found with id: " + courseId);
    }
}
