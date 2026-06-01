package main.java.com.library.strategy;

import main.java.com.library.model.Book;

import java.util.ArrayList;
import java.util.List;

public class SearchByTitle implements SearchStrategy{
    @Override
    public List<Book> search(List<Book> books, String query) {
        List<Book> results = new ArrayList<>();
        String lower = query.toLowerCase();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(lower)) results.add(b);
        }
        return results;
    }

    @Override
    public String getStrategyName() { return "TITLE"; }
}
