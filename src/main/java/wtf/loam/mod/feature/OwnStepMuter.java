package wtf.loam.mod.feature;

import kotlin.text.StringsKt;
import net.minecraft.util.Vec3;
import wtf.loam.mod.event.PlaySoundEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.util.Utils;

/** Mutes the footsteps of the player himself. */
public final class OwnStepMuter {
    @Subscribe
    public final void onPlaySound(PlaySoundEvent e) {
        if (FeatureContext.getConfig().isMuteOwnSteps()
            && StringsKt.contains(e.getSound().getSoundLocation().getResourcePath(), "step", false)
            && Utils.getMinecraft().thePlayer != null) {
            Vec3 soundPosition = new Vec3(e.getSound().getXPosF(), e.getSound().getYPosF(), e.getSound().getZPosF());
            if (Utils.getMinecraft().thePlayer.getPositionVector().distanceTo(soundPosition) < 0.001) {
                e.setCancelled(true);
            }
        }
    }
}
