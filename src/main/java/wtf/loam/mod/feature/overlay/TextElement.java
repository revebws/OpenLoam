package wtf.loam.mod.feature.overlay;

import wtf.loam.mod.util.Utils;

/** A line of text. */
public final class TextElement implements OverlayElement {
    public static final NumberTextFactory numbers = new NumberTextFactory();
    private final String text;
    private final int color;
    private final int width;

    public TextElement(String text, int color) {
        this.text = text;
        this.color = color;
        this.width = Utils.getMinecraft().fontRendererObj.getStringWidth(this.text);
    }

    public final String getText() {
        return this.text;
    }

    public final int getColor() {
        return this.color;
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public void render(float x, float y, int width) {
        TextRenderState.setupTextRendering();
        Utils.getMinecraft().fontRendererObj.drawStringWithShadow(this.text, x, y, this.color);
    }
}
