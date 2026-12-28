package com.wipro.talentnext.studentservice.exception;

/** Thrown when a student id does not exist. Mapped to HTTP 404. */
public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long studentId) {
        super("Student not found with id: " + studentId);
    }
}
