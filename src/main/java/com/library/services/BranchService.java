package main.java.com.library.services;

import main.java.com.library.Observer.EventPublisher;
import main.java.com.library.Observer.LibraryEvent;
import main.java.com.library.exceptions.BookNotFoundException;
import main.java.com.library.exceptions.BranchNotFoundException;
import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.Book;
import main.java.com.library.model.Branch;

import java.util.*;

public class BranchService {

    private static final LibraryLogger logger = LibraryLogger.getInstance();

    private final Map<String, Branch> branches = new LinkedHashMap<>();
    private final EventPublisher eventPublisher;

    public BranchService(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public Branch createBranch(String branchId, String name, String address) {
        if (branches.containsKey(branchId)) {
            throw new IllegalArgumentException("Branch already exists: " + branchId);
        }
        Branch branch = new Branch(branchId, name, address);
        branches.put(branchId, branch);
        logger.info("BranchService: Created branch - " + branchId + " (" + name + ")");
        return branch;
    }

    public Branch findBranchOrThrow(String branchId) {
        Branch branch = branches.get(branchId);
        if (branch == null) throw new BranchNotFoundException("Branch not found: " + branchId);
        return branch;
    }

    public Optional<Branch> findBranch(String branchId) {
        return Optional.ofNullable(branches.get(branchId));
    }

    public List<Branch> getAllBranches() {
        return Collections.unmodifiableList(new ArrayList<>(branches.values()));
    }

    /**
     * Add a book to a specific branch.
     */
    public void addBookToBranch(String branchId, Book book) {
        Branch branch = findBranchOrThrow(branchId);
        branch.addBook(book);
        logger.info(String.format("BranchService: Added book isbn='%s' to branch='%s'", book.getIsbn(), branchId));
    }

    /**
     * Transfer a book from one branch to another.
     * Only available books can be transferred.
     */
    public void transferBook(String fromBranchId, String toBranchId, String isbn) {
        Branch from = findBranchOrThrow(fromBranchId);
        Branch to   = findBranchOrThrow(toBranchId);

        Book book = from.findBook(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book not found in branch " + fromBranchId + ": " + isbn));

        if (!book.isAvailable()) {
            throw new IllegalStateException("Only available books can be transferred. Book status: " + book.getStatus());
        }

        from.removeBook(isbn);
        book.setStatus(Book.BookStatus.TRANSFERRED);
        to.addBook(book);
        book.setStatus(Book.BookStatus.AVAILABLE);

        logger.info(String.format("BranchService: Transferred isbn='%s' from '%s' to '%s'",
                isbn, fromBranchId, toBranchId));

        eventPublisher.publish(new LibraryEvent(
                LibraryEvent.EventType.BOOK_TRANSFERRED,
                String.format("Book transferred from %s to %s", fromBranchId, toBranchId),
                null, isbn));
    }

    public List<Book> getBooksInBranch(String branchId) {
        return findBranchOrThrow(branchId).getAllBooks();
    }

    public List<Book> getAvailableBooksInBranch(String branchId) {
        return findBranchOrThrow(branchId).getAvailableBooks();
    }

    public void printBranchSummary(String branchId) {
        Branch branch = findBranchOrThrow(branchId);
        System.out.printf("Branch: %s | Total: %d | Available: %d%n",
                branch.getName(), branch.getTotalBooks(), branch.getAvailableCount());
    }
}