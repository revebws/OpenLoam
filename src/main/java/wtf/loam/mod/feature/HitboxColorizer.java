package wtf.loam.mod.feature;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import wtf.loam.mod.event.DrawBoundingBoxEvent;
import wtf.loam.mod.event.RenderHitboxPostEvent;
import wtf.loam.mod.event.RenderHitboxPreEvent;
import wtf.loam.mod.event.Subscribe;

/** Replaces the colour of the vanilla hitbox of players. */
public final class HitboxColorizer {
    private Entity entity;

    public final Entity getEntity() {
        return this.entity;
    }

    public final void setEntity(Entity entity) {
        this.entity = entity;
    }

    public final Integer getHitboxColor(Entity e) {
        if (!(e instanceof EntityPlayer)) {
            return null;
        }

        Integer teamColor = TeamHitboxColor.INSTANCE.getTeamColor((EntityPlayer)e);
        return teamColor != null ? teamColor : PlayerTracker.INSTANCE.getSkywarsHitboxColor((EntityPlayer)e);
    }

    @Subscribe
    public final void onDrawBoundingBox(DrawBoundingBoxEvent e) {
        if (this.entity != null) {
            Entity entity = this.entity;
            Integer color = this.getHitboxColor(entity);
            if (color == null) {
                return;
            }

            e.setRed(color >> 16 & 0xFF);
            e.setGreen(color >> 8 & 0xFF);
            e.setBlue(color & 0xFF);
            e.setAlpha(color >> 24 & 0xFF);
            double borderSize = entity.getCollisionBorderSize();
            e.setBox(e.getBox().expand(borderSize, borderSize, borderSize));
            this.entity = null;
        }
    }

    @Subscribe
    public final void onRenderHitboxPre(RenderHitboxPreEvent e) {
        this.entity = e.getEntity();
    }

    @Subscribe
    public final void onRenderHitboxPost(RenderHitboxPostEvent e) {
        this.entity = null;
    }
}
