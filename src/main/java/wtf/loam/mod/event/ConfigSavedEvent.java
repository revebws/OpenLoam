package wtf.loam.mod.event;

/** Posted after the configuration has been written to disk. */
public final class ConfigSavedEvent extends Event {
    public ConfigSavedEvent() {
        super(false);
    }
}
