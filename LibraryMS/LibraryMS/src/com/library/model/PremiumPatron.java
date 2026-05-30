package com.library.model;

public class PremiumPatron extends Patron {

    public PremiumPatron(String patronId, String name, String email, String phone) {
        super(patronId, name, email, phone);
    }

    @Override
    public int getMaxBorrowLimit() {
        return 15;
    }

    @Override
    public String getPatronType() {
        return "PREMIUM";
    }
}
