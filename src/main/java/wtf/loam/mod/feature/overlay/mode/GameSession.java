package wtf.loam.mod.feature.overlay.mode;

import wtf.loam.mod.LoamMod;
import wtf.loam.mod.feature.overlay.OverlayConfig;
import wtf.loam.mod.feature.overlay.PlayerData;

/** The game being played: which players to list and how the overlay is shown. */
public interface GameSession {
    String CALLBACK_NAME = "cb";

    default void collectPlayers(PlayerCollector cb) {
    }

    default boolean shouldShow(PlayerData p) {
        return true;
    }

    default boolean isInGame() {
        return true;
    }

    default OverlayConfig configureOverlay(OverlayConfig c) {
        return c;
    }

    default boolean isEnded() {
        return LoamMod.INSTANCE.getPlayerRegistry().getSession() != this;
    }

    default OverlayMode getOverlayMode() {
        return null;
    }

    default boolean showsHealth() {
        return false;
    }

    static void collectPlayersDefault(GameSession session, PlayerCollector cb) {
        session.collectPlayers(cb);
    }

    static boolean shouldShowDefault(GameSession session, PlayerData playerData) {
        return session.shouldShow(playerData);
    }

    static boolean isInGameDefault(GameSession session) {
        return session.isInGame();
    }

    static OverlayConfig configureOverlayDefault(GameSession session, OverlayConfig config) {
        return session.configureOverlay(config);
    }

    static boolean isEndedDefault(GameSession session) {
        return session.isEnded();
    }

    static OverlayMode getOverlayModeDefault(GameSession session) {
        return session.getOverlayMode();
    }

    static boolean showsHealthDefault(GameSession session) {
        return session.showsHealth();
    }
}
