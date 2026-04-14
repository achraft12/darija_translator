package com.assignmentparadigms.darija.exception;

public class ProviderException extends AppException {

    public ProviderException(int statusCode, String error, String details) {
        super(statusCode, error, details);
    }
}

