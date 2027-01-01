package wtf.loam.mod.feature.anticheat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;

/** Per-player movement and action counters, updated every tick. */
public class MovementTracker {
    public double horizontalSpeed;
    public int lastVerticalMoveTick;
    public int fastTicks;
    public int blockHitTicks;
    public int lastFastTick;
    public int lastSneakTick;
    public double deltaZ;
    public int sneakPlaceCount;
    public int sprintUseTicks;
    public double deltaY;
    public boolean wasSneaking;
    public double deltaX;
    private int fastTicksResetTick;

    public void update(EntityPlayer entityPlayer) {
        int ticksExisted = entityPlayer.ticksExisted;
        this.deltaX = entityPlayer.posX - entityPlayer.lastTickPosX;
        this.deltaY = entityPlayer.posY - entityPlayer.lastTickPosY;
        this.deltaZ = entityPlayer.posZ - entityPlayer.lastTickPosZ;
        this.horizontalSpeed = Math.max(Math.abs(this.deltaX), Math.abs(this.deltaZ));
        if (ticksExisted - this.fastTicksResetTick >= 20) {
            this.fastTicks = 0;
            this.fastTicksResetTick = ticksExisted;
        }

        if (this.horizontalSpeed >= 0.3) {
            this.fastTicks++;
            this.lastFastTick = ticksExisted;
        } else {
            this.fastTicks = 0;
        }

        if (Math.abs(this.deltaY) >= 0.1) {
            this.lastVerticalMoveTick = ticksExisted;
        }

        if (entityPlayer.isSneaking()) {
            this.lastSneakTick = ticksExisted;
        }

        if (entityPlayer.isSwingInProgress && entityPlayer.isBlocking()) {
            this.blockHitTicks++;
        } else {
            this.blockHitTicks = 0;
        }

        if (entityPlayer.isSprinting() && entityPlayer.isUsingItem()) {
            this.sprintUseTicks++;
        } else {
            this.sprintUseTicks = 0;
        }

        if (!(entityPlayer.rotationPitch >= 70.0F) || entityPlayer.getHeldItem() == null || !(entityPlayer.getHeldItem().getItem() instanceof ItemBlock)) {
            this.sneakPlaceCount = 0;
        } else if (entityPlayer.swingProgressInt == 1) {
            if (!this.wasSneaking && entityPlayer.isSneaking()) {
                this.sneakPlaceCount++;
            } else {
                this.sneakPlaceCount = 0;
            }
        }
    }
}
