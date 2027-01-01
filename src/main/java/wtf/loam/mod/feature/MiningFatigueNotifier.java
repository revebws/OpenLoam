package wtf.loam.mod.feature;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.util.SoundPlayer;
import wtf.loam.mod.util.Utils;

/** Warns when you get Mining Fatigue and, if enabled, when it is about to expire. */
public final class MiningFatigueNotifier {
    private boolean fatigued;

    public final boolean isFatigued() {
        return this.fatigued;
    }

    public final void setFatigued(boolean fatigued) {
        this.fatigued = fatigued;
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        EntityPlayerSP player = Utils.getMinecraft().thePlayer;
        PotionEffect potionEffect = player != null ? player.getActivePotionEffect(Potion.digSlowdown) : null;
        if (potionEffect != null) {
            if (!this.fatigued) {
                this.fatigued = true;
                if (FeatureContext.getConfig().getMiningFatigueNotifierMode().isSound()) {
                    SoundPlayer.INSTANCE.play(FeatureContext.getConfig().getMiningFatigueNotifierSound(), 1.0F, 1.0F);
                }

                if (FeatureContext.getConfig().getMiningFatigueNotifierMode().isTitle()) {
                    Utils.showTitleWithDefaults("§bMining Fatigue", "", 20, 0, 0, 24, null);
                }

                if (FeatureContext.getConfig().getMiningFatigueNotifierMode().isMessage()) {
                    Utils.printMessage("Warning: You have Mining Fatigue");
                }
            }

            if (FeatureContext.getConfig().isMiningFatigueExpiry() && potionEffect.getDuration() == 10) {
                if (FeatureContext.getConfig().getMiningFatigueNotifierMode().isSound()) {
                    SoundPlayer.INSTANCE.play(FeatureContext.getConfig().getMiningFatigueNotifierSound(), 1.0F, 1.0F);
                }

                if (FeatureContext.getConfig().getMiningFatigueNotifierMode().isTitle()) {
                    Utils.showTitleWithDefaults("§bMining Fatigue is about to run out", "", 20, 0, 0, 24, null);
                }

                if (FeatureContext.getConfig().getMiningFatigueNotifierMode().isMessage()) {
                    Utils.printMessage("Warning: Your Mining Fatigue is about to expire");
                }
            }
        } else {
            this.fatigued = false;
        }
    }
}
