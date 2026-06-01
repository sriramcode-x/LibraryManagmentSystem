package main.java.com.library.Observer;

import main.java.com.library.logging.LibraryLogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AuditObserver implements LibraryObserver{

    private static final LibraryLogger logger = LibraryLogger.getInstance();
    private final List<LibraryEvent> auditTrail = new ArrayList<>();

    @Override
    public void onEvent(LibraryEvent event) {
        auditTrail.add(event);
        logger.info("[AUDIT] " + event.toString());
    }

    public List<LibraryEvent> getAuditTrail() {
        return Collections.unmodifiableList(auditTrail);
    }

    public List<LibraryEvent> getEventsByType(LibraryEvent.EventType type) {
        List<LibraryEvent> filtered = new ArrayList<>();
        for (LibraryEvent event : auditTrail) {
            if (event.getType() == type) filtered.add(event);
        }
        return filtered;
    }

    public List<LibraryEvent> getEventsByPatron(String patronId) {
        List<LibraryEvent> filtered = new ArrayList<>();
        for (LibraryEvent event : auditTrail) {
            if (patronId.equals(event.getPatronId())) filtered.add(event);
        }
        return filtered;
    }
}
