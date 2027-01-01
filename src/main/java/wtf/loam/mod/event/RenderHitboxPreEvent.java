package wtf.loam.mod.event;

import net.minecraft.entity.Entity;

/** Posted before the debug hitbox of an entity is drawn. */
public final class RenderHitboxPreEvent extends Event {
    private final Entity entity;

    public RenderHitboxPreEvent(Entity entity) {
        super(false);
        this.entity = entity;
    }

    public final Entity getEntity() {
        return this.entity;
    }
}
