package wtf.loam.mod.feature.overlay.mode;

import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.loam.mod.feature.overlay.ModePlayerData;

/** Static forwarder to the default-argument helper of the player collector. */
public final class PlayerCollectorDefaults {
    public static void collectWithDefaults(PlayerCollector collector, NetworkPlayerInfo networkPlayerInfo, ModePlayerData mode, int mask, Object superMarker) {
        PlayerCollector.collectWithDefaults(collector, networkPlayerInfo, mode, mask, superMarker);
    }
}
