package wtf.loam.mod.feature.overlay.mode;

import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.feature.overlay.BedwarsPlayerData;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.PlayerDataExtensions;
import wtf.loam.mod.util.TeamColor;
import wtf.loam.mod.util.Utils;

/** Session of a Hypixel replay; the mode is read from the sidebar. */
public final class ReplaySession implements GameSession {
    private boolean modeDetected;
    private OverlayMode overlayMode;

    public final boolean isModeDetected() {
        return this.modeDetected;
    }

    public final void setModeDetected(boolean modeDetected) {
        this.modeDetected = modeDetected;
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (!this.modeDetected) {
            List<String> lines = SidebarReader.getLines();

            for (String line : lines) {
                String gameName = StringsKt.removePrefix(line, "Game: ");
                if (!Intrinsics.areEqual(gameName, line)) {
                    this.setOverlayMode(OverlayModes.INSTANCE.findByReplayName(gameName));
                    this.modeDetected = true;
                }
            }
        }
    }

    @Override
    public void collectPlayers(PlayerCollector cb) {
        OverlayMode overlayMode = this.getOverlayMode();
        if (overlayMode == null) {
            return;
        }

        WorldClient world = Utils.getMinecraft().theWorld;
        Scoreboard scoreboard = world != null ? world.getScoreboard() : null;
        if (scoreboard == null) {
            return;
        }

        for (NetworkPlayerInfo networkPlayerInfo : Utils.getTabPlayers(Utils.getMinecraft())) {
            if (!Intrinsics.areEqual(networkPlayerInfo.getGameProfile().getId(), Utils.getOwnUuid())) {
                ScorePlayerTeam scorePlayerTeam = scoreboard.getPlayersTeam(networkPlayerInfo.getGameProfile().getName());
                StringBuilder nameBuilder = new StringBuilder().append(networkPlayerInfo.getGameProfile().getName());
                String teamSuffix = scorePlayerTeam != null ? scorePlayerTeam.getColorSuffix() : null;
                String name = Utils.stripColors(nameBuilder.append(teamSuffix != null ? teamSuffix : "").toString());
                if (Intrinsics.areEqual(overlayMode, BedwarsOverlay.INSTANCE)) {
                    TeamColor teamColor = scorePlayerTeam != null ? TeamColor.Companion.fromColorPrefix(scorePlayerTeam) : null;
                    if (teamColor != null) {
                        cb.collect(name, networkPlayerInfo, new BedwarsPlayerData(teamColor));
                    }
                } else {
                    cb.collect(name, networkPlayerInfo, null);
                }
            }
        }
    }

    @Override
    public boolean shouldShow(PlayerData p) {
        return PlayerDataExtensions.isInTabList(p);
    }

    @Override
    public boolean isInGame() {
        return this.getOverlayMode() != null;
    }

    @Override
    public OverlayMode getOverlayMode() {
        return this.overlayMode;
    }

    public void setOverlayMode(OverlayMode overlayMode) {
        this.overlayMode = overlayMode;
    }
}
