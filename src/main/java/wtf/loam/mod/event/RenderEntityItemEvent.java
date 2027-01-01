package wtf.loam.mod.event;

import net.minecraft.entity.item.EntityItem;

/** Posted before a dropped item is rendered. */
public final class RenderEntityItemEvent extends CancellableEvent {
    private final EntityItem item;

    public RenderEntityItemEvent(EntityItem item) {
        super(false);
        this.item = item;
    }

    public final EntityItem getItem() {
        return this.item;
    }
}
