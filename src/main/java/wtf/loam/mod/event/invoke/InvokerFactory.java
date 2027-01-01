package wtf.loam.mod.event.invoke;

import java.lang.reflect.Method;

/** Creates the {@link Invoker} of an annotated method. */
public interface InvokerFactory {
    Invoker create(Object listener, Method method, Class<?> eventType);
}
