package wtf.loam.mod.feature;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.Minecraft;
import net.minecraft.init.Items;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.config.LegacyConfig;
import wtf.loam.mod.event.ItemUseFinishEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.util.SoundPlayer;
import wtf.loam.mod.util.Utils;

/** Warns 3 seconds before the Magic Milk drunk in Bedwars expires. */
public final class MagicMilkTimer {
    private int ticksLeft;

    @Subscribe
    public final void onTick(TickEvent e) {
        if (this.ticksLeft > 0) {
            this.ticksLeft--;
            LegacyConfig config = LoamMod.INSTANCE.getConfig();
            if (this.ticksLeft == 60) {
                if (config.getMagicMilkTimerMode().isSound()) {
                    SoundPlayer.INSTANCE.play(config.getMagicMilkTimerSound(), 1.0F, 1.0F);
                }

                if (config.getMagicMilkTimerMode().isTitle()) {
                    Utils.showTitleWithDefaults("§cWarning: Magic Milk is about to expire", "", 0, 0, 0, 28, null);
                }

                if (config.getMagicMilkTimerMode().isMessage()) {
                    Utils.printMessage("Warning: Your Magic Milk is about to expire");
                }
            }
        }
    }

    @Subscribe
    public final void onItemUseFinish(ItemUseFinishEvent e) {
        if (Intrinsics.areEqual(e.getPlayer(), Minecraft.getMinecraft().thePlayer)
            && Intrinsics.areEqual(e.getItem().getItem(), Items.milk_bucket)
            && LoamMod.INSTANCE.getGameDetector().isGameStarted()) {
            this.ticksLeft = 600; // 30 seconds
        }
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent e) {
        this.ticksLeft = 0;
    }
}
