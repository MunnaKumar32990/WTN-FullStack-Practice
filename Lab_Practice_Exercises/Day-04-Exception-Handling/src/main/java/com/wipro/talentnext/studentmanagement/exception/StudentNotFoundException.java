package com.wipro.talentnext.studentmanagement.exception;

/**
 * Thrown when a student id does not exist in the database.
 * Mapped to HTTP 404 by {@link GlobalExceptionHandler}.
 */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long studentId) {
        super("Student not found with id: " + studentId);
    }
}
