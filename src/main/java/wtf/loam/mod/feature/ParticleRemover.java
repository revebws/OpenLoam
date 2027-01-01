package wtf.loam.mod.feature;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumParticleTypes;
import wtf.loam.mod.event.SpawnParticleEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.util.Utils;

/** Removes redstone particles that no player is close to, and all cloud particles. */
public final class ParticleRemover {
    @Subscribe
    public final void onSpawnParticle(SpawnParticleEvent e) {
        if (FeatureContext.getConfig().isRemoveParticles() && FeatureContext.getGameDetector().isGameStarted()) {
            if (e.getType() == EnumParticleTypes.REDSTONE) {
                for (EntityPlayer player : Utils.getMinecraft().theWorld.playerEntities) {
                    if (player.getDistanceSqToEntity(e.getParticle()) < 9.0) {
                        return;
                    }
                }

                e.setCancelled(true);
            } else if (e.getType() == EnumParticleTypes.CLOUD) {
                e.setCancelled(true);
            }
        }
    }
}
