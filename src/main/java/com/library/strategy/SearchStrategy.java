package main.java.com.library.strategy;

import main.java.com.library.model.Book;

import java.util.List;

public interface SearchStrategy {
    List<Book> search(List<Book> books, String query);
    String getStrategyName();
}
