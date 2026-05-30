package com.library.model;

import java.time.LocalDate;

public class LendingRecord {

    private String recordId;
    private String patronId;
    private String isbn;
    private LocalDate checkoutDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String branchId;

    public LendingRecord(String recordId, String patronId, String isbn,
                         LocalDate checkoutDate, LocalDate dueDate, String branchId) {
        this.recordId = recordId;
        this.patronId = patronId;
        this.isbn = isbn;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
        this.branchId = branchId;
        this.returnDate = null;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getIsbn() {
        return isbn;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public String getBranchId() {
        return branchId;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }

    public boolean isReturned() {
        return returnDate != null;
    }

    @Override
    public String toString() {
        return "LendingRecord [id=" + recordId + ", patron=" + patronId + ", isbn=" + isbn
                + ", checkout=" + checkoutDate + ", due=" + dueDate + ", returned=" + returnDate + "]";
    }
}
