package com.assignmentparadigms.darija.exception;

public class AppException extends RuntimeException {

    private final int statusCode;
    private final String error;
    private final String details;

    public AppException(int statusCode, String error, String details) {
        super(details);
        this.statusCode = statusCode;
        this.error = error;
        this.details = details;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getError() {
        return error;
    }

    public String getDetails() {
        return details;
    }
}

