package wtf.loam.mod.feature.overlay;

import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.loam.mod.feature.overlay.mode.PlayerCollector;

/** Adds the players collected by the current session to the registry. */
public final class RegistryPlayerCollector implements PlayerCollector {
    final PlayerRegistry playerRegistry;

    RegistryPlayerCollector(PlayerRegistry playerRegistry) {
        this.playerRegistry = playerRegistry;
    }

    @Override
    public void collect(String name, NetworkPlayerInfo info, ModePlayerData mode) {
        this.playerRegistry.updatePlayer(name, new InGamePlayerData(info, this.playerRegistry.getSession(), mode));
    }

    @Override
    public void collect(NetworkPlayerInfo info, ModePlayerData mode) {
        this.collect(info.getGameProfile().getName(), info, mode);
    }
}
