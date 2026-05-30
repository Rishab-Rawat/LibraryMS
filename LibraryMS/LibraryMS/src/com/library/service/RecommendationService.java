package com.library.service;

import com.library.exception.PatronNotFoundException;
import com.library.logging.LibraryLogger;
import com.library.model.Book;
import com.library.model.Patron;
import com.library.repository.BookRepository;
import com.library.repository.PatronRepository;
import com.library.strategy.RecommendationStrategy;

import java.util.List;

public class RecommendationService {

    private LibraryLogger logger = LibraryLogger.getInstance();
    private BookRepository bookRepository;
    private PatronRepository patronRepository;
    private RecommendationStrategy strategy;

    public RecommendationService(BookRepository bookRepository, PatronRepository patronRepository,
                                  RecommendationStrategy strategy) {
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.strategy = strategy;
    }

    public void setStrategy(RecommendationStrategy strategy) {
        this.strategy = strategy;
    }

    public List<Book> recommend(String patronId, int limit) {
        Patron patron = patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException(patronId));

        List<Book> allBooks = bookRepository.findAll();
        List<Book> recommendations = strategy.recommend(patron, allBooks, limit);
        logger.info("Generated " + recommendations.size() + " recommendations for patron: " + patronId);
        return recommendations;
    }
}
