package wtf.loam.mod.event;

/** Base class of everything posted on the {@link EventBus}. */
public abstract class Event {
    private boolean propagationStopped;

    public Event(boolean propagationStopped) {
        this.propagationStopped = propagationStopped;
    }

    public final boolean isPropagationStopped() {
        return this.propagationStopped;
    }

    public final void setPropagationStopped(boolean propagationStopped) {
        this.propagationStopped = propagationStopped;
    }

    public Event() {
        this(false);
    }
}
