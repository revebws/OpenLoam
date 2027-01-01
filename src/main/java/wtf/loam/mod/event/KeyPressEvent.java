package wtf.loam.mod.event;

/** Posted when Minecraft checks its perspective key, so that the mod can check its own keys at the same moment. */
public final class KeyPressEvent extends Event {
    public KeyPressEvent() {
        super(false);
    }
}
