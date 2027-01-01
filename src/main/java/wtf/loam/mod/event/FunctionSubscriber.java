package wtf.loam.mod.event;

import wtf.loam.mod.event.invoke.Invoker;

/** A subscriber registered as a function. */
public final class FunctionSubscriber extends SubscriberBase {
    public FunctionSubscriber(int priority, Invoker invoker) {
        super(priority, invoker);
    }
}
