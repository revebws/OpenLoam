package wtf.loam.mod.feature;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import wtf.loam.mod.event.DropItemEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.util.Utils;

/** Prevents dropping a bow by accident. */
public final class BowDropProtection {
    @Subscribe
    public final void onDropItem(DropItemEvent e) {
        if (FeatureContext.getConfig().isBlockDropProtection()) {
            ItemStack itemStack = Utils.getMinecraft().thePlayer.getHeldItem();
            if (itemStack != null && Intrinsics.areEqual(itemStack.getItem(), Items.bow)) {
                e.setCancelled(true);
            }
        }
    }
}
