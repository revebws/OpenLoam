package wtf.loam.mod.feature;

/** Marks that no tab header or footer is being held back; null is a legal header. */
public final class NoHeldComponent {
    public static final NoHeldComponent INSTANCE = new NoHeldComponent();

    private NoHeldComponent() {
    }
}
