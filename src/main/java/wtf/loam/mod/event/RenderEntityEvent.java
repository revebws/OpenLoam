package wtf.loam.mod.event;

import net.minecraft.entity.Entity;

/** Posted before an entity is rendered, and decides whether its debug hitbox is hidden. */
public final class RenderEntityEvent extends CancellableEvent {
    private final Entity entity;
    private final float partialTicks;
    private boolean hideDebugBox;

    public RenderEntityEvent(Entity entity, float partialTicks, boolean hideDebugBox) {
        super(false);
        this.entity = entity;
        this.partialTicks = partialTicks;
        this.hideDebugBox = hideDebugBox;
    }

    public final Entity getEntity() {
        return this.entity;
    }

    public final float getPartialTicks() {
        return this.partialTicks;
    }

    public final boolean isHideDebugBox() {
        return this.hideDebugBox;
    }

    public final void setHideDebugBox(boolean hideDebugBox) {
        this.hideDebugBox = hideDebugBox;
    }
}
