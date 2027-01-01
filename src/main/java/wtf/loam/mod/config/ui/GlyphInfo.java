package wtf.loam.mod.config.ui;

/** Position of a glyph in the textures of a {@link FontAtlas}. */
final class GlyphInfo {
    private final int textureIndex;
    private final double minU;
    private final double minV;
    private final double maxU;
    private final double maxV;
    private final int width;
    private final int height;
    private final float advance;

    public GlyphInfo(
        int textureIndex, double minU, double minV, double maxU, double maxV, int width, int height, float advance
    ) {
        this.textureIndex = textureIndex;
        this.minU = minU;
        this.minV = minV;
        this.maxU = maxU;
        this.maxV = maxV;
        this.width = width;
        this.height = height;
        this.advance = advance;
    }

    public final int getTextureIndex() {
        return this.textureIndex;
    }

    public final double getMinU() {
        return this.minU;
    }

    public final double getMinV() {
        return this.minV;
    }

    public final double getMaxU() {
        return this.maxU;
    }

    public final double getMaxV() {
        return this.maxV;
    }

    public final int getWidth() {
        return this.width;
    }

    public final int getHeight() {
        return this.height;
    }

    public final float getAdvance() {
        return this.advance;
    }
}
