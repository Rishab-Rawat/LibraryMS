package com.library.repository;

import com.library.model.Book;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class BookRepository {

    private Map<String, Book> books = new HashMap<>();

    public void save(Book book) {
        books.put(book.getIsbn(), book);
    }

    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public List<Book> findAll() {
        return new ArrayList<>(books.values());
    }

    public boolean remove(String isbn) {
        return books.remove(isbn) != null;
    }

    public boolean existsByIsbn(String isbn) {
        return books.containsKey(isbn);
    }

    public List<Book> findAvailable() {
        List<Book> available = new ArrayList<>();
        for (Book book : books.values()) {
            if (book.isAvailable()) {
                available.add(book);
            }
        }
        return available;
    }

    public List<Book> findByBranch(String branchId) {
        List<Book> result = new ArrayList<>();
        for (Book book : books.values()) {
            if (branchId.equals(book.getBranchId())) {
                result.add(book);
            }
        }
        return result;
    }

    public int count() {
        return books.size();
    }
}
