package wtf.loam.mod.config.ui;

import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;
import wtf.loam.mod.util.Utils;

/** Draws the config screen: scales UI units to pixels, applies opacity and clipping, restores the GL state. */
public final class UiRenderer {
    private static final UiRenderer.Companion companion = new UiRenderer.Companion();
    private float scale = 1.0F;
    private float alpha = 1.0F;
    private final ArrayDeque<Rect> clipStack = new ArrayDeque<>();
    private boolean[] savedCapabilities = new boolean[0];
    private static final int[] CAPABILITIES = new int[]{GL11.GL_DEPTH_TEST, GL11.GL_CULL_FACE, GL11.GL_ALPHA_TEST, GL11.GL_LIGHTING, GL11.GL_BLEND};

    public final float getScale() {
        return this.scale;
    }

    public final float getAlpha() {
        return this.alpha;
    }

    public final void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public final void begin(float scale) {
        this.scale = scale;
        this.alpha = 1.0F;
        List<Boolean> enabled = new ArrayList<>(CAPABILITIES.length);

        for (int capability : CAPABILITIES) {
            enabled.add(GL11.glIsEnabled(capability));
        }

        this.savedCapabilities = CollectionsKt.toBooleanArray(enabled);
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, Utils.getMinecraft().displayWidth, Utils.getMinecraft().displayHeight, 0.0, -1.0, 1.0);
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.disableDepth();
        GlStateManager.disableCull();
        GlStateManager.disableAlpha();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
    }

    public final void end() {
        this.clipStack.clear();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GlStateManager.matrixMode(GL11.GL_PROJECTION);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(GL11.GL_MODELVIEW);
        GlStateManager.popMatrix();
        int index = 0;

        for (int capability : CAPABILITIES) {
            this.setCapability(capability, this.savedCapabilities[index++]);
        }

        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public final void drawRect(Rect rect, float radius, int fill, int border) {
        int fillColor = this.applyAlpha(fill);
        int borderColor = this.applyAlpha(border);
        if (fillColor >>> 24 != 0 || borderColor >>> 24 != 0) {
            ShapeShader.INSTANCE.drawShape(this.toPixels(rect), radius * this.scale, fillColor, borderColor, borderColor >>> 24 == 0 ? 0.0F : 1.0F, 0.0F);
        }
    }

    public static void drawRectWithDefaults(UiRenderer renderer, Rect rect, float radius, int fill, int border, int mask, Object marker) {
        if ((mask & 8) != 0) {
            border = 0;
        }

        renderer.drawRect(rect, radius, fill, border);
    }

    public final void drawShadow(Rect rect, float radius, int color, float blur, float offsetY) {
        float pixelBlur = blur * this.scale;
        Rect shadow = this.toPixels(new Rect(rect.getX(), rect.getY() + offsetY, rect.getWidth(), rect.getHeight()));
        ShapeShader.INSTANCE.drawShape(shadow, radius * this.scale, this.applyAlpha(color), 0, 0.0F, pixelBlur);
    }

    public final void drawText(String text, float x, float y, float size, int color, UiFont font) {
        int finalColor = this.applyAlpha(color);
        if (text.length() != 0 && finalColor >>> 24 != 0) {
            font.drawText(text, x * this.scale, y * this.scale, this.toPixelSize(size), finalColor);
        }
    }

    public static void drawTextWithDefaults(
        UiRenderer renderer,
        String text,
        float x,
        float y,
        float size,
        int color,
        UiFont font,
        int mask,
        Object marker
    ) {
        if ((mask & 32) != 0) {
            font = UiFonts.INSTANCE.getRegular();
        }

        renderer.drawText(text, x, y, size, color, font);
    }

    public final float getTextWidth(String text, float size, UiFont font) {
        return font.getTextWidth(text, this.toPixelSize(size)) / this.scale;
    }

    public static float getTextWidthWithDefaults(UiRenderer renderer, String text, float size, UiFont font, int mask, Object marker) {
        if ((mask & 4) != 0) {
            font = UiFonts.INSTANCE.getRegular();
        }

        return renderer.getTextWidth(text, size, font);
    }

    public final float getLineHeight(float size, UiFont font) {
        return font.getLineHeight(this.toPixelSize(size)) / this.scale;
    }

    public static float getLineHeightWithDefaults(UiRenderer renderer, float size, UiFont font, int mask, Object marker) {
        if ((mask & 2) != 0) {
            font = UiFonts.INSTANCE.getRegular();
        }

        return renderer.getLineHeight(size, font);
    }

    public final void drawCenteredText(String text, Rect rect, float size, int color, UiFont font) {
        this.drawText(
            text,
            rect.getX() + (rect.getWidth() - this.getTextWidth(text, size, font)) / 2.0F,
            rect.getCenterY() - this.getLineHeight(size, font) / 2.0F,
            size,
            color,
            font
        );
    }

    public static void drawCenteredTextWithDefaults(
        UiRenderer renderer, String text, Rect rect, float size, int color, UiFont font, int mask, Object marker
    ) {
        if ((mask & 16) != 0) {
            font = UiFonts.INSTANCE.getRegular();
        }

        renderer.drawCenteredText(text, rect, size, color, font);
    }

    public final void drawIcon(String name, Rect rect, int color) {
        int finalColor = this.applyAlpha(color);
        if (finalColor >>> 24 != 0) {
            int size = this.toPixelSize(Math.min(rect.getWidth(), rect.getHeight()));
            Integer texture = IconFont.INSTANCE.getTexture(name, size);
            if (texture != null) {
                double left = MathKt.roundToInt(rect.getX() * this.scale + (rect.getWidth() * this.scale - size) / 2.0F);
                double top = MathKt.roundToInt(rect.getY() * this.scale + (rect.getHeight() * this.scale - size) / 2.0F);
                GlStateManager.enableTexture2D();
                GlStateManager.bindTexture(texture);
                GlStateManager.color(
                    (finalColor >> 16 & 0xFF) / 255.0F, (finalColor >> 8 & 0xFF) / 255.0F, (finalColor & 0xFF) / 255.0F, (finalColor >>> 24) / 255.0F
                );
                companion.drawQuad(left, top, left + size, top + size, true);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    public final void drawScaled(float x, float y, float scale, Function0<Unit> block) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(MathKt.roundToInt(x * this.scale), MathKt.roundToInt(y * this.scale), 0.0F);
        GlStateManager.scale(scale, scale, 1.0F);
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

        try {
            block.invoke();
        } finally {
            GlStateManager.popMatrix();
            GlStateManager.enableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    public final void pushClip(Rect rect) {
        Rect current = this.clipStack.lastOrNull();
        Rect clip = current != null ? current.intersect(rect) : null;
        if (clip == null) {
            clip = rect;
        }

        this.clipStack.addLast(clip);
        this.applyScissor(clip);
    }

    public final void popClip() {
        this.clipStack.removeLastOrNull();
        Rect rect = this.clipStack.lastOrNull();
        if (rect == null) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
        } else {
            this.applyScissor(rect);
        }
    }

    private final void applyScissor(Rect rect) {
        Rect area = this.toPixels(rect);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor((int)area.getX(), Utils.getMinecraft().displayHeight - (int)area.getBottom(), (int)area.getWidth(), (int)area.getHeight());
    }

    private final int toPixelSize(float size) {
        return RangesKt.coerceAtLeast(MathKt.roundToInt(size * this.scale), 1);
    }

    private final int applyAlpha(int color) {
        return this.alpha >= 1.0F
            ? color
            : RangesKt.coerceIn(MathKt.roundToInt((color >>> 24) * this.alpha), 0, 255) << 24 | color & 0xFFFFFF;
    }

    private final Rect toPixels(Rect rect) {
        float left = MathKt.roundToInt(rect.getX() * this.scale);
        float top = MathKt.roundToInt(rect.getY() * this.scale);
        return new Rect(
            left,
            top,
            MathKt.roundToInt(rect.getRight() * this.scale) - left,
            MathKt.roundToInt(rect.getBottom() * this.scale) - top
        );
    }

    private final void setCapability(int capability, boolean enabled) {
        switch (capability) {
            case GL11.GL_CULL_FACE:
                if (enabled) {
                    GlStateManager.enableCull();
                } else {
                    GlStateManager.disableCull();
                }
                break;
            case GL11.GL_LIGHTING:
                if (enabled) {
                    GlStateManager.enableLighting();
                } else {
                    GlStateManager.disableLighting();
                }
                break;
            case GL11.GL_DEPTH_TEST:
                if (enabled) {
                    GlStateManager.enableDepth();
                } else {
                    GlStateManager.disableDepth();
                }
                break;
            case GL11.GL_ALPHA_TEST:
                if (enabled) {
                    GlStateManager.enableAlpha();
                } else {
                    GlStateManager.disableAlpha();
                }
                break;
            default:
                if (enabled) {
                    GlStateManager.enableBlend();
                } else {
                    GlStateManager.disableBlend();
                }
        }
    }

    public static final UiRenderer.Companion getCompanion() {
        return companion;
    }

    public static final int[] getCapabilities() {
        return CAPABILITIES;
    }

    public static final class Companion {
        Companion() {
        }

        public final int[] getCapabilities() {
            return UiRenderer.getCapabilities();
        }

        public final void drawQuad(double left, double top, double right, double bottom, boolean textured) {
            Tessellator tessellator = Tessellator.getInstance();
            WorldRenderer worldRenderer = tessellator.getWorldRenderer();
            if (textured) {
                worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
                worldRenderer.pos(left, bottom, 0.0).tex(0.0, 1.0).endVertex();
                worldRenderer.pos(right, bottom, 0.0).tex(1.0, 1.0).endVertex();
                worldRenderer.pos(right, top, 0.0).tex(1.0, 0.0).endVertex();
                worldRenderer.pos(left, top, 0.0).tex(0.0, 0.0).endVertex();
            } else {
                worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
                worldRenderer.pos(left, bottom, 0.0).endVertex();
                worldRenderer.pos(right, bottom, 0.0).endVertex();
                worldRenderer.pos(right, top, 0.0).endVertex();
                worldRenderer.pos(left, top, 0.0).endVertex();
            }

            tessellator.draw();
        }
    }
}
