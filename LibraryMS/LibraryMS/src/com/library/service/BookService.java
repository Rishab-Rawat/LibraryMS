package com.library.service;

import com.library.exception.BookNotFoundException;
import com.library.logging.LibraryLogger;
import com.library.model.Book;
import com.library.repository.BookRepository;
import com.library.strategy.SearchStrategy;

import java.util.List;

public class BookService {

    private LibraryLogger logger = LibraryLogger.getInstance();
    private BookRepository bookRepository;
    private SearchStrategy searchStrategy;

    public BookService(BookRepository bookRepository, SearchStrategy searchStrategy) {
        this.bookRepository = bookRepository;
        this.searchStrategy = searchStrategy;
    }

    public Book addBook(String isbn, String title, String author, int publicationYear) {
        Book book = new Book(isbn, title, author, publicationYear);
        bookRepository.save(book);
        logger.info("Added book: " + title + " by " + author);
        return book;
    }

    public Book addBook(String isbn, String title, String author, int publicationYear, String branchId) {
        Book book = addBook(isbn, title, author, publicationYear);
        book.setBranchId(branchId);
        bookRepository.save(book);
        return book;
    }

    public Book getBook(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
    }

    public Book updateBook(String isbn, String title, String author, int publicationYear) {
        Book book = getBook(isbn);
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublicationYear(publicationYear);
        bookRepository.save(book);
        logger.info("Updated book with ISBN: " + isbn);
        return book;
    }

    public void removeBook(String isbn) {
        getBook(isbn);
        bookRepository.remove(isbn);
        logger.info("Removed book with ISBN: " + isbn);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> getAvailableBooks() {
        return bookRepository.findAvailable();
    }

    public void setSearchStrategy(SearchStrategy searchStrategy) {
        this.searchStrategy = searchStrategy;
    }

    public List<Book> search(String query) {
        return searchStrategy.search(bookRepository.findAll(), query);
    }

    public boolean exists(String isbn) {
        return bookRepository.existsByIsbn(isbn);
    }

    public int getTotalCount() {
        return bookRepository.count();
    }
}
