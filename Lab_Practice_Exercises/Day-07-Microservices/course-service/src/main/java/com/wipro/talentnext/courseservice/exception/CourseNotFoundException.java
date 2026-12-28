package com.wipro.talentnext.courseservice.exception;

/** Thrown when a course id does not exist. Mapped to HTTP 404. */
public class CourseNotFoundException extends RuntimeException {

    public CourseNotFoundException(Long courseId) {
        super("Course not found with id: " + courseId);
    }
}
