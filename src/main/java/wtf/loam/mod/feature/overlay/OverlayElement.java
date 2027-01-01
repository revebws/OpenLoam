package wtf.loam.mod.feature.overlay;

/** Something that can be measured and drawn in an overlay cell. */
public interface OverlayElement {
    int getWidth();

    void render(float x, float y, int width);
}
