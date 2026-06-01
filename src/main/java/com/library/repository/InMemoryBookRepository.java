package main.java.com.library.repository;

import main.java.com.library.model.Book;

import java.util.*;

public class InMemoryBookRepository implements BookRepository {

    private final Map<String, Book> store = new LinkedHashMap<>();

    @Override
    public void save(Book book) {
        store.put(book.getIsbn(), book);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        return Optional.ofNullable(store.get(isbn));
    }

    @Override
    public List<Book> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    @Override
    public List<Book> findByTitle(String title) {
        List<Book> result = new ArrayList<>();
        String lower = title.toLowerCase();
        for (Book b : store.values()) {
            if (b.getTitle().toLowerCase().contains(lower)) result.add(b);
        }
        return result;
    }

    @Override
    public List<Book> findByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        String lower = author.toLowerCase();
        for (Book b : store.values()) {
            if (b.getAuthor().toLowerCase().contains(lower)) result.add(b);
        }
        return result;
    }

    @Override
    public List<Book> findByGenre(String genre) {
        List<Book> result = new ArrayList<>();
        String lower = genre.toLowerCase();
        for (Book b : store.values()) {
            if (b.getGenre() != null && b.getGenre().toLowerCase().contains(lower)) result.add(b);
        }
        return result;
    }

    @Override
    public boolean delete(String isbn) {
        return store.remove(isbn) != null;
    }

    @Override
    public boolean exists(String isbn) {
        return store.containsKey(isbn);
    }

    @Override
    public int count() {
        return store.size();
    }
}
