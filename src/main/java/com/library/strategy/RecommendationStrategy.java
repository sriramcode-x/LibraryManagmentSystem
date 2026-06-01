package main.java.com.library.strategy;

import main.java.com.library.model.Book;
import main.java.com.library.model.Patron;

import java.util.List;

public interface RecommendationStrategy {
    List<Book> recommend(Patron patron, List<Book> availableBooks, int limit);
    String getStrategyName();
}
