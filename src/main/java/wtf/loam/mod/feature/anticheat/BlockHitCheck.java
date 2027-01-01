package wtf.loam.mod.feature.anticheat;

import net.minecraft.entity.player.EntityPlayer;

/** Detects auto block: swinging and blocking at the same time for more than 10 ticks. */
public class BlockHitCheck {
    private int blockHitTicks = 0;

    public void update(EntityPlayer entityPlayer) {
        if (entityPlayer.isSwingInProgress && entityPlayer.isBlocking()) {
            this.blockHitTicks++;
        } else {
            this.blockHitTicks = 0;
        }
    }

    public boolean isFlagged() {
        return this.blockHitTicks > 10;
    }

    public void reset() {
        this.blockHitTicks = 0;
    }
}
