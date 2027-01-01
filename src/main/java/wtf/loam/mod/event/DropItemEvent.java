package wtf.loam.mod.event;

import net.minecraft.client.entity.EntityPlayerSP;

/** Posted before the player drops the held item. */
public final class DropItemEvent extends CancellableEvent {
    private final EntityPlayerSP player;
    private final boolean dropAll;

    public DropItemEvent(EntityPlayerSP player, boolean dropAll) {
        super(false);
        this.player = player;
        this.dropAll = dropAll;
    }

    public final EntityPlayerSP getPlayer() {
        return this.player;
    }

    public final boolean isDropAll() {
        return this.dropAll;
    }
}
