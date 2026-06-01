package main.java.com.library.model;

import java.time.LocalDate;

public class Loan {
    private  Book book;
    private Patron patron;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returedDate;

    public Loan(Book book, Patron patron, LocalDate issueDate, LocalDate returedDate, LocalDate dueDate) {
        this.book = book;
        this.patron = patron;
        this.issueDate = issueDate;
        this.returedDate = returedDate;
        this.dueDate = dueDate;
    }

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public Patron getPatron() {
        return patron;
    }

    public void setPatron(Patron patron) {
        this.patron = patron;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getReturedDate() {
        return returedDate;
    }

    public void setReturedDate(LocalDate returedDate) {
        this.returedDate = returedDate;
    }
}
