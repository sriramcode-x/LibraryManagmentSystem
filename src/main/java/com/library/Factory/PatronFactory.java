package main.java.com.library.Factory;

import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.Patron;

import java.util.UUID;

public class PatronFactory {


    private static final LibraryLogger logger = LibraryLogger.getInstance();

    public Patron createPatron(String name, String email, String phone) {
        validateEmail(email);
        String patronId = "P-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Patron patron = new Patron(patronId, name, email, phone);
        logger.info("PatronFactory: Created new patron - " + patron);
        return patron;
    }

    public Patron createPatronWithId(String patronId, String name, String email, String phone) {
        validateEmail(email);
        Patron patron = new Patron(patronId, name, email, phone);
        logger.info("PatronFactory: Created patron with given ID - " + patron);
        return patron;
    }

    private void validateEmail(String email) {
        if (email != null && !email.isBlank() && !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format: " + email);
        }
    }
}
