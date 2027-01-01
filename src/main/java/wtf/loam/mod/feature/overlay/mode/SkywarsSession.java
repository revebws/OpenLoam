package wtf.loam.mod.feature.overlay.mode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.Scoreboard;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.PlayerDataExtensions;
import wtf.loam.mod.util.Utils;

/** Session of a SkyWars game. */
public final class SkywarsSession implements GameSession {
    private final SkywarsOverlay overlayMode = SkywarsOverlay.INSTANCE;
    private final boolean showsHealth = true;

    public SkywarsOverlay getOverlayMode() {
        return this.overlayMode;
    }

    @Override
    public boolean showsHealth() {
        return this.showsHealth;
    }

    @Override
    public void collectPlayers(PlayerCollector cb) {
        WorldClient world = Utils.getMinecraft().theWorld;
        Scoreboard scoreboard = world != null ? world.getScoreboard() : null;
        Collection<NetworkPlayerInfo> tabPlayers = Utils.getTabPlayers(Utils.getMinecraft());
        List<NetworkPlayerInfo> players = new ArrayList<>();

        for (NetworkPlayerInfo playerInfo : tabPlayers) {
            if (!Utils.isNpc(playerInfo)
                || (scoreboard != null ? scoreboard.getPlayersTeam(playerInfo.getGameProfile().getName()) : null) != null) {
                players.add(playerInfo);
            }
        }

        for (NetworkPlayerInfo playerInfo : players) {
            PlayerCollector.collectWithDefaults(cb, playerInfo, null, 2, null);
        }
    }

    @Override
    public boolean shouldShow(PlayerData p) {
        return PlayerDataExtensions.isInTabList(p);
    }
}
