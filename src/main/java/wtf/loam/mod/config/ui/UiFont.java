package wtf.loam.mod.config.ui;

import java.awt.Font;
import java.util.HashMap;
import kotlin.ranges.RangesKt;

/** A font that can be drawn at any size, with one {@link FontAtlas} per size. */
public final class UiFont {
    private static final FontLoader fontLoader = new FontLoader();
    private final Font font;
    private final HashMap<Integer, FontAtlas> atlasesBySize;
    public static final int ATLAS_SIZE = 512;
    public static final int GLYPH_PADDING = 1;

    public UiFont(String resource) {
        this.font = fontLoader.loadFont(resource);
        this.atlasesBySize = new HashMap<>();
    }

    public final float getTextWidth(String text, int size) {
        return this.getAtlas(size).getTextWidth(text);
    }

    public final int getLineHeight(int size) {
        return this.getAtlas(size).getLineHeight();
    }

    public final void drawText(String text, float x, float y, int size, int color) {
        this.getAtlas(size).drawText(text, x, y, color);
    }

    private final FontAtlas getAtlas(int requestedSize) {
        int size = RangesKt.coerceAtLeast(requestedSize, 1);
        FontAtlas atlas = this.atlasesBySize.get(size);
        if (atlas == null) {
            atlas = new FontAtlas(this.font.deriveFont((float)RangesKt.coerceAtLeast(requestedSize, 1)));
            this.atlasesBySize.put(size, atlas);
        }

        return atlas;
    }
}
