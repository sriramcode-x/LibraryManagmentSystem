package main.java.com.library.Observer;

import main.java.com.library.logging.LibraryLogger;

import java.util.ArrayList;
import java.util.List;

public class NotificationObserver implements LibraryObserver{
    private static final LibraryLogger logger = LibraryLogger.getInstance();
    private final List<String> notificationLog = new ArrayList<>();

    @Override
    public void onEvent(LibraryEvent event) {
        switch (event.getType()) {
            case RESERVATION_AVAILABLE:
                sendNotification(event.getPatronId(),
                        "📚 Great news! The book you reserved (ISBN: " + event.getIsbn() + ") is now available. "
                                + "Please pick it up within 3 days.");
                break;
            case BOOK_OVERDUE:
                sendNotification(event.getPatronId(),
                        "⚠️ Reminder: The book (ISBN: " + event.getIsbn() + ") is overdue. "
                                + "Please return it as soon as possible.");
                break;
            case BOOK_TRANSFERRED:
                sendNotification(event.getPatronId(),
                        "Your reserved book (ISBN: " + event.getIsbn() + ") has been transferred. "
                                + "Please check with your branch.");
                break;
            default:
                // Not all events require patron notification
                break;
        }
    }

    private void sendNotification(String patronId, String message) {
        String logEntry = String.format("[NOTIFICATION] Patron '%s': %s", patronId, message);
        notificationLog.add(logEntry);
        logger.info(logEntry);
        System.out.println(logEntry);
    }

    public List<String> getNotificationLog() {
        return new ArrayList<>(notificationLog);
    }
}
