package wtf.loam.mod.asm;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ScoreNametagColorOverrideEvent;
import wtf.loam.mod.util.UsedByHook;

/** Called by the patched renderers to change the colour of the score drawn under the name of a player. */
public final class FontRendererCallbacks {
    public static final FontRendererCallbacks INSTANCE = new FontRendererCallbacks();
    private static Integer scoreColor;

    private FontRendererCallbacks() {
    }

    @UsedByHook
    public static final void onRenderScorePre(EntityLivingBase entity, int score) {
        EntityPlayer player = entity instanceof EntityPlayer ? (EntityPlayer)entity : null;
        if (player != null) {
            ScoreNametagColorOverrideEvent event = new ScoreNametagColorOverrideEvent(player, score, null);
            LoamMod.INSTANCE.getEventBus().post(event);
            scoreColor = event.getColor();
        }
    }

    @UsedByHook
    public static final void onRenderScorePost() {
        scoreColor = null;
    }

    /** Replaces the RGB part of the colour and keeps its alpha. */
    @UsedByHook
    public static final int getNewColor(int color) {
        return scoreColor != null ? color & 0xFF000000 | scoreColor & 0xFFFFFF : color;
    }
}
