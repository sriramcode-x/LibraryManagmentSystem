package main.java.com.library.services;

import main.java.com.library.Factory.PatronFactory;
import main.java.com.library.exceptions.PatronNotFoundException;
import main.java.com.library.logging.LibraryLogger;
import main.java.com.library.model.LendingRecord;
import main.java.com.library.model.Patron;
import main.java.com.library.repository.InMemoryPatronRepository;
import main.java.com.library.repository.PatronRepository;

import java.util.List;
import java.util.Optional;

public class PatronService {

    private static final LibraryLogger logger = LibraryLogger.getInstance();

    private final PatronRepository patronRepository;
    private final PatronFactory patronFactory;

    public PatronService() {
        this.patronRepository = new InMemoryPatronRepository();
        this.patronFactory = new PatronFactory();
    }

    public PatronService(PatronRepository patronRepository, PatronFactory patronFactory) {
        this.patronRepository = patronRepository;
        this.patronFactory = patronFactory;
    }

    public Patron registerPatron(String name, String email, String phone) {
        // Check email uniqueness
        if (email != null && !email.isBlank()) {
            Optional<Patron> existing = patronRepository.findByEmail(email);
            if (existing.isPresent()) {
                throw new IllegalArgumentException("Patron with email already exists: " + email);
            }
        }
        Patron patron = patronFactory.createPatron(name, email, phone);
        patronRepository.save(patron);
        logger.info("PatronService: Registered patron - " + patron.getPatronId());
        return patron;
    }

    public Patron registerPatronWithId(String id, String name, String email, String phone) {
        if (patronRepository.exists(id)) {
            throw new IllegalArgumentException("Patron with ID already exists: " + id);
        }
        Patron patron = patronFactory.createPatronWithId(id, name, email, phone);
        patronRepository.save(patron);
        logger.info("PatronService: Registered patron with ID - " + id);
        return patron;
    }

    public Patron updatePatron(String patronId, String name, String email, String phone) {
        Patron patron = findByIdOrThrow(patronId);
        if (name != null && !name.isBlank()) patron.setName(name);
        if (email != null && !email.isBlank()) patron.setEmail(email);
        if (phone != null && !phone.isBlank()) patron.setPhone(phone);
        patronRepository.save(patron);
        logger.info("PatronService: Updated patron - " + patronId);
        return patron;
    }

    public boolean removePatron(String patronId) {
        findByIdOrThrow(patronId);
        boolean removed = patronRepository.delete(patronId);
        if (removed) logger.info("PatronService: Removed patron - " + patronId);
        return removed;
    }

    public Patron findByIdOrThrow(String patronId) {
        return patronRepository.findById(patronId)
                .orElseThrow(() -> new PatronNotFoundException("Patron not found: " + patronId));
    }

    public Optional<Patron> findById(String patronId) {
        return patronRepository.findById(patronId);
    }

    public Optional<Patron> findByEmail(String email) {
        return patronRepository.findByEmail(email);
    }

    public List<Patron> getAllPatrons() {
        return patronRepository.findAll();
    }

    public List<LendingRecord> getBorrowingHistory(String patronId) {
        return findByIdOrThrow(patronId).getBorrowingHistory();
    }

    public void addPreferredGenre(String patronId, String genre) {
        Patron patron = findByIdOrThrow(patronId);
        patron.addPreferredGenre(genre);
        logger.info("PatronService: Added genre preference '" + genre + "' for patron " + patronId);
    }

    PatronRepository getRepository() {
        return patronRepository;
    }
}