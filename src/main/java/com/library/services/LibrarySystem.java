package main.java.com.library.services;

import main.java.com.library.Observer.AuditObserver;
import main.java.com.library.Observer.EventPublisher;
import main.java.com.library.Observer.LibraryEvent;
import main.java.com.library.Observer.NotificationObserver;
import main.java.com.library.model.*;

import java.util.List;
// facade
public class LibrarySystem {

    private final BookService bookService;
    private final PatronService patronService;
    private final ReservationService reservationService;
    private final LendingService lendingService;
    private final BranchService branchService;
    private final RecommendationService recommendationService;
    private final InventoryService inventoryService;
    private final EventPublisher eventPublisher;
    private final AuditObserver auditObserver;
    private final NotificationObserver notificationObserver;

    public LibrarySystem() {
        // Setup event bus
        this.eventPublisher = new EventPublisher();
        this.auditObserver = new AuditObserver();
        this.notificationObserver = new NotificationObserver();
        eventPublisher.subscribe(auditObserver);
        eventPublisher.subscribe(notificationObserver);

        // Wire services
        this.bookService = new BookService();
        this.patronService = new PatronService();
        this.reservationService = new ReservationService(bookService, patronService, eventPublisher);
        this.lendingService = new LendingService(bookService, patronService, reservationService, eventPublisher);
        this.branchService = new BranchService(eventPublisher);
        this.recommendationService = new RecommendationService(bookService, patronService);
        this.inventoryService = new InventoryService(bookService, lendingService);
    }

    //Book operations
    public Book addBook(String isbn, String title, String author, int year, String genre) {
        return bookService.addBook(isbn, title, author, year, genre);
    }

    public boolean removeBook(String isbn) {
        return bookService.removeBook(isbn);
    }

    public Book updateBook(String isbn, String title, String author, int year, String genre) {
        return bookService.updateBook(isbn, title, author, year, genre);
    }

    public List<Book> searchByTitle(String title) { return bookService.searchByTitle(title); }
    public List<Book> searchByAuthor(String author) { return bookService.searchByAuthor(author); }
    public List<Book> searchByIsbn(String isbn) { return bookService.searchByIsbn(isbn); }
    public List<Book> searchByGenre(String genre) { return bookService.searchByGenre(genre); }
    public List<Book> getAllBooks() { return bookService.getAllBooks(); }

    // --- Patron operations ---
    public Patron registerPatron(String name, String email, String phone) {
        Patron patron = patronService.registerPatron(name, email, phone);
        eventPublisher.publish(new LibraryEvent(
                LibraryEvent.EventType.PATRON_REGISTERED, "New patron registered", patron.getPatronId(), null));
        return patron;
    }

    public Patron registerPatronWithId(String id, String name, String email, String phone) {
        return patronService.registerPatronWithId(id, name, email, phone);
    }

    public Patron updatePatron(String patronId, String name, String email, String phone) {
        return patronService.updatePatron(patronId, name, email, phone);
    }

    public void addPatronGenrePreference(String patronId, String genre) {
        patronService.addPreferredGenre(patronId, genre);
    }

    public List<LendingRecord> getPatronHistory(String patronId) {
        return lendingService.getPatronHistory(patronId);
    }

    // Lending operations
    public LendingRecord checkoutBook(String patronId, String isbn) {
        return lendingService.checkoutBook(patronId, isbn);
    }

    public LendingRecord returnBook(String patronId, String isbn) {
        return lendingService.returnBook(patronId, isbn);
    }

    public List<LendingRecord> getOverdueLoans() { return lendingService.getOverdueLoans(); }
    public void checkAndNotifyOverdue() { lendingService.checkAndNotifyOverdue(); }

    // Reservation operations
    public Reservation reserveBook(String patronId, String isbn) {
        return reservationService.reserveBook(patronId, isbn);
    }

    public void cancelReservation(String patronId, String isbn) {
        reservationService.cancelReservation(patronId, isbn);
    }

    // Branch operations
    public Branch createBranch(String branchId, String name, String address) {
        return branchService.createBranch(branchId, name, address);
    }

    public void addBookToBranch(String branchId, Book book) {
        branchService.addBookToBranch(branchId, book);
    }

    public void transferBook(String fromBranch, String toBranch, String isbn) {
        branchService.transferBook(fromBranch, toBranch, isbn);
    }

    // Recommendations
    public List<Book> getRecommendations(String patronId, int limit) {
        return recommendationService.recommend(patronId, limit);
    }

    // Inventory
    public void printInventoryReport() { inventoryService.printInventoryReport(); }
    public InventoryService getInventoryService() { return inventoryService; }

    // Audit
    public List<LibraryEvent> getAuditTrail() { return auditObserver.getAuditTrail(); }
    public List<String> getNotifications() { return notificationObserver.getNotificationLog(); }

    // Accessors for direct service use
    public BookService getBookService() { return bookService; }
    public PatronService getPatronService() { return patronService; }
    public LendingService getLendingService() { return lendingService; }
    public ReservationService getReservationService() { return reservationService; }
    public BranchService getBranchService() { return branchService; }
    public RecommendationService getRecommendationService() { return recommendationService; }
}
