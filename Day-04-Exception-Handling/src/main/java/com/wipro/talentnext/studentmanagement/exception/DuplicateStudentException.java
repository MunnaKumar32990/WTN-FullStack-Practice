package com.wipro.talentnext.studentmanagement.exception;

/**
 * Thrown when a student with the same email already exists.
 * Mapped to HTTP 409 Conflict by {@link GlobalExceptionHandler}.
 */
public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(String email) {
        super("Student already exists with email: " + email);
    }
}
