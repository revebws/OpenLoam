package wtf.loam.mod.feature.patpat;

import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import wtf.loam.mod.event.RenderLivingPostEvent;
import wtf.loam.mod.event.RenderLivingPreEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.render.Textures;

/** Squashes the entity being patted and draws the patting hand above it. */
public final class PatPatRenderer {
    public static final PatPatRenderer INSTANCE = new PatPatRenderer();
    private static final float HAND_SCALE = 0.85F;
    private static final float SQUASH_DEPTH = 0.2F;

    private PatPatRenderer() {
    }

    public final Pair<Float, Float> getProgressAndScale(PatAnimation state, Entity entity, float partialTicks) {
        float progress = (float)(1 - Math.pow(1 - state.getProgress(partialTicks), 2.0));
        return TuplesKt.to(progress, (float)(1 - SQUASH_DEPTH / entity.height * Math.sin(progress * Math.PI)));
    }

    @Subscribe
    public final void onRenderLivingPre(RenderLivingPreEvent event) {
        PatAnimation animation = PatPatHandler.INSTANCE.getAnimation(event.getEntity());
        if (animation != null) {
            GlStateManager.pushMatrix();
            GlStateManager.scale(1.0F, this.getProgressAndScale(animation, event.getEntity(), event.getPartialTicks()).getSecond(), 1.0F);
        }
    }

    @Subscribe
    public final void onRenderLivingPost(RenderLivingPostEvent event) {
        PatAnimation animation = PatPatHandler.INSTANCE.getAnimation(event.getEntity());
        if (animation != null) {
            GlStateManager.popMatrix();
            Pair<? extends Number, ? extends Number> progressAndScale = this.getProgressAndScale(animation, event.getEntity(), event.getPartialTicks());
            float progress = progressAndScale.component1().floatValue();
            float scaleY = progressAndScale.component2().floatValue();
            int frame = RangesKt.coerceAtMost((int)Math.floor(5 * progress), 4);
            this.drawHand(event.getX(), event.getY(), event.getZ(), event.getEntity().height, scaleY, frame);
        }
    }

    private final void drawHand(double x, double y, double z, float height, float scaleY, int frame) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.translate(0.0F, height * scaleY + 0.11F, 0.0F);
        float playerViewY = Minecraft.getMinecraft().getRenderManager().playerViewY;
        float playerViewX = Minecraft.getMinecraft().getRenderManager().playerViewX;
        GlStateManager.rotate(-playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(playerViewX, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(HAND_SCALE, HAND_SCALE, HAND_SCALE);
        // the texture holds the 5 frames of the hand side by side
        Textures.patpat.bind();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GlStateManager.disableLighting();
        float minU = frame * 0.2F;
        float maxU = minU + 0.2F;
        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldRenderer = tessellator.getWorldRenderer();
        worldRenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
        worldRenderer.pos(-0.5, 0.5, 0.0).tex(minU, 0.0).color(255, 255, 255, 255).endVertex();
        worldRenderer.pos(0.5, 0.5, 0.0).tex(maxU, 0.0).color(255, 255, 255, 255).endVertex();
        worldRenderer.pos(0.5, -0.5, 0.0).tex(maxU, 1.0).color(255, 255, 255, 255).endVertex();
        worldRenderer.pos(-0.5, -0.5, 0.0).tex(minU, 1.0).color(255, 255, 255, 255).endVertex();
        tessellator.draw();
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
