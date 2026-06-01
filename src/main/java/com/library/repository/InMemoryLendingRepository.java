package main.java.com.library.repository;

import main.java.com.library.model.LendingRecord;

import java.util.*;

public class InMemoryLendingRepository implements LendingRepository {

    private final Map<String, LendingRecord> store = new LinkedHashMap<>();

    @Override
    public void save(LendingRecord record) {
        store.put(record.getRecordId(), record);
    }

    @Override
    public Optional<LendingRecord> findById(String recordId) {
        return Optional.ofNullable(store.get(recordId));
    }

    @Override
    public List<LendingRecord> findByPatronId(String patronId) {
        List<LendingRecord> result = new ArrayList<>();
        for (LendingRecord r : store.values()) {
            if (patronId.equals(r.getPatronId())) result.add(r);
        }
        return result;
    }

    @Override
    public List<LendingRecord> findByIsbn(String isbn) {
        List<LendingRecord> result = new ArrayList<>();
        for (LendingRecord r : store.values()) {
            if (isbn.equals(r.getIsbn())) result.add(r);
        }
        return result;
    }

    @Override
    public List<LendingRecord> findActive() {
        List<LendingRecord> result = new ArrayList<>();
        for (LendingRecord r : store.values()) {
            if (r.getStatus() == LendingRecord.Status.ACTIVE ||
                    r.getStatus() == LendingRecord.Status.OVERDUE) result.add(r);
        }
        return result;
    }

    @Override
    public List<LendingRecord> findOverdue() {
        List<LendingRecord> result = new ArrayList<>();
        for (LendingRecord r : store.values()) {
            r.updateStatus();
            if (r.getStatus() == LendingRecord.Status.OVERDUE) result.add(r);
        }
        return result;
    }

    @Override
    public List<LendingRecord> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(store.values()));
    }
}
