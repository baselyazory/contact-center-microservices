package com.example.callmanagement.exception;

public class ReferencedEntityNotFoundException extends RuntimeException {

    public ReferencedEntityNotFoundException(String message) {
        super(message);
    }
}