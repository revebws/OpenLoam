package wtf.loam.mod.event;

import wtf.loam.mod.event.invoke.Invoker;

/** A subscriber found by scanning a listener object for {@link Subscribe} methods. */
public final class MethodSubscriber extends SubscriberBase {
    private final Object listener;

    public MethodSubscriber(Object listener, int priority, Invoker invoker) {
        super(priority, invoker);
        this.listener = listener;
    }

    public final Object getListener() {
        return this.listener;
    }
}
