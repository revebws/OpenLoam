package wtf.loam.mod.feature.overlay.mode;

import kotlin.jvm.internal.Intrinsics;
import kotlin.text.MatchGroup;
import kotlin.text.MatchGroupCollection;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.feature.BedwarsTracker;
import wtf.loam.mod.feature.overlay.BedwarsPlayerData;
import wtf.loam.mod.feature.overlay.OverlayConfig;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.PlayerDataExtensions;
import wtf.loam.mod.util.GeneratorTimers;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.TeamColor;
import wtf.loam.mod.util.Utils;

/** Session of a Bed Wars game; before the start, players are found from their chat messages. */
public final class BedwarsSession implements GameSession {
    public static final BedwarsSession.Companion companion = new BedwarsSession.Companion();
    private final String gameMode;
    public BedwarsGameData game;
    private final BedwarsOverlay overlayMode;
    private final boolean showsHealth;
    private static final Regex chatMessagePattern = new Regex("^(?:(?:§\\w)*\\[[^\\s\\]]+](?:§\\w)* )?(?:§\\w)*(\\w+)(?:§\\w)*: [^§]*(?:§r)?$");

    public BedwarsSession(String gameMode) {
        this.gameMode = gameMode;
        this.overlayMode = BedwarsOverlay.INSTANCE;
        this.showsHealth = true;
    }

    public final String getGameMode() {
        return this.gameMode;
    }

    public final BedwarsGameData getGame() {
        if (this.game != null) {
            return this.game;
        }

        Intrinsics.throwUninitializedPropertyAccessException("game");
        return null;
    }

    public final void setGame(BedwarsGameData value) {
        this.game = value;
    }

    public BedwarsOverlay getOverlayMode() {
        return this.overlayMode;
    }

    @Override
    public boolean showsHealth() {
        return this.showsHealth;
    }

    @Override
    public void collectPlayers(PlayerCollector cb) {
        if (this.game == null) {
            return;
        }

        WorldClient world = Utils.getMinecraft().theWorld;
        Scoreboard scoreboard = world != null ? world.getScoreboard() : null;
        if (scoreboard == null) {
            return;
        }

        for (NetworkPlayerInfo networkPlayerInfo : Utils.getTabPlayers(Utils.getMinecraft())) {
            ScorePlayerTeam playersTeam = scoreboard.getPlayersTeam(networkPlayerInfo.getGameProfile().getName());
            TeamColor teamColor = playersTeam != null ? TeamColor.Companion.fromGamePrefix(playersTeam) : null;
            if (teamColor != null) {
                cb.collect(networkPlayerInfo, new BedwarsPlayerData(teamColor));
            }
        }
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (this.game == null && Intrinsics.areEqual(Utils.getSidebarObjectiveName(), "BForeboard")) {
            GeneratorTimers generatorTimers = this.gameMode != null ? GeneratorTimers.companion.forMode(this.gameMode) : null;

            this.setGame(new BedwarsGameData(generatorTimers));
        }
    }

    private final boolean isBoldAt(String formattedText, int index) {
        CharSequence charSequence = formattedText.subSequence(0, index);
        return KotlinCompat.lastIndexOf(charSequence, "§l") > KotlinCompat.lastIndexOf(charSequence, "§r");
    }

    @Subscribe
    public final void onPreReceivePacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S02PacketChat && this.game == null && BedwarsOverlay.INSTANCE.getSettings().isEnabled()) {
            String formattedText = ((S02PacketChat)e.getPacket()).getChatComponent().getFormattedText();
            MatchResult matchResult = chatMessagePattern.matchEntire(formattedText);
            MatchGroupCollection groups = matchResult != null ? matchResult.getGroups() : null;
            MatchGroup sender = groups != null ? groups.get(1) : null;
            if (sender != null
                && !this.isBoldAt(formattedText, sender.getRange().getFirst())
                && !LoamMod.INSTANCE.getPlayerRegistry().hasPlayer(sender.getValue())) {
                LoamMod.INSTANCE.getPlayerRegistry().updatePlayer(sender.getValue(), null);
            }
        }
    }

    @Override
    public boolean isInGame() {
        return this.game != null;
    }

    @Override
    public OverlayConfig configureOverlay(OverlayConfig c) {
        return new BedwarsOverlayConfig(c, this);
    }

    @Override
    public boolean shouldShow(PlayerData p) {
        return this.game == null || PlayerDataExtensions.isInTabList(p) || BedwarsTracker.INSTANCE.isDisconnected(p.getName());
    }

    public static final Regex getChatMessagePattern() {
        return chatMessagePattern;
    }

    public static final class Companion {
        Companion() {
        }

        public final Regex getChatMessagePattern() {
            return BedwarsSession.getChatMessagePattern();
        }
    }
}
