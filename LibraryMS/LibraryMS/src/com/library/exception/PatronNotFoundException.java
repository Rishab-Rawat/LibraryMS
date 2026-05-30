package com.library.exception;

public class PatronNotFoundException extends RuntimeException {
    public PatronNotFoundException(String patronId) {
        super("No patron found with ID: " + patronId);
    }
}
