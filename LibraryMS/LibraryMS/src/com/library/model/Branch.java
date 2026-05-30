package com.library.model;

import java.util.ArrayList;
import java.util.List;

public class Branch {

    private String branchId;
    private String name;
    private String address;
    private List<String> bookIsbns;

    public Branch(String branchId, String name, String address) {
        this.branchId = branchId;
        this.name = name;
        this.address = address;
        this.bookIsbns = new ArrayList<>();
    }

    public String getBranchId() {
        return branchId;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public List<String> getBookIsbns() {
        return bookIsbns;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void addBook(String isbn) {
        if (!bookIsbns.contains(isbn)) {
            bookIsbns.add(isbn);
        }
    }

    public void removeBook(String isbn) {
        bookIsbns.remove(isbn);
    }

    public boolean hasBook(String isbn) {
        return bookIsbns.contains(isbn);
    }

    @Override
    public String toString() {
        return "Branch [id=" + branchId + ", name=" + name + ", address=" + address + "]";
    }
}
