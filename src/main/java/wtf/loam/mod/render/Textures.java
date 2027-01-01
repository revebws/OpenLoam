package wtf.loam.mod.render;

/** Images used by the mod. */
public final class Textures {
    public static ResourceTexture patpat;

    public static void load() {
        patpat = new ResourceTexture("/assets/loam/textures/patpat.png");
    }

    private Textures() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
