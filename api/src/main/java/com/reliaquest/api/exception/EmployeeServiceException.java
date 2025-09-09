package com.reliaquest.api.exception;

public class EmployeeServiceException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EmployeeServiceException(String message, Exception ex) {
        super(message, ex);
    }
}
