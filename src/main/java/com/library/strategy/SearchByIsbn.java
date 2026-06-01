package main.java.com.library.strategy;

import main.java.com.library.model.Book;

import java.util.ArrayList;
import java.util.List;

class SearchByIsbn implements SearchStrategy {
    @Override
    public List<Book> search(List<Book> books, String query) {
        List<Book> results = new ArrayList<>();
        String normalized = query.replace("-", "").replace(" ", "");
        for (Book b : books) {
            if (b.getIsbn().replace("-", "").equals(normalized)) results.add(b);
        }
        return results;
    }

    @Override
    public String getStrategyName() { return "ISBN"; }
}
