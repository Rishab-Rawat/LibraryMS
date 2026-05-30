package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.exception.BranchNotFoundException;
import com.library.logging.LibraryLogger;
import com.library.model.Book;
import com.library.model.Branch;
import com.library.repository.BookRepository;
import com.library.repository.BranchRepository;

import java.util.List;
import java.util.Optional;

public class BranchService {

    private LibraryLogger logger = LibraryLogger.getInstance();
    private BranchRepository branchRepository;
    private BookRepository bookRepository;

    public BranchService(BranchRepository branchRepository, BookRepository bookRepository) {
        this.branchRepository = branchRepository;
        this.bookRepository = bookRepository;
    }

    public Branch addBranch(String branchId, String name, String address) {
        Branch branch = new Branch(branchId, name, address);
        branchRepository.save(branch);
        logger.info("Added branch: " + name);
        return branch;
    }

    public Branch getBranch(String branchId) {
        return branchRepository.findById(branchId)
                .orElseThrow(() -> new BranchNotFoundException(branchId));
    }

    public List<Branch> getAllBranches() {
        return branchRepository.findAll();
    }

    public void assignBookToBranch(String isbn, String branchId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        Branch branch = getBranch(branchId);

        if (book.getBranchId() != null) {
            Optional<Branch> oldBranch = branchRepository.findById(book.getBranchId());
            if (oldBranch.isPresent()) {
                oldBranch.get().removeBook(isbn);
            }
        }

        book.setBranchId(branchId);
        branch.addBook(isbn);
        bookRepository.save(book);
        branchRepository.save(branch);
        logger.info("Assigned book " + isbn + " to branch " + branchId);
    }

    public void transferBook(String isbn, String fromBranchId, String toBranchId) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));

        if (!book.isAvailable()) {
            throw new RuntimeException("Cannot transfer book " + isbn + " because it is currently borrowed.");
        }

        Branch fromBranch = getBranch(fromBranchId);
        Branch toBranch = getBranch(toBranchId);

        fromBranch.removeBook(isbn);
        toBranch.addBook(isbn);
        book.setBranchId(toBranchId);

        bookRepository.save(book);
        branchRepository.save(fromBranch);
        branchRepository.save(toBranch);
        logger.info("Transferred book " + isbn + " from " + fromBranchId + " to " + toBranchId);
    }

    public List<Book> getBooksAtBranch(String branchId) {
        getBranch(branchId);
        return bookRepository.findByBranch(branchId);
    }
}
