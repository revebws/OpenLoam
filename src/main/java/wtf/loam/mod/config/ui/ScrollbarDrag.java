package wtf.loam.mod.config.ui;

/** The scrollbar is being dragged. */
public final class ScrollbarDrag implements DragState {
    private final float grabOffsetY;

    public ScrollbarDrag(float grabOffsetY) {
        this.grabOffsetY = grabOffsetY;
    }

    public final float getGrabOffsetY() {
        return this.grabOffsetY;
    }
}
