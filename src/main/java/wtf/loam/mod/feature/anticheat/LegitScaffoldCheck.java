package wtf.loam.mod.feature.anticheat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;

/** Detects "legit" scaffold: repeated sneaks of one or two ticks, each followed by a block placement. */
public class LegitScaffoldCheck {
    private final Map<UUID, Long> sneakStartTicks = new HashMap<>();
    private final Map<UUID, Long> sneakEndTicks = new HashMap<>();
    private final Map<UUID, Boolean> sneakingLastTick = new HashMap<>();
    private final Map<UUID, Long> swingTicks = new HashMap<>();
    private final Map<UUID, List<Integer>> recentSneakDurations = new HashMap<>();
    private final Map<UUID, Long> lastFlagTicks = new HashMap<>();
    private final long flagCooldownTicks = 60L;
    private boolean flagged = false;

    public void update(EntityPlayer entityPlayer) {
        if (entityPlayer != null && entityPlayer != Minecraft.getMinecraft().thePlayer) {
            UUID uuid = entityPlayer.getUniqueID();
            long ticksExisted = entityPlayer.ticksExisted;
            boolean sneaking = entityPlayer.isSneaking();
            boolean wasSneaking = this.sneakingLastTick.getOrDefault(uuid, false);
            if (sneaking && !wasSneaking) {
                this.sneakStartTicks.put(uuid, ticksExisted);
            } else if (!sneaking && wasSneaking) {
                this.sneakEndTicks.put(uuid, ticksExisted);
                int sneakDuration = (int)(ticksExisted - this.sneakStartTicks.getOrDefault(uuid, ticksExisted - 1L));
                this.recentSneakDurations.computeIfAbsent(uuid, key -> new ArrayList<>()).add(0, sneakDuration);
                if (this.recentSneakDurations.get(uuid).size() > 5) {
                    this.recentSneakDurations.get(uuid).remove(5);
                }
            }

            this.sneakingLastTick.put(uuid, sneaking);
            if (entityPlayer.isSwingInProgress && entityPlayer.prevSwingProgress != entityPlayer.swingProgress) {
                this.swingTicks.put(uuid, ticksExisted);
            }

            if (entityPlayer.rotationPitch >= 60.0F
                && entityPlayer.getHeldItem() != null
                && entityPlayer.getHeldItem().getItem() instanceof ItemBlock
                && entityPlayer.onGround) {
                long lastSneakEnd = this.sneakEndTicks.getOrDefault(uuid, 0L);
                long lastSwing = this.swingTicks.getOrDefault(uuid, Long.MIN_VALUE);
                int lastSneakDuration = (int)(lastSneakEnd - this.sneakStartTicks.getOrDefault(uuid, lastSneakEnd - 1L));
                boolean shortSneak = lastSneakDuration >= 1 && lastSneakDuration <= 2;
                boolean swungAfterSneak = lastSwing >= lastSneakEnd && lastSwing <= lastSneakEnd + 1L;
                List<Integer> sneakDurations = this.recentSneakDurations.getOrDefault(uuid, Collections.emptyList());
                boolean repeatedShortSneaks = sneakDurations.size() >= 3 && sneakDurations.get(0) <= 2 && sneakDurations.get(1) <= 2 && sneakDurations.get(2) <= 2;
                if (shortSneak && swungAfterSneak && repeatedShortSneaks) {
                    if (ticksExisted - this.lastFlagTicks.getOrDefault(uuid, 0L) >= flagCooldownTicks) {
                        this.flagged = true;
                        this.lastFlagTicks.put(uuid, ticksExisted);
                    } else {
                        this.flagged = false;
                    }
                } else {
                    this.flagged = false;
                }
            } else {
                this.flagged = false;
            }
        }
    }

    public boolean isFlagged() {
        return this.flagged;
    }

    public void reset() {
        this.flagged = false;
    }
}
