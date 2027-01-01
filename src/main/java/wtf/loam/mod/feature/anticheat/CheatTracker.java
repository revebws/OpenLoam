package wtf.loam.mod.feature.anticheat;

import net.minecraft.entity.player.EntityPlayer;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.config.LegacyConfig;

/** Runs every cheat check for one player and holds their state. */
public class CheatTracker {
    public int lastSneakTick = 0;
    public int lastVerticalMoveTick = 0;
    public MovementTracker movement = new MovementTracker();
    public long lastTowerFlagTick = -20L;
    public boolean towerFlagged;
    public BlockHitCheck blockHitCheck = new BlockHitCheck();
    public NoSlowCheck noSlowCheck = new NoSlowCheck();
    public LegitScaffoldCheck legitScaffoldCheck = new LegitScaffoldCheck();
    public TowerCheck towerCheck = new TowerCheck();
    public ScaffoldCheck scaffoldCheck = new ScaffoldCheck();
    public ConsumeSwingCheck consumeSwingCheck = new ConsumeSwingCheck();
    public boolean autoBlockReported = false;

    public void update(EntityPlayer entityPlayer) {
        this.movement.update(entityPlayer);
        LegacyConfig legacyConfig = LoamMod.INSTANCE.getConfig();
        if (legacyConfig.isAutoBlockCheck()) {
            this.blockHitCheck.update(entityPlayer);
        } else {
            this.blockHitCheck.reset();
        }

        if (legacyConfig.isNoSlowCheck()) {
            this.noSlowCheck.update(entityPlayer);
        } else {
            this.noSlowCheck.reset();
        }

        if (legacyConfig.isLegitScaffoldCheck()) {
            this.legitScaffoldCheck.update(entityPlayer);
        } else {
            this.legitScaffoldCheck.reset();
        }

        if (legacyConfig.isScaffoldCheck()) {
            this.towerCheck.update(entityPlayer, this);
        } else {
            this.towerCheck.reset(this);
        }

        if (legacyConfig.isScaffoldCheck()) {
            this.scaffoldCheck.update(entityPlayer);
        } else {
            this.scaffoldCheck.reset();
        }
    }

    public boolean failsAutoBlock() {
        return this.blockHitCheck.isFlagged();
    }

    public boolean failsNoSlow() {
        return this.noSlowCheck.isFlagged();
    }

    public boolean failsLegitScaffold() {
        return this.legitScaffoldCheck.isFlagged();
    }

    public boolean failsScaffoldA() {
        return this.towerCheck.isFlagged(this);
    }

    public boolean failsKillauraA() {
        return false;
    }

    public boolean failsKillauraB() {
        return false;
    }

    public boolean failsScaffoldB() {
        return LoamMod.INSTANCE.getConfig().isScaffoldCheck() && this.scaffoldCheck.isBlockFlagged();
    }
}
