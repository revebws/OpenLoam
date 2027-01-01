package wtf.loam.mod.event.invoke;

import java.lang.reflect.Method;
import wtf.loam.mod.util.KotlinCompat;

/** Creates invokers that use plain reflection. */
public final class ReflectionInvokerFactory implements InvokerFactory {
    @Override
    public Invoker create(Object listener, Method method, Class<?> eventType) {
        method.setAccessible(true);
        return event -> {
            try {
                method.invoke(listener, event);
            } catch (Exception checked) {
                throw KotlinCompat.rethrow(checked);
            }
        };
    }
}
