package wtf.loam.mod.feature;

import java.util.Collection;
import java.util.List;
import kotlin.text.StringsKt;
import net.hypixel.data.type.GameType;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemRecord;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.RenderEntityItemEvent;
import wtf.loam.mod.event.SpawnParticleEvent;
import wtf.loam.mod.event.Subscribe;

/** Hides distracting item drops and particles in Duels to gain frames. */
public final class DuelsPerformance {
    @Subscribe
    public final void onRenderEntityItem(RenderEntityItemEvent e) {
        if (LoamMod.INSTANCE.getGameDetector().isPlaying(GameType.DUELS) && LoamMod.INSTANCE.getConfig().isDuelsPerformance()) {
            Item item = e.getItem().getEntityItem().getItem();
            if (item instanceof ItemDye
                || item instanceof ItemRecord
                || DuelsHiddenEffects.getHiddenItems().contains(item.getUnlocalizedName())
                || item instanceof ItemBlock
                    && (
                        ((ItemBlock)item).getBlock() instanceof BlockPumpkin
                            || DuelsHiddenEffects.getHiddenItems().contains(((ItemBlock)item).getBlock().getUnlocalizedName())
                    )) {
                e.setCancelled(true);
            }
        }
    }

    @Subscribe
    public final void onSpawnParticle(SpawnParticleEvent e) {
        if (LoamMod.INSTANCE.getGameDetector().isPlaying(GameType.DUELS) && LoamMod.INSTANCE.getConfig().isDuelsPerformance() && e.getType() != null) {
            List<String> hiddenParticles = DuelsHiddenEffects.getHiddenParticles();
            if (!(hiddenParticles instanceof Collection) || !hiddenParticles.isEmpty()) {
                for (String particleName : hiddenParticles) {
                    if (StringsKt.equals(particleName, e.getType().getParticleName(), true)) {
                        e.setCancelled(true);
                        return;
                    }
                }
            }
        }
    }
}
