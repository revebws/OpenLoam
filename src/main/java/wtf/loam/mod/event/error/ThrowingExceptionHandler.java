package wtf.loam.mod.event.error;

import wtf.loam.mod.event.Event;
import wtf.loam.mod.util.KotlinCompat;

/** Rethrows the exceptions of event handlers. */
public final class ThrowingExceptionHandler implements ExceptionHandler {
    public static final ThrowingExceptionHandler INSTANCE = new ThrowingExceptionHandler();

    private ThrowingExceptionHandler() {
    }

    @Override
    public void handle(Exception exception, Event event) {
        try {
            throw exception;
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }
}
