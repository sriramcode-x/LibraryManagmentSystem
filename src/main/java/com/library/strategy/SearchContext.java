package main.java.com.library.strategy;

import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.Book;

import java.util.List;

public class SearchContext {
    private static final LibraryLogger logger = LibraryLogger.getInstance();

    private SearchStrategy strategy;

    // Pre-built strategies
    private static final SearchStrategy BY_TITLE  = new SearchByTitle();
    private static final SearchStrategy BY_AUTHOR = new SearchByAuthor();
    private static final SearchStrategy BY_ISBN   = new SearchByIsbn();
    private static final SearchStrategy BY_GENRE  = new SearchByGenre();

    public SearchContext() {
        this.strategy = BY_TITLE; // default
    }

    public SearchContext(SearchStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(SearchStrategy strategy) {
        this.strategy = strategy;
    }

    /** Convenience factory methods */
    public static SearchContext byTitle()  { return new SearchContext(BY_TITLE); }
    public static SearchContext byAuthor() { return new SearchContext(BY_AUTHOR); }
    public static SearchContext byIsbn()   { return new SearchContext(BY_ISBN); }
    public static SearchContext byGenre()  { return new SearchContext(BY_GENRE); }

    /**
     * Execute search using the current strategy.
     */
    public List<Book> execute(List<Book> books, String query) {
        logger.info(String.format("Search[%s]: query='%s'", strategy.getStrategyName(), query));
        List<Book> results = strategy.search(books, query);
        logger.info(String.format("Search[%s]: found %d result(s)", strategy.getStrategyName(), results.size()));
        return results;
    }

    public String getCurrentStrategy() {
        return strategy.getStrategyName();
    }
}
