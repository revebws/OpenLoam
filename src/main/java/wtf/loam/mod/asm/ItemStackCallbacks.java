package wtf.loam.mod.asm;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ItemUseFinishEvent;

/** Callbacks of {@link ItemStackHook}. */
public final class ItemStackCallbacks {
    ItemStackCallbacks() {
    }

    public final void onItemUseFinish(ItemStack newItem, ItemStack oldItem, EntityPlayer player) {
        LoamMod.INSTANCE.getEventBus().post(new ItemUseFinishEvent(player, oldItem, newItem));
    }
}
