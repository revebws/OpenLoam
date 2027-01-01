package wtf.loam.mod.feature.overlay;

/** Aligns an element to the right of its cell. */
public final class RightAligned implements OverlayElement {
    private final OverlayElement child;

    public RightAligned(OverlayElement child) {
        this.child = child;
    }

    public final OverlayElement getChild() {
        return this.child;
    }

    @Override
    public int getWidth() {
        return this.child.getWidth();
    }

    @Override
    public void render(float x, float y, int width) {
        int width2 = this.getWidth();
        this.child.render(x + width - width2, y, width2);
    }
}
