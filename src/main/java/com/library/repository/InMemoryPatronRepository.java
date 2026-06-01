package main.java.com.library.repository;

import main.java.com.library.model.Patron;

import java.util.*;

public class InMemoryPatronRepository implements PatronRepository {

    private final Map<String, Patron> store = new LinkedHashMap<>();

    @Override
    public void save(Patron patron) {
        store.put(patron.getPatronId(), patron);
    }

    @Override
    public Optional<Patron> findById(String patronId) {
        return Optional.ofNullable(store.get(patronId));
    }

    @Override
    public List<Patron> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }

    @Override
    public Optional<Patron> findByEmail(String email) {
        for (Patron p : store.values()) {
            if (email.equalsIgnoreCase(p.getEmail())) return Optional.of(p);
        }
        return Optional.empty();
    }

    @Override
    public boolean delete(String patronId) {
        return store.remove(patronId) != null;
    }

    @Override
    public boolean exists(String patronId) {
        return store.containsKey(patronId);
    }

    @Override
    public int count() {
        return store.size();
    }
}
