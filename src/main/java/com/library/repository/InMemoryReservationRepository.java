package main.java.com.library.repository;

import main.java.com.library.model.Reservation;

import java.util.*;

public class InMemoryReservationRepository implements ReservationRepository {

    private final Map<String, Reservation> store = new LinkedHashMap<>();

    @Override
    public void save(Reservation reservation) {
        store.put(reservation.getReservationId(), reservation);
    }

    @Override
    public Optional<Reservation> findById(String reservationId) {
        return Optional.ofNullable(store.get(reservationId));
    }

    @Override
    public List<Reservation> findByIsbn(String isbn) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : store.values()) {
            if (isbn.equals(r.getIsbn())) result.add(r);
        }
        return result;
    }

    @Override
    public List<Reservation> findByPatronId(String patronId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : store.values()) {
            if (patronId.equals(r.getPatronId())) result.add(r);
        }
        return result;
    }

    @Override
    public List<Reservation> findPendingByIsbn(String isbn) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation r : store.values()) {
            if (isbn.equals(r.getIsbn()) && r.isPending()) result.add(r);
        }
        // Sort by reservedAt (FIFO queue)
        result.sort(Comparator.comparing(Reservation::getReservedAt));
        return result;
    }

    @Override
    public Optional<Reservation> findNextPendingByIsbn(String isbn) {
        List<Reservation> pending = findPendingByIsbn(isbn);
        return pending.isEmpty() ? Optional.empty() : Optional.of(pending.get(0));
    }

    @Override
    public List<Reservation> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }
}
