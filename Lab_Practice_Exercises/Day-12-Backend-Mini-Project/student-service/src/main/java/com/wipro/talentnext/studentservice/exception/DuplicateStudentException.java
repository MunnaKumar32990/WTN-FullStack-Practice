package com.wipro.talentnext.studentservice.exception;

/** Thrown when a registration reuses an email that already exists. */
public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(String email) {
        super("A student with email " + email + " is already registered");
    }
}
