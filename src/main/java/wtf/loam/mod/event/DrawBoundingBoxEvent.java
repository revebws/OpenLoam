package wtf.loam.mod.event;

import net.minecraft.util.AxisAlignedBB;

/** Posted before an entity hitbox is drawn, with its box and color components. */
public final class DrawBoundingBoxEvent extends CancellableEvent {
    private AxisAlignedBB box;
    private int red;
    private int green;
    private int blue;
    private int alpha;

    public DrawBoundingBoxEvent(AxisAlignedBB box, int red, int green, int blue, int alpha) {
        super(false);
        this.box = box;
        this.red = red;
        this.green = green;
        this.blue = blue;
        this.alpha = alpha;
    }

    public final AxisAlignedBB getBox() {
        return this.box;
    }

    public final void setBox(AxisAlignedBB value) {
        this.box = value;
    }

    public final int getRed() {
        return this.red;
    }

    public final void setRed(int red) {
        this.red = red;
    }

    public final int getGreen() {
        return this.green;
    }

    public final void setGreen(int green) {
        this.green = green;
    }

    public final int getBlue() {
        return this.blue;
    }

    public final void setBlue(int blue) {
        this.blue = blue;
    }

    public final int getAlpha() {
        return this.alpha;
    }

    public final void setAlpha(int alpha) {
        this.alpha = alpha;
    }
}
