package wtf.loam.mod.event;

import net.minecraft.client.gui.GuiPlayerTabOverlay;

/** Posted after the HUD, and therefore the tab list, has been drawn. */
public final class TabOverlayRenderedEvent extends Event {
    private final GuiPlayerTabOverlay overlay;

    public TabOverlayRenderedEvent(GuiPlayerTabOverlay overlay) {
        super(false);
        this.overlay = overlay;
    }

    public final GuiPlayerTabOverlay getOverlay() {
        return this.overlay;
    }
}
