package org.mobutterfly.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;

/**
 * Consistent error response structure for all API errors.
 */
@Value
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * HTTP status code.
     */
    int status;

    /**
     * Error type/code (e.g., "NOT_FOUND", "FORBIDDEN", "VALIDATION_ERROR").
     */
    String error;

    /**
     * Human-readable error message.
     */
    String message;

    /**
     * Request path that caused the error.
     */
    String path;

    /**
     * Timestamp when the error occurred.
     */
    @Builder.Default
    Instant timestamp = Instant.now();

    /**
     * Validation errors (only for validation failures).
     */
    List<FieldError> fieldErrors;

    /**
     * Represents a single field validation error.
     */
    @Value
    @Builder
    public static class FieldError {
        String field;
        String message;
        Object rejectedValue;
    }
}
