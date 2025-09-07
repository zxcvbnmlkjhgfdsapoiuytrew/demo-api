package com.example.demo_api.exception;

public class DuplicateResourceException extends RuntimeException {  // Made public
    public DuplicateResourceException(String message) {
        super(message);
    }
    
    public DuplicateResourceException(String message, Throwable cause) {
        super(message, cause);
    }
}
