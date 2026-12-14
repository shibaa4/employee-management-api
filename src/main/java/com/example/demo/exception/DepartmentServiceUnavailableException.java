package com.example.demo.exception;

public class DepartmentServiceUnavailableException extends RuntimeException {

    public DepartmentServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
