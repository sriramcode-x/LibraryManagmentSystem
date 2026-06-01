package main.java.com.library.Observer;

import java.util.ArrayList;
import java.util.List;

public class EventPublisher {
    private final List<LibraryObserver> observers = new ArrayList<>();

    public void subscribe(LibraryObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(LibraryObserver observer) {
        observers.remove(observer);
    }

    public void publish(LibraryEvent event) {
        for (LibraryObserver observer : observers) {
            observer.onEvent(event);
        }
    }

    public int subscriberCount() {
        return observers.size();
    }

}
