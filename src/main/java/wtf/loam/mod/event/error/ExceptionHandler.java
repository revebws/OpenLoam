package wtf.loam.mod.event.error;

import wtf.loam.mod.event.Event;

/** Handles the exceptions thrown by event handlers. */
public interface ExceptionHandler {
    void handle(Exception exception, Event event);
}
