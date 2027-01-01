package wtf.loam.mod.feature.overlay.mode;

import wtf.loam.mod.feature.overlay.OverlayConfig;
import wtf.loam.mod.feature.overlay.PlayerData;

/** Static forwarders to the default methods of the game session. */
public final class GameSessionDefaults {
    @Deprecated
    public static void collectPlayers(GameSession session, PlayerCollector cb) {
        GameSession.collectPlayersDefault(session, cb);
    }

    @Deprecated
    public static boolean shouldShow(GameSession session, PlayerData p) {
        return GameSession.shouldShowDefault(session, p);
    }

    @Deprecated
    public static boolean isInGame(GameSession session) {
        return GameSession.isInGameDefault(session);
    }

    @Deprecated
    public static OverlayConfig configureOverlay(GameSession session, OverlayConfig c) {
        return GameSession.configureOverlayDefault(session, c);
    }

    @Deprecated
    public static boolean isEnded(GameSession session) {
        return GameSession.isEndedDefault(session);
    }

    @Deprecated
    public static OverlayMode getOverlayMode(GameSession session) {
        return GameSession.getOverlayModeDefault(session);
    }

    @Deprecated
    public static boolean showsHealth(GameSession session) {
        return GameSession.showsHealthDefault(session);
    }
}
