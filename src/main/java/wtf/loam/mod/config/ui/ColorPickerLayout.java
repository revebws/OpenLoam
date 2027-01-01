package wtf.loam.mod.config.ui;

/** Areas of the color picker: preset swatches and hexadecimal field. */
final class ColorPickerLayout {
    private final Rect bounds;
    private final float swatchesY;
    private final Rect hexField;
    private final Rect hexText;

    public ColorPickerLayout(Rect bounds, float swatchesY, Rect hexField, Rect hexText) {
        this.bounds = bounds;
        this.swatchesY = swatchesY;
        this.hexField = hexField;
        this.hexText = hexText;
    }

    public final Rect getBounds() {
        return this.bounds;
    }

    public final float getSwatchesY() {
        return this.swatchesY;
    }

    public final Rect getHexField() {
        return this.hexField;
    }

    public final Rect getHexText() {
        return this.hexText;
    }
}
