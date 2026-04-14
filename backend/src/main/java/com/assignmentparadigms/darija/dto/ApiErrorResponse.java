package com.assignmentparadigms.darija.dto;

public class ApiErrorResponse {

    private boolean success;
    private String error;
    private String details;

    public ApiErrorResponse() {
        this.success = false;
    }

    public ApiErrorResponse(String error, String details) {
        this.success = false;
        this.error = error;
        this.details = details;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }
}

