package main.java.com.library.model;

import java.time.LocalDate;
import java.util.Objects;

public class LendingRecord {

    public enum Status {ACTIVE, RETURNED, OVERDUE}

    private final String recordId;
    private final String patronId;
    private final String isbn;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private Status status;
    private final String branchId;

    private static final int DEFAULT_LOAN_DAYS = 14;

    public LendingRecord(String recordId, String patronId, String isbn, String branchId) {
        this.recordId = recordId;
        this.patronId = patronId;
        this.isbn = isbn;
        this.branchId = branchId;
        this.checkoutDate = LocalDate.now();
        this.dueDate = LocalDate.now().plusDays(DEFAULT_LOAN_DAYS);
        this.status = Status.ACTIVE;
    }

    public String getRecordId() {
        return recordId;
    }

    public String getPatronId() {
        return patronId;
    }

    public String getIsbn() {
        return isbn;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public Status getStatus() {
        return status;
    }

    public String getBranchId() {
        return branchId;
    }

    public void markReturned() {
        this.returnDate = LocalDate.now();
        this.status = Status.RETURNED;
    }

    public boolean isOverdue() {
        return status == Status.ACTIVE && LocalDate.now().isAfter(dueDate);
    }

    public void updateStatus() {
        if (status == Status.ACTIVE && isOverdue()) {
            status = Status.OVERDUE;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LendingRecord)) return false;
        LendingRecord that = (LendingRecord) o;
        return Objects.equals(recordId, that.recordId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(recordId);
    }

    @Override
    public String toString() {
        return String.format("LendingRecord{id='%s', patron='%s', isbn='%s', checkout=%s, due=%s, status=%s}",
                recordId, patronId, isbn, checkoutDate, dueDate, status);
    }
}