package wtf.loam.mod.feature.overlay;

/** Only the name is known: the UUID has to be looked up. */
public final class UnknownIdentity implements PlayerIdentity {
    public static final UnknownIdentity INSTANCE = new UnknownIdentity();

    private UnknownIdentity() {
    }
}
