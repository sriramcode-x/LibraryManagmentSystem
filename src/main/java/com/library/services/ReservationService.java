package main.java.com.library.services;

import main.java.com.library.Observer.EventPublisher;
import main.java.com.library.Observer.LibraryEvent;
import main.java.com.library.exceptions.LendingException;
import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.Book;
import main.java.com.library.model.Patron;
import main.java.com.library.model.Reservation;
import main.java.com.library.repository.InMemoryReservationRepository;
import main.java.com.library.repository.ReservationRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ReservationService {

    private static final LibraryLogger logger = LibraryLogger.getInstance();

    private final ReservationRepository reservationRepository;
    private final BookService bookService;
    private final PatronService patronService;
    private final EventPublisher eventPublisher;

    public ReservationService(BookService bookService,
                              PatronService patronService,
                              EventPublisher eventPublisher) {
        this.reservationRepository = new InMemoryReservationRepository();
        this.bookService = bookService;
        this.patronService = patronService;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Reserve a book for a patron (book must be borrowed or reserved by someone else).
     */
    public Reservation reserveBook(String patronId, String isbn) {
        Patron patron = patronService.findByIdOrThrow(patronId);
        Book book = bookService.findByIsbnOrThrow(isbn);

        if (book.isAvailable()) {
            throw new LendingException("Book is currently available. Please check it out instead of reserving.");
        }

        if (patron.hasReserved(isbn)) {
            throw new LendingException("Patron already has a reservation for: " + isbn);
        }

        if (patron.hasBorrowed(isbn)) {
            throw new LendingException("Patron already has this book checked out: " + isbn);
        }

        String reservationId = "RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Reservation reservation = new Reservation(reservationId, patronId, isbn);
        reservationRepository.save(reservation);
        patron.addReservation(isbn);

        logger.info(String.format("ReservationService: Reserved isbn='%s' for patron='%s'", isbn, patronId));

        eventPublisher.publish(new LibraryEvent(
                LibraryEvent.EventType.BOOK_RESERVED,
                "Book reserved: " + book.getTitle(),
                patronId, isbn));

        return reservation;
    }

    /**
     * Cancel a reservation.
     */
    public void cancelReservation(String patronId, String isbn) {
        Patron patron = patronService.findByIdOrThrow(patronId);
        List<Reservation> reservations = reservationRepository.findByPatronId(patronId);
        for (Reservation r : reservations) {
            if (r.getIsbn().equals(isbn) && r.isPending()) {
                r.cancel();
                patron.removeReservation(isbn);
                reservationRepository.save(r);
                logger.info("ReservationService: Cancelled reservation for patron=" + patronId + " isbn=" + isbn);

                eventPublisher.publish(new LibraryEvent(
                        LibraryEvent.EventType.RESERVATION_CANCELLED,
                        "Reservation cancelled",
                        patronId, isbn));
                return;
            }
        }
        throw new LendingException("No pending reservation found for patron=" + patronId + " isbn=" + isbn);
    }

    /**
     * Fulfill a reservation (called when patron checks out the reserved book).
     */
    void fulfillReservation(String isbn, String patronId) {
        List<Reservation> pending = reservationRepository.findPendingByIsbn(isbn);
        for (Reservation r : pending) {
            if (r.getPatronId().equals(patronId)) {
                r.fulfill();
                patronService.findByIdOrThrow(patronId).removeReservation(isbn);
                reservationRepository.save(r);
                logger.info("ReservationService: Fulfilled reservation for patron=" + patronId + " isbn=" + isbn);
                return;
            }
        }
    }

    /**
     * Notify the next patron in queue when a book becomes available.
     */
    void notifyNextInQueue(String isbn) {
        Optional<Reservation> next = reservationRepository.findNextPendingByIsbn(isbn);
        next.ifPresent(reservation -> {
            reservation.markNotified();
            reservationRepository.save(reservation);
            logger.info("ReservationService: Notifying patron=" + reservation.getPatronId() + " - book available isbn=" + isbn);
            eventPublisher.publish(new LibraryEvent(
                    LibraryEvent.EventType.RESERVATION_AVAILABLE,
                    "Reserved book is now available",
                    reservation.getPatronId(), isbn));
        });
    }

    public Optional<Reservation> getNextReservation(String isbn) {
        return reservationRepository.findNextPendingByIsbn(isbn);
    }

    public List<Reservation> getReservationsForBook(String isbn) {
        return reservationRepository.findByIsbn(isbn);
    }

    public List<Reservation> getPatronReservations(String patronId) {
        return reservationRepository.findByPatronId(patronId);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
}
