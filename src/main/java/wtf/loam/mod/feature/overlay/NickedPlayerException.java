package wtf.loam.mod.feature.overlay;

/** Thrown instead of looking up a player known to be nicked. */
public final class NickedPlayerException extends Exception {
    public NickedPlayerException() {
        super("Player is nicked");
    }
}
