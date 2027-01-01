package wtf.loam.mod.feature.anticheat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/** Detects players that sprint at full speed while using an item. */
public class NoSlowCheck {
    private int violationTicks = 0;
    private double lastX;
    private double lastZ;

    public void update(EntityPlayer entityPlayer) {
        double deltaX = entityPlayer.posX - this.lastX;
        double deltaZ = entityPlayer.posZ - this.lastZ;
        double distance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        if (entityPlayer.isSprinting() && entityPlayer.isUsingItem() && !entityPlayer.isRiding()) {
            double maxDistance = 0.05;
            PotionEffect potionEffect = entityPlayer.getActivePotionEffect(Potion.moveSpeed);
            if (potionEffect != null) {
                maxDistance *= 1.0 + 0.2 * (potionEffect.getAmplifier() + 1);
            }

            if (distance > maxDistance) {
                this.violationTicks++;
            } else {
                this.violationTicks = 0;
            }
        } else {
            this.violationTicks = 0;
        }
    }

    public boolean isFlagged() {
        return this.violationTicks > 10;
    }

    public void reset() {
        this.violationTicks = 0;
    }
}
