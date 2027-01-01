package wtf.loam.mod.feature.overlay;

/** Thrown when no account exists for a player name. */
public final class UnknownUuidException extends Exception {
    public UnknownUuidException() {
        super("Unknown UUID");
    }
}
