package main.java.com.library.Factory;

import main.java.com.library.model.Book;

public interface BookFactory {
    Book createBook(String isbn, String title, String author, int publicationYear, String genre);
}
