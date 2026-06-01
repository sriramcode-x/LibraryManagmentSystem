package main.java.com.library.logging;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LibraryLogger {
    private static LibraryLogger instance;
    private final List<String> logEntries = new ArrayList<>();
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String LOG_FILE = "library-system.log";
    private PrintWriter fileWriter;

    private LibraryLogger() {
        try {
            fileWriter = new PrintWriter(new FileWriter(LOG_FILE, true));
        } catch (IOException e) {
            System.err.println("Warning: Could not open log file. Logging to console only.");
        }
    }

    public static synchronized LibraryLogger getInstance() {
        if (instance == null) {
            instance = new LibraryLogger();
        }
        return instance;
    }

    public void info(String message) {
        log("INFO", message);
    }

    public void warn(String message) {
        log("WARN", message);
    }

    public void error(String message) {
        log("ERROR", message);
    }

    public void error(String message, Throwable t) {
        log("ERROR", message + " | Exception: " + t.getMessage());
    }

    private synchronized void log(String level, String message) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String entry = String.format("[%s] [%s] %s", timestamp, level, message);
        logEntries.add(entry);

        // Also write to file if available
        if (fileWriter != null) {
            fileWriter.println(entry);
            fileWriter.flush();
        }
    }

    public List<String> getLogEntries() {
        return Collections.unmodifiableList(logEntries);
    }

    public List<String> getEntriesByLevel(String level) {
        List<String> filtered = new ArrayList<>();
        String tag = "[" + level.toUpperCase() + "]";
        for (String entry : logEntries) {
            if (entry.contains(tag)) filtered.add(entry);
        }
        return filtered;
    }
}
