package wtf.loam.mod.feature;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.potion.PotionEffect;
import wtf.loam.mod.config.ConfigExtensions;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.util.SoundPlayer;
import wtf.loam.mod.util.Utils;

/** Warns when your Jump Boost is about to expire. */
public final class JumpBoostReminder {
    @Subscribe
    public final void onTick(TickEvent e) {
        if (!ConfigExtensions.isDisabled(FeatureContext.getConfig().getJumpBoostReminderMode()) && Utils.getMinecraft().thePlayer != null) {
            for (PotionEffect potionEffect : Utils.getMinecraft().thePlayer.getActivePotionEffects()) {
                if (Intrinsics.areEqual(potionEffect.getEffectName(), "potion.jump") && potionEffect.getDuration() == 30) {
                    if (FeatureContext.getConfig().getJumpBoostReminderMode().isSound()) {
                        SoundPlayer.INSTANCE.play(FeatureContext.getConfig().getJumpBoostReminderSound(), 1.0F, 1.0F);
                    }

                    if (FeatureContext.getConfig().getJumpBoostReminderMode().isTitle()) {
                        Utils.showTitleWithDefaults("§cWarning: Jump Boost", "", 0, 0, 0, 28, null);
                    }

                    if (FeatureContext.getConfig().getJumpBoostReminderMode().isMessage()) {
                        Utils.printMessage("Warning: Your jump boost is about to expire");
                    }
                }
            }
        }
    }
}
