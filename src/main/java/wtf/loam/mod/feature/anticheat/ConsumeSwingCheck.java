package wtf.loam.mod.feature.anticheat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBucketMilk;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;

/** Detects players that keep swinging while they eat or drink. Its result is not reported at the moment. */
public class ConsumeSwingCheck {
    private static final Minecraft minecraft = Minecraft.getMinecraft();
    private final Map<UUID, Integer> ticksUsing = new HashMap<>();
    private final Map<UUID, Integer> lastUseTick = new HashMap<>();
    private final Map<UUID, Integer> violations = new HashMap<>();
    private boolean flagged = false;

    public void update(EntityPlayer entityPlayer) {
        if (entityPlayer != minecraft.thePlayer && entityPlayer.ridingEntity == null) {
            UUID uuid = entityPlayer.getUniqueID();
            long totalWorldTime = minecraft.theWorld.getTotalWorldTime();
            ItemStack itemStack = entityPlayer.getHeldItem();
            boolean usingItem = entityPlayer.isUsingItem();
            boolean holdingConsumable = itemStack != null && this.isConsumable(itemStack.getItem());
            boolean swinging = entityPlayer.swingProgressInt > 0;
            int ticksUsing = this.ticksUsing.getOrDefault(uuid, 0);
            if (usingItem && holdingConsumable) {
                this.ticksUsing.put(uuid, ++ticksUsing);
            } else {
                if (ticksUsing > 0) {
                    this.lastUseTick.put(uuid, (int)totalWorldTime);
                }

                this.ticksUsing.put(uuid, 0);
            }

            int ticksSinceLastUse = (int)(totalWorldTime - this.lastUseTick.getOrDefault(uuid, 0));
            if (swinging && ticksUsing > 6 && ticksSinceLastUse < 33 && holdingConsumable) {
                int violations = this.violations.getOrDefault(uuid, 0) + 1;
                this.violations.put(uuid, violations);
                if (violations >= 6) {
                    this.flagged = true;
                }
            } else {
                int violations = this.violations.getOrDefault(uuid, 0);
                if (violations > 0) {
                    this.violations.put(uuid, violations - 1);
                }
            }
        }
    }

    public boolean isFlagged() {
        return this.flagged;
    }

    public void reset() {
        this.flagged = false;
        this.ticksUsing.clear();
        this.lastUseTick.clear();
        this.violations.clear();
    }

    private boolean isConsumable(Item item) {
        return item instanceof ItemFood || item instanceof ItemPotion || item instanceof ItemBucketMilk;
    }
}
