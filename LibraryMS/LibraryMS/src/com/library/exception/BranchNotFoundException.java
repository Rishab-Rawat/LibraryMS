package com.library.exception;

public class BranchNotFoundException extends RuntimeException {
    public BranchNotFoundException(String branchId) {
        super("No branch found with ID: " + branchId);
    }
}
