package main.java.com.library.model;

import java.util.*;

public class Patron {
    private final String patronId;
    private String name;
    private String email;
    private String phone;
    private final List<LendingRecord> borrowingHistory;
    private final Set<String> preferredGenres;
    private final Set<String> currentlyBorrowedIsbns;
    private final List<String> reservedIsbns;

    public Patron(String patronId, String name, String email, String phone) {
        if (patronId == null || patronId.isBlank()) throw new IllegalArgumentException("PatronId cannot be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
        this.patronId = patronId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.borrowingHistory = new ArrayList<>();
        this.preferredGenres = new LinkedHashSet<>();
        this.currentlyBorrowedIsbns = new HashSet<>();
        this.reservedIsbns = new ArrayList<>();
    }

    // Getters
    public String getPatronId() { return patronId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public List<LendingRecord> getBorrowingHistory() { return Collections.unmodifiableList(borrowingHistory); }
    public Set<String> getPreferredGenres() { return Collections.unmodifiableSet(preferredGenres); }
    public Set<String> getCurrentlyBorrowedIsbns() { return Collections.unmodifiableSet(currentlyBorrowedIsbns); }
    public List<String> getReservedIsbns() { return Collections.unmodifiableList(reservedIsbns); }

    // Setters
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    // Domain methods
    public void addBorrowingRecord(LendingRecord record) {
        borrowingHistory.add(record);
        currentlyBorrowedIsbns.add(record.getIsbn());
    }

    public void returnBook(String isbn) {
        currentlyBorrowedIsbns.remove(isbn);
    }

    public void addPreferredGenre(String genre) {
        preferredGenres.add(genre.toLowerCase());
    }

    public void addReservation(String isbn) {
        if (!reservedIsbns.contains(isbn)) reservedIsbns.add(isbn);
    }

    public void removeReservation(String isbn) {
        reservedIsbns.remove(isbn);
    }

    public boolean hasBorrowed(String isbn) {
        return currentlyBorrowedIsbns.contains(isbn);
    }

    public boolean hasReserved(String isbn) {
        return reservedIsbns.contains(isbn);
    }

    public int getTotalBooksBorrowed() {
        return borrowingHistory.size();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Patron)) return false;
        Patron patron = (Patron) o;
        return Objects.equals(patronId, patron.patronId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patronId);
    }

    @Override
    public String toString() {
        return String.format("Patron{id='%s', name='%s', email='%s', borrowed=%d}",
                patronId, name, email, currentlyBorrowedIsbns.size());
    }

}
