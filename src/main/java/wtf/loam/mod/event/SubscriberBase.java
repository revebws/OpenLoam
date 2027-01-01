package wtf.loam.mod.event;

import wtf.loam.mod.event.invoke.Invoker;

/** A handler of one event type, with its priority. */
abstract class SubscriberBase {
    private final int priority;
    private final Invoker invoker;

    SubscriberBase(int priority, Invoker invoker) {
        this.priority = priority;
        this.invoker = invoker;
    }

    public final int getPriority() {
        return this.priority;
    }

    public final Invoker getInvoker() {
        return this.invoker;
    }
}
