package com.library.exception;

public class BorrowLimitExceededException extends RuntimeException {
    public BorrowLimitExceededException(String patronId, int limit) {
        super("Patron " + patronId + " cannot borrow more than " + limit + " books.");
    }
}
