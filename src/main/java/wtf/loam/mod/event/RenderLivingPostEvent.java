package wtf.loam.mod.event;

import net.minecraft.entity.EntityLivingBase;

/** Posted after a living entity was rendered. */
public final class RenderLivingPostEvent extends Event implements RenderLivingEvent {
    private final EntityLivingBase entity;
    private final float partialTicks;
    private final double x;
    private final double y;
    private final double z;

    public RenderLivingPostEvent(EntityLivingBase entity, float partialTicks, double x, double y, double z) {
        super(false);
        this.entity = entity;
        this.partialTicks = partialTicks;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public final EntityLivingBase getEntity() {
        return this.entity;
    }

    public final float getPartialTicks() {
        return this.partialTicks;
    }

    public final double getX() {
        return this.x;
    }

    public final double getY() {
        return this.y;
    }

    public final double getZ() {
        return this.z;
    }
}
