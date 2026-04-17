package org.example.event;

import java.util.ArrayList;
import java.util.List;

public class LibraryEventPublisher {
    private final List<LibraryEventListener> listeners = new ArrayList<>();

    public void subscribe(LibraryEventListener listener) {
        listeners.add(listener);
    }

    public void publish(LibraryEvent event) {
        for (LibraryEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}

