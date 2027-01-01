package wtf.loam.mod.feature;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.hypixel.data.type.GameType;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import wtf.loam.mod.Loam;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ConfigSavedEvent;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.util.TeamColor;
import wtf.loam.mod.util.Utils;

/** Tracks the players who disconnect from a Bedwars game and shows in the sidebar how long they can still come back. */
public final class BedwarsTracker {
    public static final BedwarsTracker INSTANCE = new BedwarsTracker();
    private static final Regex DISCONNECTED = new Regex("^\\s*([A-Za-z0-9_]{2,16}) disconnected\\.\\s*$");
    private static final Regex RECONNECTED = new Regex("^\\s*([A-Za-z0-9_]{2,16}) reconnected\\.\\s*$");
    private static final Regex TIMER_SUFFIX = new Regex(" *§c\\d+:\\d{2}$");
    private static final char BED_ALIVE_MARK = '✓';
    private static final List<DisconnectedPlayer> disconnectedPlayers = new ArrayList<>();
    private static final Map<String, TeamColor> teamsByPlayer = new LinkedHashMap<>();
    private static final Set<TeamColor> teamsInTabList = new LinkedHashSet<>();

    private BedwarsTracker() {
    }

    private final boolean isActive() {
        return LoamMod.INSTANCE.getConfig().isBedDisconnectTimer() && LoamMod.INSTANCE.getGameDetector().isPlaying(GameType.BEDWARS);
    }

    private final DisconnectedPlayer findDisconnected(String name, long now) {
        for (DisconnectedPlayer player : disconnectedPlayers) {
            if (Intrinsics.areEqual(player.getName(), name.toLowerCase(Locale.ROOT)) && !player.isReconnected() && player.getExpiresAt() > now) {
                return player;
            }
        }

        return null;
    }

    public final boolean isDisconnected(String name) {
        return this.isActive() && this.findDisconnected(name, System.currentTimeMillis()) != null;
    }

    /** Returns the time left for the team of this disconnected player, or null if there is no timer. */
    public final String getPlayerTimer(String name) {
        if (!this.isActive()) {
            return null;
        }

        long now = System.currentTimeMillis();
        DisconnectedPlayer player = this.findDisconnected(name, now);
        return player != null ? this.getTeamTimer(player.getTeam(), now) : null;
    }

    private final String formatTime(long millis) {
        long seconds = (millis + 999) / 1000;
        Object[] args = new Object[]{seconds / 60, seconds % 60};
        return String.format("%d:%02d", Arrays.copyOf(args, args.length));
    }

    private final boolean removeExpired(long now) {
        return CollectionsKt.removeAll(disconnectedPlayers, player -> player.getExpiresAt() <= now);
    }

    private final void handleDisconnect(String name) {
        TeamColor team = teamsByPlayer.get(name);
        if (team == null) {
            Loam.getLogger().info("Unknown team for player " + name);
            return;
        }

        long now = System.currentTimeMillis();
        this.removeExpired(now);
        DisconnectedPlayer known = null;

        for (DisconnectedPlayer player : disconnectedPlayers) {
            if (Intrinsics.areEqual(player.getName(), name)) {
                known = player;
                break;
            }
        }

        if (known != null) {
            known.setReconnected(false);
            known.setTeam(team);
        } else {
            disconnectedPlayers.add(new DisconnectedPlayer(name, team, now + 120000L, false));
        }
    }

    private final void handleReconnect(String name) {
        long now = System.currentTimeMillis();
        DisconnectedPlayer reconnected = null;

        for (DisconnectedPlayer player : disconnectedPlayers) {
            if (Intrinsics.areEqual(player.getName(), name) && player.getExpiresAt() > now) {
                reconnected = player;
                break;
            }
        }

        if (reconnected != null) {
            reconnected.setReconnected(true);
        }
    }

    /** Returns the time left before the last missing player can no longer come back, or null if a player of the team is still there. */
    private final String getTeamTimer(TeamColor team, long now) {
        List<DisconnectedPlayer> missingPlayers = new ArrayList<>();

        for (DisconnectedPlayer player : disconnectedPlayers) {
            if (player.getTeam() == team && !player.isReconnected() && player.getExpiresAt() > now) {
                missingPlayers.add(player);
            }
        }

        List<DisconnectedPlayer> awaitedPlayers = !missingPlayers.isEmpty() && !teamsInTabList.contains(team) ? missingPlayers : null;
        if (awaitedPlayers == null) {
            return null;
        }

        Iterator<DisconnectedPlayer> iterator = awaitedPlayers.iterator();
        if (!iterator.hasNext()) {
            throw new NoSuchElementException();
        }

        long longestTime = iterator.next().getExpiresAt() - now;

        while (iterator.hasNext()) {
            long timeLeft = iterator.next().getExpiresAt() - now;
            if (longestTime < timeLeft) {
                longestTime = timeLeft;
            }
        }

        return this.formatTime(longestTime);
    }

    /** A sidebar line shows a check mark after the team name while the bed is alive. */
    private final boolean isBedDestroyed(String line) {
        return !StringsKt.contains(StringsKt.substringAfter(line, ':', ""), BED_ALIVE_MARK, false);
    }

    /** Sets the timer at the end of the line of each team in the sidebar; no timer when the function returns null. */
    private final void updateSidebar(Function1<TeamColor, String> timerOfTeam) {
        WorldClient world = Utils.getMinecraft().theWorld;
        Scoreboard scoreboard = world != null ? world.getScoreboard() : null;
        if (scoreboard == null) {
            return;
        }

        ScoreObjective sidebar = scoreboard.getObjectiveInDisplaySlot(1);
        if (sidebar == null) {
            return;
        }

        for (Score score : scoreboard.getSortedScores(sidebar)) {
            ScorePlayerTeam scoreboardTeam = scoreboard.getPlayersTeam(score.getPlayerName());
            if (scoreboardTeam != null) {
                String suffix = TIMER_SUFFIX.replace(scoreboardTeam.getColorSuffix(), "");
                String line = Utils.stripColors(scoreboardTeam.getColorPrefix() + score.getPlayerName() + suffix);
                StringBuilder visibleText = new StringBuilder();

                // Hypixel puts invisible characters in the sidebar lines
                for (int i = 0, length = line.length(); i < length; i++) {
                    char character = line.charAt(i);
                    if (Utils.getMinecraft().fontRendererObj.getCharWidth(character) != 0) {
                        visibleText.append(character);
                    }
                }

                String visibleLine = visibleText.toString().toLowerCase(Locale.ROOT);
                TeamColor team = TeamColor.Companion.findInLine(visibleLine);
                if (team != null && this.isBedDestroyed(visibleLine)) {
                    CollectionsKt.removeAll(disconnectedPlayers, player -> player.getTeam() == team);
                }

                TeamColor teamWithBed = team != null && !INSTANCE.isBedDestroyed(visibleLine) ? team : null;
                String timer = teamWithBed != null ? timerOfTeam.invoke(teamWithBed) : null;
                String newSuffix = timer != null ? suffix + " §c" + timer : suffix;
                if (!Intrinsics.areEqual(newSuffix, scoreboardTeam.getColorSuffix())) {
                    scoreboardTeam.setNameSuffix(newSuffix);
                }
            }
        }
    }

    @Subscribe
    public final void onChatPacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S02PacketChat && Utils.isChatMessage((S02PacketChat)e.getPacket()) && this.isActive()) {
            String message = Utils.getPlainText(((S02PacketChat)e.getPacket()).getChatComponent());
            MatchResult disconnectMatch = DISCONNECTED.matchEntire(message);
            if (disconnectMatch != null) {
                INSTANCE.handleDisconnect(disconnectMatch.getGroupValues().get(1).toLowerCase(Locale.ROOT));
            }

            MatchResult reconnectMatch = RECONNECTED.matchEntire(message);
            if (reconnectMatch != null) {
                INSTANCE.handleReconnect(reconnectMatch.getGroupValues().get(1).toLowerCase(Locale.ROOT));
            }
        }
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (!this.isActive()) {
            return;
        }

        WorldClient world = Utils.getMinecraft().theWorld;
        Scoreboard scoreboard = world != null ? world.getScoreboard() : null;
        if (scoreboard == null) {
            return;
        }

        teamsInTabList.clear();

        for (NetworkPlayerInfo networkPlayerInfo : Utils.getTabPlayers(Utils.getMinecraft())) {
            String name = networkPlayerInfo.getGameProfile().getName();
            ScorePlayerTeam scoreboardTeam = scoreboard.getPlayersTeam(name);
            TeamColor team = scoreboardTeam != null ? TeamColor.Companion.fromGamePrefix(scoreboardTeam) : null;
            if (team != null) {
                teamsByPlayer.put(name.toLowerCase(Locale.ROOT), team);
                teamsInTabList.add(team);
            }
        }

        long now = System.currentTimeMillis();
        this.removeExpired(now);
        this.updateSidebar(team -> INSTANCE.getTeamTimer(team, now));
    }

    @Subscribe
    public final void onConfigSaved(ConfigSavedEvent e) {
        if (!LoamMod.INSTANCE.getConfig().isBedDisconnectTimer()) {
            this.updateSidebar(team -> null);
        }
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent e) {
        disconnectedPlayers.clear();
        teamsByPlayer.clear();
        teamsInTabList.clear();
    }
}
