package com.example.demo_api.exception;

public class ErrorResponse {  // Made public
    private boolean success;
    private String message;
    private Object errors;
    private long timestamp;
    private String path;
    
    public ErrorResponse() {
        this.success = false;
        this.timestamp = System.currentTimeMillis();
    }
    
    public ErrorResponse(String message, Object errors, String path) {
        this();
        this.message = message;
        this.errors = errors;
        this.path = path;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Object getErrors() {
        return errors;
    }
    
    public void setErrors(Object errors) {
        this.errors = errors;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getPath() {
        return path;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
}