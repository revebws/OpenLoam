package wtf.loam.mod.event;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** Posted when a player has finished using (eating, drinking...) an item. */
public final class ItemUseFinishEvent extends Event {
    private final EntityPlayer player;
    private final ItemStack item;
    private final ItemStack newItem;

    public ItemUseFinishEvent(EntityPlayer player, ItemStack item, ItemStack newItem) {
        super(false);
        this.player = player;
        this.item = item;
        this.newItem = newItem;
    }

    public final EntityPlayer getPlayer() {
        return this.player;
    }

    public final ItemStack getItem() {
        return this.item;
    }

    public final ItemStack getNewItem() {
        return this.newItem;
    }
}
