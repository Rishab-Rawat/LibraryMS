package com.library.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Patron {

    private final String patronId;
    private String name;
    private String email;
    private String phone;
    private List<LendingRecord> borrowingHistory;
    private List<String> reservedIsbns;

    public Patron(String patronId, String name, String email, String phone) {
        this.patronId = patronId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.borrowingHistory = new ArrayList<>();
        this.reservedIsbns = new ArrayList<>();
    }

    public abstract int getMaxBorrowLimit();

    public abstract String getPatronType();

    public String getPatronId() {
        return patronId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public List<LendingRecord> getBorrowingHistory() {
        return borrowingHistory;
    }

    public List<String> getReservedIsbns() {
        return reservedIsbns;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void addToHistory(LendingRecord record) {
        borrowingHistory.add(record);
    }

    public void addReservation(String isbn) {
        if (!reservedIsbns.contains(isbn)) {
            reservedIsbns.add(isbn);
        }
    }

    public void removeReservation(String isbn) {
        reservedIsbns.remove(isbn);
    }

    public int getCurrentBorrowCount() {
        int count = 0;
        for (LendingRecord record : borrowingHistory) {
            if (record.getReturnDate() == null) {
                count++;
            }
        }
        return count;
    }

    public boolean canBorrowMore() {
        return getCurrentBorrowCount() < getMaxBorrowLimit();
    }

    @Override
    public String toString() {
        return "Patron [id=" + patronId + ", name=" + name + ", type=" + getPatronType() + ", email=" + email + "]";
    }
}
