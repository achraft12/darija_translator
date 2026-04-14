package com.assignmentparadigms.darija.exception;

public class ValidationException extends AppException {

    public ValidationException(String details) {
        super(400, "Invalid request", details);
    }
}

