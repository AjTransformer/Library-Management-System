package org.example.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggingEventListener implements LibraryEventListener {
    private static final Logger logger = LoggerFactory.getLogger(LoggingEventListener.class);

    @Override
    public void onEvent(LibraryEvent event) {
        logger.info("{} - {}", event.type(), event.message());
    }
}

