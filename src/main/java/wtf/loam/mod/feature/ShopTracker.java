package wtf.loam.mod.feature;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.WindowClickEvent;
import wtf.loam.mod.util.Utils;

/** Turns left clicks into middle clicks in the Bedwars shops. */
public final class ShopTracker {
    public static final ShopTracker INSTANCE = new ShopTracker();

    private ShopTracker() {
    }

    public final boolean isItemShop(Container container) {
        if (!(container instanceof ContainerChest)) {
            return false;
        }

        IInventory chest = ((ContainerChest)container).getLowerChestInventory();
        if (chest.getSizeInventory() != 54) {
            return false;
        }

        String title = Utils.stripColors(chest.getDisplayName().getUnformattedText());
        return Intrinsics.areEqual(title, "Quick Buy")
            || Intrinsics.areEqual(title, "Blocks")
            || Intrinsics.areEqual(title, "Melee")
            || Intrinsics.areEqual(title, "Armor")
            || Intrinsics.areEqual(title, "Tools")
            || Intrinsics.areEqual(title, "Ranged")
            || Intrinsics.areEqual(title, "Potions")
            || Intrinsics.areEqual(title, "Utility")
            || Intrinsics.areEqual(title, "Rotating Items");
    }

    public final boolean isUpgradeShop(Container container) {
        if (!(container instanceof ContainerChest)) {
            return false;
        }

        IInventory chest = ((ContainerChest)container).getLowerChestInventory();
        return chest.getSizeInventory() == 54 && Intrinsics.areEqual(Utils.stripColors(chest.getDisplayName().getUnformattedText()), "Upgrades & Traps");
    }

    @Subscribe
    public final void onWindowClick(WindowClickEvent e) {
        if (LoamMod.INSTANCE.getGameDetector().isGameStarted()
            && LoamMod.INSTANCE.getConfig().isUseMiddleClickInBwGuis()
            && (this.isItemShop(e.getPlayer().openContainer) || this.isUpgradeShop(e.getPlayer().openContainer))
            && e.getClickMode() == 0
            && e.getMouseButton() == 0) {
            // Click mode 3 with button 2 is a middle click
            e.setClickMode(3);
            e.setMouseButton(2);
        }
    }
}
