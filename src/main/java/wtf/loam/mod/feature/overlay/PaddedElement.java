package wtf.loam.mod.feature.overlay;

/** Adds horizontal padding around an element, unless it is empty. */
public final class PaddedElement implements OverlayElement {
    private final OverlayElement child;
    private final int leftPadding;
    private final int rightPadding;

    public PaddedElement(OverlayElement child, int leftPadding, int rightPadding) {
        this.child = child;
        this.leftPadding = leftPadding;
        this.rightPadding = rightPadding;
    }

    public final OverlayElement getChild() {
        return this.child;
    }

    public final int getLeftPadding() {
        return this.leftPadding;
    }

    public final int getRightPadding() {
        return this.rightPadding;
    }

    @Override
    public int getWidth() {
        int width = this.child.getWidth();
        return width > 0 ? width + this.leftPadding + this.rightPadding : 0;
    }

    @Override
    public void render(float x, float y, int width) {
        this.child.render(x + this.leftPadding, y, width - this.leftPadding - this.rightPadding);
    }
}
