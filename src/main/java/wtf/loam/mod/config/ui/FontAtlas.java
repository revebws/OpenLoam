package wtf.loam.mod.config.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Ref.FloatRef;
import kotlin.math.MathKt;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

/** Glyphs of a font at one size, rasterized on demand into shared textures. */
final class FontAtlas {
    private final Font font;
    private final List<Integer> textures;
    private final HashMap<Integer, GlyphInfo> glyphs;
    private final int ascent;
    private final int descent;
    private int nextX;
    private int nextY;

    public FontAtlas(Font font) {
        this.font = font;
        this.textures = new ArrayList<>();
        this.glyphs = new HashMap<>();
        this.nextX = 512; // no room left: the first glyph starts a new texture
        Graphics2D graphics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
        graphics.setFont(this.font);
        this.ascent = graphics.getFontMetrics().getAscent();
        this.descent = graphics.getFontMetrics().getDescent();
        graphics.dispose();
    }

    public final int getLineHeight() {
        return this.ascent + this.descent;
    }

    public final float getTextWidth(String text) {
        FloatRef width = new FloatRef();
        text.codePoints().forEach(codePoint -> width.element = width.element + this.getGlyph(codePoint).getAdvance());
        return width.element;
    }

    public final void drawText(String text, float x, float y, int color) {
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        float cursorX = x;
        int boundTexture = -1;
        GlStateManager.enableTexture2D();
        GlStateManager.color((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, (color >>> 24) / 255.0F);

        for (int codePoint : text.codePoints().toArray()) {
            GlyphInfo glyph = this.getGlyph(codePoint);
            if (glyph.getTextureIndex() != boundTexture) {
                if (boundTexture >= 0) {
                    tessellator.draw();
                }

                boundTexture = glyph.getTextureIndex();
                GlStateManager.bindTexture(this.textures.get(boundTexture));
                worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
            }

            // glyph images have a margin of one pixel
            double left = MathKt.roundToInt(cursorX) - 1;
            double top = MathKt.roundToInt(y) - 1;
            worldRenderer.pos(left, top + glyph.getHeight(), 0.0).tex(glyph.getMinU(), glyph.getMaxV()).endVertex();
            worldRenderer.pos(left + glyph.getWidth(), top + glyph.getHeight(), 0.0)
                .tex(glyph.getMaxU(), glyph.getMaxV())
                .endVertex();
            worldRenderer.pos(left + glyph.getWidth(), top, 0.0).tex(glyph.getMaxU(), glyph.getMinV()).endVertex();
            worldRenderer.pos(left, top, 0.0).tex(glyph.getMinU(), glyph.getMinV()).endVertex();
            cursorX += glyph.getAdvance();
        }

        if (boundTexture >= 0) {
            tessellator.draw();
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private final GlyphInfo getGlyph(int codePoint) {
        GlyphInfo glyph = this.glyphs.get(codePoint);
        if (glyph == null) {
            glyph = this.rasterizeGlyph(codePoint);
            this.glyphs.put(codePoint, glyph);
        }

        return glyph;
    }

    private final GlyphInfo rasterizeGlyph(int codePoint) {
        String character = new String(Character.toChars(codePoint));
        Graphics2D measureGraphics = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
        float advance = this.font.createGlyphVector(measureGraphics.getFontRenderContext(), character).getGlyphMetrics(0).getAdvance();
        measureGraphics.dispose();
        int width = (int)((float)Math.ceil(advance)) + 2;
        int height = this.getLineHeight() + 2;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setFont(this.font);
        graphics.setColor(Color.WHITE);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.drawString(character, 1.0F, 1 + this.ascent);
        graphics.dispose();
        if (this.nextX + width > 512) {
            this.nextX = 0;
            this.nextY += height;
        }

        if (this.textures.isEmpty() || this.nextY + height > 512) {
            this.textures.add(this.createTexture());
            this.nextX = 0;
            this.nextY = 0;
        }

        TextureUtil.uploadTextureImageSub(CollectionsKt.last(this.textures), image, this.nextX, this.nextY, false, true);
        GlyphInfo glyph = new GlyphInfo(
            CollectionsKt.getLastIndex(this.textures),
            this.nextX / 512.0,
            this.nextY / 512.0,
            (this.nextX + width) / 512.0,
            (this.nextY + height) / 512.0,
            width,
            height,
            advance
        );
        this.nextX += width;
        return glyph;
    }

    private final int createTexture() {
        int texture = TextureUtil.glGenTextures();
        TextureUtil.uploadTextureImageAllocate(texture, new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB), false, true);
        return texture;
    }
}
