package main.java.com.library.model;

import java.util.*;

public class Branch {
    private final String branchId;
    private String name;
    private String address;
    private final Map<String, Book> books; // isbn -> Book

    public Branch(String branchId, String name, String address) {
        if (branchId == null || branchId.isBlank()) throw new IllegalArgumentException("BranchId cannot be blank");
        this.branchId = branchId;
        this.name = name;
        this.address = address;
        this.books = new HashMap<>();
    }

    public String getBranchId() { return branchId; }
    public String getName() { return name; }
    public String getAddress() { return address; }

    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }

    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
        book.setBranchId(this.branchId);
    }

    public Optional<Book> removeBook(String isbn) {
        Book removed = books.remove(isbn);
        return Optional.ofNullable(removed);
    }

    public Optional<Book> findBook(String isbn) {
        return Optional.ofNullable(books.get(isbn));
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(new ArrayList<>(books.values()));
    }

    public List<Book> getAvailableBooks() {
        List<Book> available = new ArrayList<>();
        for (Book b : books.values()) {
            if (b.isAvailable()) available.add(b);
        }
        return Collections.unmodifiableList(available);
    }

    public int getTotalBooks() {
        return books.size();
    }

    public int getAvailableCount() {
        return (int) books.values().stream().filter(Book::isAvailable).count();
    }

    @Override
    public String toString() {
        return String.format("Branch{id='%s', name='%s', address='%s', totalBooks=%d}",
                branchId, name, address, books.size());
    }
}
