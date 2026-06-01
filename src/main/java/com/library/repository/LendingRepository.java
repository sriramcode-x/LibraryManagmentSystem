package main.java.com.library.repository;

import main.java.com.library.model.LendingRecord;

import java.util.List;
import java.util.Optional;

public interface LendingRepository {
    void save(LendingRecord record);
    Optional<LendingRecord> findById(String recordId);
    List<LendingRecord> findByPatronId(String patronId);
    List<LendingRecord> findByIsbn(String isbn);
    List<LendingRecord> findActive();
    List<LendingRecord> findOverdue();
    List<LendingRecord> findAll();
}
