package com.library.strategy;

import com.library.model.Book;
import java.util.ArrayList;
import java.util.List;

public class SearchByIsbn implements SearchStrategy {

    @Override
    public List<Book> search(List<Book> books, String query) {
        List<Book> result = new ArrayList<>();
        for (Book book : books) {
            if (book.getIsbn().equalsIgnoreCase(query.trim())) {
                result.add(book);
            }
        }
        return result;
    }

    @Override
    public String getStrategyName() {
        return "SearchByIsbn";
    }
}
