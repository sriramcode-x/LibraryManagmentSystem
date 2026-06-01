package main.java.com.library.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Reservation {
    public enum Status { PENDING, FULFILLED, CANCELLED, EXPIRED }

    private final String reservationId;
    private final String patronId;
    private final String isbn;
    private final LocalDateTime reservedAt;
    private Status status;
    private LocalDateTime notifiedAt;

    public Reservation(String reservationId, String patronId, String isbn) {
        this.reservationId = reservationId;
        this.patronId = patronId;
        this.isbn = isbn;
        this.reservedAt = LocalDateTime.now();
        this.status = Status.PENDING;
    }

    public String getReservationId() { return reservationId; }
    public String getPatronId() { return patronId; }
    public String getIsbn() { return isbn; }
    public LocalDateTime getReservedAt() { return reservedAt; }
    public Status getStatus() { return status; }
    public LocalDateTime getNotifiedAt() { return notifiedAt; }

    public void fulfill() {
        this.status = Status.FULFILLED;
    }

    public void cancel() {
        this.status = Status.CANCELLED;
    }

    public void expire() {
        this.status = Status.EXPIRED;
    }

    public void markNotified() {
        this.notifiedAt = LocalDateTime.now();
    }

    public boolean isPending() {
        return this.status == Status.PENDING;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reservation)) return false;
        Reservation that = (Reservation) o;
        return Objects.equals(reservationId, that.reservationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reservationId);
    }

    @Override
    public String toString() {
        return String.format("Reservation{id='%s', patron='%s', isbn='%s', status=%s, reservedAt=%s}",
                reservationId, patronId, isbn, status, reservedAt);
    }
}
