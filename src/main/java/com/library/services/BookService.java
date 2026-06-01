package main.java.com.library.services;

import main.java.com.library.Factory.BookFactory;
import main.java.com.library.Factory.StandardBookFactory;
import main.java.com.library.exceptions.BookNotFoundException;
import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.Book;
import main.java.com.library.repository.BookRepository;
import main.java.com.library.repository.InMemoryBookRepository;
import main.java.com.library.strategy.SearchContext;

import java.util.List;
import java.util.Optional;

public class BookService {

    private static final LibraryLogger logger = LibraryLogger.getInstance();

    private final BookRepository bookRepository;
    private final BookFactory bookFactory;

    public BookService() {
        this.bookRepository = new InMemoryBookRepository();
        this.bookFactory = new StandardBookFactory();
    }

    public BookService(BookRepository bookRepository, BookFactory bookFactory) {
        this.bookRepository = bookRepository;
        this.bookFactory = bookFactory;
    }

    /**
     * Add a new book using the factory for validation.
     */
    public Book addBook(String isbn, String title, String author, int year, String genre) {
        if (bookRepository.exists(isbn)) {
            logger.warn("Attempt to add duplicate ISBN: " + isbn);
            throw new IllegalArgumentException("Book with ISBN " + isbn + " already exists.");
        }
        Book book = bookFactory.createBook(isbn, title, author, year, genre);
        bookRepository.save(book);
        logger.info("BookService: Added book - " + isbn);
        return book;
    }

    /**
     * Remove a book from inventory.
     */
    public boolean removeBook(String isbn) {
        if (!bookRepository.exists(isbn)) {
            throw new BookNotFoundException("Book not found: " + isbn);
        }
        boolean removed = bookRepository.delete(isbn);
        if (removed) logger.info("BookService: Removed book - " + isbn);
        return removed;
    }

    /**
     * Update book metadata.
     */
    public Book updateBook(String isbn, String newTitle, String newAuthor, int newYear, String newGenre) {
        Book book = findByIsbnOrThrow(isbn);
        if (newTitle != null && !newTitle.isBlank()) book.setTitle(newTitle);
        if (newAuthor != null && !newAuthor.isBlank()) book.setAuthor(newAuthor);
        if (newYear > 0) book.setPublicationYear(newYear);
        if (newGenre != null && !newGenre.isBlank()) book.setGenre(newGenre);
        bookRepository.save(book);
        logger.info("BookService: Updated book - " + isbn);
        return book;
    }

    public Book findByIsbnOrThrow(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book not found: " + isbn));
    }

    public Optional<Book> findByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn);
    }

    // --- Search by strategy ---

    public List<Book> searchByTitle(String title) {
        return SearchContext.byTitle().execute(bookRepository.findAll(), title);
    }

    public List<Book> searchByAuthor(String author) {
        return SearchContext.byAuthor().execute(bookRepository.findAll(), author);
    }

    public List<Book> searchByIsbn(String isbn) {
        return SearchContext.byIsbn().execute(bookRepository.findAll(), isbn);
    }

    public List<Book> searchByGenre(String genre) {
        return SearchContext.byGenre().execute(bookRepository.findAll(), genre);
    }

    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    public List<Book> getAvailableBooks() {
        List<Book> available = new java.util.ArrayList<>();
        for (Book b : bookRepository.findAll()) {
            if (b.isAvailable()) available.add(b);
        }
        return available;
    }

    public int getTotalCount() {
        return bookRepository.count();
    }

    // Package-level: allow LendingService to persist book status changes
    BookRepository getRepository() {
        return bookRepository;
    }
}
