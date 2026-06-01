package main.java.com.library.services;

import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.Book;
import main.java.com.library.model.LendingRecord;
import main.java.com.library.model.Patron;
import main.java.com.library.strategy.RecommendationStrategy;

import java.util.*;
import java.util.stream.Collectors;

public class RecommendationService {

    private static final LibraryLogger logger = LibraryLogger.getInstance();

    private RecommendationStrategy strategy;
    private final BookService bookService;
    private final PatronService patronService;

    public RecommendationService(BookService bookService, PatronService patronService) {
        this.bookService = bookService;
        this.patronService = patronService;
        // Default: genre-based
        this.strategy = new GenreBasedRecommendation();
    }

    public void setStrategy(RecommendationStrategy strategy) {
        this.strategy = strategy;
        logger.info("RecommendationService: Switched strategy to " + strategy.getStrategyName());
    }

    /**
     * Get recommendations for a patron.
     */
    public List<Book> recommend(String patronId, int limit) {
        Patron patron = patronService.findByIdOrThrow(patronId);
        List<Book> available = bookService.getAvailableBooks();

        // Exclude already borrowed books
        Set<String> borrowed = patron.getCurrentlyBorrowedIsbns();
        available = available.stream()
                .filter(b -> !borrowed.contains(b.getIsbn()))
                .collect(Collectors.toList());

        List<Book> recommendations = strategy.recommend(patron, available, limit);
        logger.info(String.format("RecommendationService[%s]: %d recommendation(s) for patron='%s'",
                strategy.getStrategyName(), recommendations.size(), patronId));
        return recommendations;
    }

    // --- Inner strategy implementations ---

    /**
     * Genre-based recommendation: recommends books matching patron's preferred genres
     * and genres from their borrowing history.
     */
    public static class GenreBasedRecommendation implements RecommendationStrategy {

        @Override
        public List<Book> recommend(Patron patron, List<Book> availableBooks, int limit) {
            // Build genre score map from history + preferences
            Map<String, Integer> genreScore = new HashMap<>();

            for (String g : patron.getPreferredGenres()) {
                genreScore.merge(g.toLowerCase(), 3, Integer::sum); // explicit preference weighted higher
            }

            for (LendingRecord record : patron.getBorrowingHistory()) {
                // We don't have genre in LendingRecord directly, but we can infer from Book if needed
                // For demonstration, increment a generic "history" weight
                // In a full system, you'd join with book data here
            }

            // Score available books
            List<Book> scored = new ArrayList<>();
            for (Book b : availableBooks) {
                if (b.getGenre() != null) {
                    String g = b.getGenre().toLowerCase();
                    if (genreScore.containsKey(g)) {
                        scored.add(b);
                    }
                }
            }

            // Fill remaining slots with random available books if needed
            if (scored.size() < limit) {
                for (Book b : availableBooks) {
                    if (!scored.contains(b)) scored.add(b);
                    if (scored.size() >= limit) break;
                }
            }

            return scored.subList(0, Math.min(limit, scored.size()));
        }

        @Override
        public String getStrategyName() { return "GENRE_BASED"; }
    }

    /**
     * Popularity-based recommendation: recommends books most frequently borrowed by all patrons.
     * Requires a frequency map built externally.
     */
    public static class PopularityBasedRecommendation implements RecommendationStrategy {

        private final Map<String, Integer> borrowFrequency;

        public PopularityBasedRecommendation(Map<String, Integer> borrowFrequency) {
            this.borrowFrequency = borrowFrequency;
        }

        @Override
        public List<Book> recommend(Patron patron, List<Book> availableBooks, int limit) {
            List<Book> sorted = new ArrayList<>(availableBooks);
            sorted.sort((a, b) ->
                    borrowFrequency.getOrDefault(b.getIsbn(), 0)
                            .compareTo(borrowFrequency.getOrDefault(a.getIsbn(), 0)));
            return sorted.subList(0, Math.min(limit, sorted.size()));
        }

        @Override
        public String getStrategyName() { return "POPULARITY_BASED"; }
    }

    /**
     * Author-based recommendation: recommends books by authors the patron has previously read.
     */
    public static class AuthorBasedRecommendation implements RecommendationStrategy {

        private final BookService bookService;

        public AuthorBasedRecommendation(BookService bookService) {
            this.bookService = bookService;
        }

        @Override
        public List<Book> recommend(Patron patron, List<Book> availableBooks, int limit) {
            // Collect authors from borrowing history
            Set<String> likedAuthors = new HashSet<>();
            for (LendingRecord record : patron.getBorrowingHistory()) {
                bookService.findByIsbn(record.getIsbn())
                        .ifPresent(b -> likedAuthors.add(b.getAuthor().toLowerCase()));
            }

            List<Book> byAuthor = new ArrayList<>();
            List<Book> others = new ArrayList<>();

            for (Book b : availableBooks) {
                if (likedAuthors.contains(b.getAuthor().toLowerCase())) {
                    byAuthor.add(b);
                } else {
                    others.add(b);
                }
            }

            List<Book> result = new ArrayList<>(byAuthor);
            result.addAll(others);
            return result.subList(0, Math.min(limit, result.size()));
        }

        @Override
        public String getStrategyName() { return "AUTHOR_BASED"; }
    }

    /**
     * Builds a borrow frequency map from all lending records.
     */
    public Map<String, Integer> buildFrequencyMap(List<LendingRecord> allRecords) {
        Map<String, Integer> freq = new HashMap<>();
        for (LendingRecord r : allRecords) {
            freq.merge(r.getIsbn(), 1, Integer::sum);
        }
        return freq;
    }
}
