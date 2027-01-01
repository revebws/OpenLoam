package wtf.loam.mod.feature.overlay.mode;

import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.loam.mod.feature.overlay.ModePlayerData;

/** Receives the players found by a game session. */
public interface PlayerCollector {
    String DEFAULT_CALL_MESSAGE = "Super calls with default arguments not supported in this target, function: invoke";

    void collect(String name, NetworkPlayerInfo networkPlayerInfo, ModePlayerData mode);

    void collect(NetworkPlayerInfo networkPlayerInfo, ModePlayerData mode);

    static void collectWithDefaults(PlayerCollector collector, NetworkPlayerInfo networkPlayerInfo, ModePlayerData mode, int mask, Object superMarker) {
        if (superMarker != null) {
            throw new UnsupportedOperationException(DEFAULT_CALL_MESSAGE);
        }

        if ((mask & 2) != 0) {
            mode = null;
        }

        collector.collect(networkPlayerInfo, mode);
    }
}
