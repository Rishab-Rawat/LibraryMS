package com.library.strategy;

import com.library.model.Book;
import com.library.model.LendingRecord;
import com.library.model.Patron;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AuthorBasedRecommendation implements RecommendationStrategy {

    private Map<String, Book> bookRegistry;

    public AuthorBasedRecommendation(Map<String, Book> bookRegistry) {
        this.bookRegistry = bookRegistry;
    }

    @Override
    public List<Book> recommend(Patron patron, List<Book> allBooks, int limit) {
        Set<String> authorsRead = new HashSet<>();
        Set<String> isbnRead = new HashSet<>();

        for (LendingRecord record : patron.getBorrowingHistory()) {
            isbnRead.add(record.getIsbn());
            Book b = bookRegistry.get(record.getIsbn());
            if (b != null) {
                authorsRead.add(b.getAuthor());
            }
        }

        List<Book> recommendations = new ArrayList<>();
        for (Book book : allBooks) {
            if (authorsRead.contains(book.getAuthor()) && !isbnRead.contains(book.getIsbn()) && book.isAvailable()) {
                recommendations.add(book);
                if (recommendations.size() >= limit) {
                    break;
                }
            }
        }
        return recommendations;
    }

    @Override
    public String getStrategyName() {
        return "AuthorBasedRecommendation";
    }
}
