package main.java.com.library.exceptions;

public class LendingException extends RuntimeException {
    public LendingException(String message) {
        super(message);
    }
}