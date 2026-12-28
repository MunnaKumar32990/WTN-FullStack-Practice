package com.wipro.talentnext.marksservice.exception;

public class MarksNotFoundException extends RuntimeException {

    public MarksNotFoundException(Long marksId) {
        super("Marks not found with id: " + marksId);
    }
}
