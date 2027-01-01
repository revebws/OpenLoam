package wtf.loam.mod.event;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.util.EnumParticleTypes;

/** Posted before a particle is spawned. */
public final class SpawnParticleEvent extends CancellableEvent {
    private final EntityFX particle;
    private final EnumParticleTypes type;

    public SpawnParticleEvent(EntityFX particle, EnumParticleTypes type) {
        super(false);
        this.particle = particle;
        this.type = type;
    }

    public final EntityFX getParticle() {
        return this.particle;
    }

    public final EnumParticleTypes getType() {
        return this.type;
    }
}
