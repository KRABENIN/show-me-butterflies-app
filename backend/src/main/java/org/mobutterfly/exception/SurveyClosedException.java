package org.mobutterfly.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when attempting to add observations to a closed survey.
 * Results in HTTP 400 response.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SurveyClosedException extends RuntimeException {

    public SurveyClosedException(String message) {
        super(message);
    }

    public SurveyClosedException() {
        super("Cannot add observations to a closed survey");
    }
}
