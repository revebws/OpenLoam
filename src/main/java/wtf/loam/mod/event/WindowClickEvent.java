package wtf.loam.mod.event;

import net.minecraft.entity.player.EntityPlayer;

/** Posted before a click in a container is sent; the click can be changed. */
public final class WindowClickEvent extends Event {
    private int slotId;
    private int mouseButton;
    private int clickMode;
    private final EntityPlayer player;

    public WindowClickEvent(int slotId, int mouseButton, int clickMode, EntityPlayer player) {
        super(false);
        this.slotId = slotId;
        this.mouseButton = mouseButton;
        this.clickMode = clickMode;
        this.player = player;
    }

    public final int getSlotId() {
        return this.slotId;
    }

    public final void setSlotId(int slotId) {
        this.slotId = slotId;
    }

    public final int getMouseButton() {
        return this.mouseButton;
    }

    public final void setMouseButton(int mouseButton) {
        this.mouseButton = mouseButton;
    }

    public final int getClickMode() {
        return this.clickMode;
    }

    public final void setClickMode(int clickMode) {
        this.clickMode = clickMode;
    }

    public final EntityPlayer getPlayer() {
        return this.player;
    }
}
