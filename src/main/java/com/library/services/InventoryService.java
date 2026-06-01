package main.java.com.library.services;

import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.Book;
import main.java.com.library.model.LendingRecord;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InventoryService {

    private static final LibraryLogger logger = LibraryLogger.getInstance();

    private final BookService bookService;
    private final LendingService lendingService;

    public InventoryService(BookService bookService, LendingService lendingService) {
        this.bookService = bookService;
        this.lendingService = lendingService;
    }

    public int getTotalBooks() {
        return bookService.getTotalCount();
    }

    public int getAvailableCount() {
        return bookService.getAvailableBooks().size();
    }

    public int getBorrowedCount() {
        return lendingService.getAllActiveLoans().size();
    }

    public int getOverdueCount() {
        return lendingService.getOverdueLoans().size();
    }

    public List<Book> getAvailableBooks() {
        return bookService.getAvailableBooks();
    }

    public List<LendingRecord> getActiveLoans() {
        return lendingService.getAllActiveLoans();
    }

    public List<LendingRecord> getOverdueLoans() {
        return lendingService.getOverdueLoans();
    }

    /**
     * Returns a genre-to-count map across all books.
     */
    public Map<String, Integer> getGenreDistribution() {
        Map<String, Integer> distribution = new HashMap<>();
        for (Book b : bookService.getAllBooks()) {
            if (b.getGenre() != null) {
                distribution.merge(b.getGenre().toLowerCase(), 1, Integer::sum);
            }
        }
        return distribution;
    }

    public void printInventoryReport() {
        System.out.println("=== INVENTORY REPORT ===");
        System.out.println("Total books    : " + getTotalBooks());
        System.out.println("Available      : " + getAvailableCount());
        System.out.println("Borrowed       : " + getBorrowedCount());
        System.out.println("Overdue        : " + getOverdueCount());
        System.out.println("Genre breakdown:");
        getGenreDistribution().forEach((genre, count) ->
                System.out.printf("  %-20s: %d%n", genre, count));
        System.out.println("========================");
        logger.info("InventoryService: Printed inventory report.");
    }
}