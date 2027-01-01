package wtf.loam.mod.feature.overlay;

/** The player is nicked and their real identity is unknown. */
public final class NickedIdentity implements PlayerIdentity {
    public static final NickedIdentity INSTANCE = new NickedIdentity();

    private NickedIdentity() {
    }
}
