package wtf.loam.mod.event;

/** Posted when the client leaves a server. */
public final class DisconnectEvent extends Event {
    public DisconnectEvent() {
        super(false);
    }
}
