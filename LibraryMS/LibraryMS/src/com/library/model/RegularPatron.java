package com.library.model;

public class RegularPatron extends Patron {

    public RegularPatron(String patronId, String name, String email, String phone) {
        super(patronId, name, email, phone);
    }

    @Override
    public int getMaxBorrowLimit() {
        return 5;
    }

    @Override
    public String getPatronType() {
        return "REGULAR";
    }
}
