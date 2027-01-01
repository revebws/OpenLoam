package wtf.loam.mod.event;

/** Posted when Hypixel reports that the player moved to another server, lobby or game. */
public final class LocationUpdateEvent extends Event implements HypixelEvent {
    public LocationUpdateEvent() {
        super(false);
    }
}
