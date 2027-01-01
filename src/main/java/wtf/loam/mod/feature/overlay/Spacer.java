package wtf.loam.mod.feature.overlay;

/** Empty element of a fixed width. */
public final class Spacer implements OverlayElement {
    private final int width;

    public Spacer(int width) {
        this.width = width;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public void render(float x, float y, int width) {
    }

    public Spacer() {
        this(0);
    }
}
