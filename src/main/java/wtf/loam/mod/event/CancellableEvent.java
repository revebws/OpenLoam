package wtf.loam.mod.event;

/** An event whose vanilla action can be cancelled by a subscriber. */
public abstract class CancellableEvent extends Event {
    private boolean cancelled;

    public CancellableEvent(boolean cancelled) {
        super(false);
        this.cancelled = cancelled;
    }

    public final boolean isCancelled() {
        return this.cancelled;
    }

    public final void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public CancellableEvent() {
        this(false);
    }
}
