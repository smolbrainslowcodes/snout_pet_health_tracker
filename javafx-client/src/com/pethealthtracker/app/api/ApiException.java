package com.pethealthtracker.app.api;

/**
 * Thrown when the API returns a non-success HTTP status or the response cannot be parsed.
 */
public class ApiException extends Exception {

    private final int statusCode;

    public ApiException(String message) {
        this(message, 0);
    }

    public ApiException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public ApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
