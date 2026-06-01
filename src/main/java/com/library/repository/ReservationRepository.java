package main.java.com.library.repository;

import main.java.com.library.model.Reservation;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository {
    void save(Reservation reservation);
    Optional<Reservation> findById(String reservationId);
    List<Reservation> findByIsbn(String isbn);
    List<Reservation> findByPatronId(String patronId);
    List<Reservation> findPendingByIsbn(String isbn);
    Optional<Reservation> findNextPendingByIsbn(String isbn);
    List<Reservation> findAll();
}
