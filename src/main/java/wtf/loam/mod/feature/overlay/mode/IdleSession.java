package wtf.loam.mod.feature.overlay.mode;

/** Session outside of a game, for example in a lobby. */
public final class IdleSession implements GameSession {
    private final OverlayMode overlayMode;

    public IdleSession(OverlayMode overlayMode) {
        this.overlayMode = overlayMode;
    }

    @Override
    public OverlayMode getOverlayMode() {
        return this.overlayMode;
    }

    @Override
    public boolean isInGame() {
        return false;
    }

    public IdleSession() {
        this(null);
    }
}
