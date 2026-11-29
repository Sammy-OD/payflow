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

    public static class Unauthorized extends ApiException {
        public Unauthorized(String message) {
            super(HttpStatus.UNAUTHORIZED, message);
        }
    }

    /** 404: the thing asked for doesn't exist. */
    public static class NotFound extends ApiException {
        public NotFound(String message) {
            super(HttpStatus.NOT_FOUND, message);
        }
    }
}