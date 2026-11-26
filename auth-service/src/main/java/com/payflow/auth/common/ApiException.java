package com.payflow.auth.common;

import org.springframework.http.HttpStatus;

/**
 * An error the API reports to the client on purpose.
 * Throw one of the subclasses; GlobalExceptionHandler turns it into a ProblemDetail.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    /** 409: the request clashes with existing data, e.g. an email already registered. */
    public static class Conflict extends ApiException {
        public Conflict(String message) {
            super(HttpStatus.CONFLICT, message);
        }
    }

    // Add more as you need them, e.g.:
    // public static class NotFound extends ApiException { ... HttpStatus.NOT_FOUND ... }
}