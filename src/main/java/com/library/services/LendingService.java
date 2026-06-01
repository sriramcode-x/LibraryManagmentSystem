package main.java.com.library.services;

import main.java.com.library.Observer.EventPublisher;
import main.java.com.library.Observer.LibraryEvent;
import main.java.com.library.exceptions.LendingException;
import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.Book;
import main.java.com.library.model.LendingRecord;
import main.java.com.library.model.Patron;
import main.java.com.library.model.Reservation;
import main.java.com.library.repository.InMemoryLendingRepository;
import main.java.com.library.repository.LendingRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class LendingService {

    private static final LibraryLogger logger = LibraryLogger.getInstance();

    private final LendingRepository lendingRepository;
    private final BookService bookService;
    private final PatronService patronService;
    private final ReservationService reservationService;
    private final EventPublisher eventPublisher;

    public LendingService(BookService bookService,
                          PatronService patronService,
                          ReservationService reservationService,
                          EventPublisher eventPublisher) {
        this.lendingRepository = new InMemoryLendingRepository();
        this.bookService = bookService;
        this.patronService = patronService;
        this.reservationService = reservationService;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Checkout a book to a patron.
     */
    public LendingRecord checkoutBook(String patronId, String isbn) {
        Patron patron = patronService.findByIdOrThrow(patronId);
        Book book = bookService.findByIsbnOrThrow(isbn);

        if (!book.isAvailable()) {
            throw new LendingException("Book '" + book.getTitle() + "' is not available. Status: " + book.getStatus());
        }

        if (patron.hasBorrowed(isbn)) {
            throw new LendingException("Patron already has this book checked out: " + isbn);
        }

        // Check for reservations: if someone else reserved it first, block checkout
        Optional<Reservation> nextReservation = reservationService.getNextReservation(isbn);
        if (nextReservation.isPresent() && !nextReservation.get().getPatronId().equals(patronId)) {
            throw new LendingException("Book '" + book.getTitle() + "' is reserved by another patron.");
        }

        // Fulfill reservation if this patron had one
        if (patron.hasReserved(isbn)) {
            reservationService.fulfillReservation(isbn, patronId);
        }

        // Perform checkout
        String recordId = "LR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String branchId = book.getBranchId() != null ? book.getBranchId() : "DEFAULT";
        LendingRecord record = new LendingRecord(recordId, patronId, isbn, branchId);

        book.setStatus(Book.BookStatus.BORROWED);
        patron.addBorrowingRecord(record);
        lendingRepository.save(record);

        logger.info(String.format("LendingService: Checkout - patron='%s' isbn='%s' record='%s'",
                patronId, isbn, recordId));

        eventPublisher.publish(new LibraryEvent(
                LibraryEvent.EventType.BOOK_CHECKED_OUT,
                "Book checked out: " + book.getTitle(),
                patronId, isbn));

        return record;
    }

    /**
     * Return a book from a patron.
     */
    public LendingRecord returnBook(String patronId, String isbn) {
        Patron patron = patronService.findByIdOrThrow(patronId);
        Book book = bookService.findByIsbnOrThrow(isbn);

        if (!patron.hasBorrowed(isbn)) {
            throw new LendingException("Patron does not have this book checked out: " + isbn);
        }

        // Find the active lending record
        LendingRecord record = findActiveRecord(patronId, isbn)
                .orElseThrow(() -> new LendingException("No active lending record found for patron=" + patronId + ", isbn=" + isbn));

        record.markReturned();
        book.setStatus(Book.BookStatus.AVAILABLE);
        patron.returnBook(isbn);
        lendingRepository.save(record);

        logger.info(String.format("LendingService: Return - patron='%s' isbn='%s'", patronId, isbn));

        eventPublisher.publish(new LibraryEvent(
                LibraryEvent.EventType.BOOK_RETURNED,
                "Book returned: " + book.getTitle(),
                patronId, isbn));

        // Notify next patron in reservation queue
        reservationService.notifyNextInQueue(isbn);

        return record;
    }

    public Optional<LendingRecord> findActiveRecord(String patronId, String isbn) {
        List<LendingRecord> records = lendingRepository.findByPatronId(patronId);
        for (LendingRecord r : records) {
            if (r.getIsbn().equals(isbn) &&
                    (r.getStatus() == LendingRecord.Status.ACTIVE || r.getStatus() == LendingRecord.Status.OVERDUE)) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    public List<LendingRecord> getPatronHistory(String patronId) {
        return lendingRepository.findByPatronId(patronId);
    }

    public List<LendingRecord> getAllActiveLoans() {
        return lendingRepository.findActive();
    }

    public List<LendingRecord> getOverdueLoans() {
        return lendingRepository.findOverdue();
    }

    public List<LendingRecord> getAllRecords() {
        return lendingRepository.findAll();
    }

    /**
     * Trigger overdue checks and fire events for overdue books.
     */
    public void checkAndNotifyOverdue() {
        List<LendingRecord> overdue = lendingRepository.findOverdue();
        for (LendingRecord r : overdue) {
            eventPublisher.publish(new LibraryEvent(
                    LibraryEvent.EventType.BOOK_OVERDUE,
                    "Book is overdue",
                    r.getPatronId(), r.getIsbn()));
        }
        logger.info("LendingService: Overdue check completed, found " + overdue.size() + " overdue book(s).");
    }
}


