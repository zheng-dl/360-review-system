package com.review360.exception;

import lombok.Getter;

import java.util.Map;

@Getter
public class ValidationException extends RuntimeException {
    private final String errorCode;
    private final Map<String, String> validationErrors;
    
    public ValidationException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.validationErrors = null;
    }
    
    public ValidationException(String errorCode, String message, Map<String, String> validationErrors) {
        super(message);
        this.errorCode = errorCode;
        this.validationErrors = validationErrors;
    }
}
