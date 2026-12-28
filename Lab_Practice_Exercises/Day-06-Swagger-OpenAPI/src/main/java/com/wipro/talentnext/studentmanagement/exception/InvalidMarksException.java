package com.wipro.talentnext.studentmanagement.exception;

/**
 * Thrown when marks are outside the valid range of 0 to 100.
 * Mapped to HTTP 400 Bad Request by {@link GlobalExceptionHandler}.
 */
public class InvalidMarksException extends RuntimeException {

    public InvalidMarksException(double marks) {
        super("Marks must be between 0 and 100, but was: " + marks);
    }
}
