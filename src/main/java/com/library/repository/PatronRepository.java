package main.java.com.library.repository;

import main.java.com.library.model.Patron;

import java.util.List;
import java.util.Optional;

public interface PatronRepository {
    void save(Patron patron);
    Optional<Patron> findById(String patronId);
    List<Patron> findAll();
    Optional<Patron> findByEmail(String email);
    boolean delete(String patronId);
    boolean exists(String patronId);
    int count();
}
