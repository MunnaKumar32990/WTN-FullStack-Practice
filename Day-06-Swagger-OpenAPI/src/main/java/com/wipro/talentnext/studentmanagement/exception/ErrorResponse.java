package com.wipro.talentnext.studentmanagement.exception;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard error body returned for every handled exception, so API
 * clients always receive the same shape instead of a stack trace.
 * fieldErrors is filled only for validation failures.
 */
@Schema(description = "Standard error response returned for handled exceptions")
public record ErrorResponse(LocalDateTime timestamp, int status, String error,
                            String message, String path,
                            Map<String, String> fieldErrors) {

    public ErrorResponse(int status, String error, String message, String path) {
        this(LocalDateTime.now(), status, error, message, path, Map.of());
    }

    public ErrorResponse(int status, String error, String message, String path,
                         Map<String, String> fieldErrors) {
        this(LocalDateTime.now(), status, error, message, path, fieldErrors);
    }
}
