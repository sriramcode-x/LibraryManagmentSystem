package main.java.com.library.Factory;

import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.Book;

public class StandardBookFactory implements BookFactory{
    private static final LibraryLogger logger = LibraryLogger.getInstance();

    @Override
    public Book createBook(String isbn, String title, String author, int publicationYear, String genre) {
        validateIsbn(isbn);
        int currentYear = java.time.Year.now().getValue();
        if (publicationYear < 1000 || publicationYear > currentYear) {
            throw new IllegalArgumentException("Publication year must be between 1000 and " + currentYear);
        }
        Book book = new Book(isbn, title, author, publicationYear, genre);
        logger.info("BookFactory: Created new book - " + book);
        return book;
    }

    private void validateIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN cannot be blank");
        }
        // Remove dashes for validation
        String cleaned = isbn.replace("-", "").replace(" ", "");
        if (cleaned.length() != 10 && cleaned.length() != 13) {
            throw new IllegalArgumentException("ISBN must be 10 or 13 digits: " + isbn);
        }
    }
}
