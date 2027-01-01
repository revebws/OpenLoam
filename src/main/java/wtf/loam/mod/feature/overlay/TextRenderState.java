package wtf.loam.mod.feature.overlay;

import net.minecraft.client.renderer.GlStateManager;

/** Prepares the OpenGL state to draw text and icons. */
public final class TextRenderState {
    private static final void applyTextState() {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableAlpha();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
    }

    public static final void setupTextRendering() {
        applyTextState();
    }
}
