package wtf.loam.mod.event;

/** Posted when the in-game HUD has been drawn, to draw on top of it. */
public final class RenderOverlayEvent extends Event {
    public RenderOverlayEvent() {
        super(false);
    }
}
