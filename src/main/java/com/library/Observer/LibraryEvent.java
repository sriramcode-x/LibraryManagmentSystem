package main.java.com.library.Observer;

import java.time.LocalDateTime;

public class LibraryEvent {
    public enum EventType {
        BOOK_CHECKED_OUT,
        BOOK_RETURNED,
        BOOK_RESERVED,
        RESERVATION_AVAILABLE,
        RESERVATION_CANCELLED,
        BOOK_OVERDUE,
        BOOK_TRANSFERRED,
        PATRON_REGISTERED
    }

    private final EventType type;
    private final String message;
    private final String patronId;
    private final String isbn;
    private final LocalDateTime occurredAt;

    public LibraryEvent(EventType type, String message, String patronId, String isbn) {
        this.type = type;
        this.message = message;
        this.patronId = patronId;
        this.isbn = isbn;
        this.occurredAt = LocalDateTime.now();
    }

    public EventType getType() { return type; }
    public String getMessage() { return message; }
    public String getPatronId() { return patronId; }
    public String getIsbn() { return isbn; }
    public LocalDateTime getOccurredAt() { return occurredAt; }

    @Override
    public String toString() {
        return String.format("[%s] %s | patron=%s isbn=%s", type, message, patronId, isbn);
    }
}
