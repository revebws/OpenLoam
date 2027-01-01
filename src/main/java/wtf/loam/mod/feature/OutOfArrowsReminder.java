package wtf.loam.mod.feature;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.util.SoundPlayer;
import wtf.loam.mod.util.Utils;

/** Warns when the last arrow leaves your inventory. */
public final class OutOfArrowsReminder {
    private boolean hadArrows;

    public final boolean getHadArrows() {
        return this.hadArrows;
    }

    public final void setHadArrows(boolean hadArrows) {
        this.hadArrows = hadArrows;
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (Utils.getMinecraft().thePlayer == null) {
            this.hadArrows = false;
        } else {
            boolean hasArrows = false;

            for (ItemStack itemStack : Utils.getMinecraft().thePlayer.inventory.mainInventory) {
                if (Intrinsics.areEqual(itemStack != null ? itemStack.getItem() : null, Items.arrow)) {
                    hasArrows = true;
                    break;
                }
            }

            if (!hasArrows && this.hadArrows) {
                if (FeatureContext.getConfig().getOutOfArrowsReminderMode().isSound()) {
                    SoundPlayer.INSTANCE.play(FeatureContext.getConfig().getOutOfArrowsReminderSound(), 1.0F, 1.0F);
                }

                if (FeatureContext.getConfig().getOutOfArrowsReminderMode().isTitle()) {
                    Utils.showTitleWithDefaults("§cWarning: Out of Arrows", "", 20, 0, 0, 24, null);
                }

                if (FeatureContext.getConfig().getOutOfArrowsReminderMode().isMessage()) {
                    Utils.printMessage("Warning: You are out of arrows");
                }
            }

            this.hadArrows = hasArrows;
        }
    }
}
