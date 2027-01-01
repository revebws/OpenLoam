package wtf.loam.mod.feature.anticheat;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.BlockPos;

/** Detects fast bridging over the void (Scaffold A). The state is kept in the {@link CheatTracker}. */
public class TowerCheck {
    private static final Minecraft minecraft = Minecraft.getMinecraft();

    private static Block getBlock(BlockPos blockPos) {
        return minecraft.theWorld != null && blockPos != null && blockPos.getY() >= 0 && blockPos.getY() <= 255
            ? minecraft.theWorld.getBlockState(blockPos).getBlock()
            : Blocks.air;
    }

    public void update(EntityPlayer entityPlayer, CheatTracker tracker) {
        if (entityPlayer.isSwingInProgress
            && !(entityPlayer.rotationPitch < 70.0F)
            && entityPlayer.getHeldItem() != null
            && entityPlayer.getHeldItem().getItem() instanceof ItemBlock
            && tracker.movement.fastTicks >= 20
            && entityPlayer.ticksExisted - tracker.lastSneakTick >= 50
            && entityPlayer.ticksExisted - tracker.lastVerticalMoveTick >= 20) {
            boolean aboveVoid = true;
            BlockPos blockPos = entityPlayer.getPosition().down(2);

            for (int depth = 0; depth < 4; depth++) {
                if (!(getBlock(blockPos) instanceof BlockAir)) {
                    aboveVoid = false;
                    break;
                }

                blockPos = blockPos.down();
            }

            if (aboveVoid && entityPlayer.ticksExisted - tracker.lastTowerFlagTick >= 20L) {
                tracker.towerFlagged = true;
                tracker.lastTowerFlagTick = entityPlayer.ticksExisted;
            }
        }
    }

    public boolean isFlagged(CheatTracker tracker) {
        return tracker.towerFlagged;
    }

    public void reset(CheatTracker tracker) {
        tracker.towerFlagged = false;
    }
}
