package wtf.loam.mod.feature;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.config.TeamStatsMode;
import wtf.loam.mod.event.GameStartEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.feature.overlay.BedwarsPlayerData;
import wtf.loam.mod.feature.overlay.InGamePlayerData;
import wtf.loam.mod.feature.overlay.ModePlayerData;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.util.BedwarsPrestige;
import wtf.loam.mod.util.FetchPending;
import wtf.loam.mod.util.FetchStates;
import wtf.loam.mod.util.NumberUtil;
import wtf.loam.mod.util.TeamColor;
import wtf.loam.mod.util.Utils;

/** Sends the stats of the enemy Bedwars teams to the party chat at the start of a game. */
public final class BedwarsTeamStats {
    public static final BedwarsTeamStats INSTANCE = new BedwarsTeamStats();
    private static int waitTicks = -1;
    private static final ArrayDeque<String> messageQueue = new ArrayDeque<>();
    private static int messageCooldown;

    private BedwarsTeamStats() {
    }

    @Subscribe
    public final void onGameStart(GameStartEvent e) {
        if (LoamMod.INSTANCE.getConfig().isBedwarsTeamStats()) {
            LoamMod.INSTANCE.getGameDetector().requestPartyInfo();
            waitTicks = 0;
            messageQueue.clear();
        }
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (waitTicks >= 0) {
            waitTicks++;
            List<Pair<PlayerData, TeamColor>> enemies = this.getEnemies();
            boolean allFetched = false;
            if (!enemies.isEmpty()) {
                allFetched = true;
                if (!(enemies instanceof Collection && enemies.isEmpty())) {
                    for (Pair<PlayerData, TeamColor> enemy : enemies) {
                        if (enemy.getFirst().getHypixelData() instanceof FetchPending) {
                            allFetched = false;
                            break;
                        }
                    }
                }
            }

            // Wait for all the stats, but not more than 5 seconds
            if (allFetched || waitTicks >= 100) {
                waitTicks = -1;
                if (!enemies.isEmpty() && LoamMod.INSTANCE.getGameDetector().isInParty()) {
                    this.queueTeamMessages(enemies);
                }
            }
        }

        if (!messageQueue.isEmpty()) {
            if (messageCooldown > 0) {
                messageCooldown--;
            } else {
                EntityPlayerSP player = Utils.getMinecraft().thePlayer;
                if (player != null) {
                    player.sendChatMessage(messageQueue.removeFirst());
                }

                messageCooldown = 10;
            }
        }
    }

    private final List<Pair<PlayerData, TeamColor>> getEnemies() {
        EntityPlayerSP player = Utils.getMinecraft().thePlayer;
        PlayerData ownData = null;

        for (PlayerData playerData : LoamMod.INSTANCE.getPlayerRegistry().getPlayers().values()) {
            if (Intrinsics.areEqual(playerData.getInGameUuid(), player != null ? player.getUniqueID() : null)
                || Intrinsics.areEqual(playerData.getName(), player != null ? player.getName() : null)) {
                ownData = playerData;
                break;
            }
        }

        InGamePlayerData ownInGameData = ownData != null ? ownData.getInGameData() : null;
        ModePlayerData ownMode = ownInGameData != null ? ownInGameData.getMode() : null;
        BedwarsPlayerData ownSession = ownMode instanceof BedwarsPlayerData ? (BedwarsPlayerData)ownMode : null;
        TeamColor ownTeam = ownSession != null ? ownSession.getTeam() : null;
        if (ownTeam == null) {
            WorldClient world = Utils.getMinecraft().theWorld;
            Scoreboard scoreboard = world != null ? world.getScoreboard() : null;
            ScorePlayerTeam scoreboardTeam = scoreboard != null ? scoreboard.getPlayersTeam(player != null ? player.getName() : null) : null;
            ownTeam = scoreboardTeam != null ? TeamColor.Companion.fromGamePrefix(scoreboardTeam) : null;
        }

        Collection<PlayerData> players = LoamMod.INSTANCE.getPlayerRegistry().getPlayers().values();
        List<Pair<PlayerData, TeamColor>> enemies = new ArrayList<>();

        for (PlayerData playerData : players) {
            InGamePlayerData inGameData = playerData.getInGameData();
            ModePlayerData mode = inGameData != null ? inGameData.getMode() : null;
            BedwarsPlayerData session = mode instanceof BedwarsPlayerData ? (BedwarsPlayerData)mode : null;
            TeamColor team = session != null ? session.getTeam() : null;
            Pair<PlayerData, TeamColor> enemy = team != null && team != ownTeam ? TuplesKt.to(playerData, team) : null;
            if (enemy != null) {
                enemies.add(enemy);
            }
        }

        return enemies;
    }

    private final void queueTeamMessages(List<Pair<PlayerData, TeamColor>> enemies) {
        boolean average = LoamMod.INSTANCE.getConfig().getBedwarsTeamStatsMode() == TeamStatsMode.AVERAGE;
        int minFkdr = LoamMod.INSTANCE.getConfig().getBedwarsTeamStatsMinFkdr();
        int minWinstreak = LoamMod.INSTANCE.getConfig().getBedwarsTeamStatsMinWs();
        Map<TeamColor, List<PlayerData>> playersByTeam = new LinkedHashMap<>();

        for (Pair<PlayerData, TeamColor> enemy : enemies) {
            TeamColor team = enemy.getSecond();
            List<PlayerData> teamPlayers = playersByTeam.get(team);
            if (teamPlayers == null) {
                teamPlayers = new ArrayList<>();
                playersByTeam.put(team, teamPlayers);
            }

            teamPlayers.add(enemy.getFirst());
        }

        List<TeamStats> allStats = new ArrayList<>(playersByTeam.size());

        for (Entry<TeamColor, List<PlayerData>> entry : playersByTeam.entrySet()) {
            TeamColor team = entry.getKey();
            List<PlayerData> teamPlayers = entry.getValue();
            List<HypixelData> knownPlayers = new ArrayList<>();

            for (PlayerData playerData : teamPlayers) {
                HypixelData hypixelData = FetchStates.valueOrNull(playerData.getHypixelData());
                if (hypixelData != null) {
                    knownPlayers.add(hypixelData);
                }
            }

            List<Double> fkdrs = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(knownPlayers, 10));

            for (HypixelData hypixelData : knownPlayers) {
                fkdrs.add(NumberUtil.ratio(hypixelData.getFinalKills(), hypixelData.getFinalDeaths()));
            }

            int stars = 0;
            if (average && !knownPlayers.isEmpty()) {
                for (HypixelData hypixelData : knownPlayers) {
                    stars += hypixelData.getStars();
                }

                stars /= knownPlayers.size();
            } else {
                for (HypixelData hypixelData : knownPlayers) {
                    stars += hypixelData.getStars();
                }
            }

            double fkdr;
            if (average) {
                Double averageFkdr = CollectionsKt.averageOfDouble(fkdrs);
                averageFkdr = !Double.isNaN(averageFkdr) ? averageFkdr : null;
                fkdr = averageFkdr != null ? averageFkdr : 0.0;
            } else {
                fkdr = CollectionsKt.sumOfDouble(fkdrs);
            }

            Iterator<HypixelData> iterator = knownPlayers.iterator();
            Comparable<Integer> bestWinstreak = null;
            if (iterator.hasNext()) {
                bestWinstreak = INSTANCE.getWinstreak(iterator.next());

                while (iterator.hasNext()) {
                    Integer winstreak = INSTANCE.getWinstreak(iterator.next());
                    if (bestWinstreak.compareTo(winstreak) < 0) {
                        bestWinstreak = winstreak;
                    }
                }
            }

            int teamWinstreak = bestWinstreak != null ? (Integer)bestWinstreak : 0;
            int knownCount = knownPlayers.size();
            int nickedCount = 0;
            if (!(teamPlayers instanceof Collection && teamPlayers.isEmpty())) {
                for (PlayerData playerData : teamPlayers) {
                    if (playerData.isNicked() && ++nickedCount < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }

            allStats.add(new TeamStats(team, stars, fkdr, teamWinstreak, knownCount, nickedCount));
        }

        // Strongest team first
        final Comparator<Object> byFkdr = new Comparator<Object>() {
            @Override
            public final int compare(Object first, Object second) {
                return ComparisonsKt.compareValues(((TeamStats)second).getFkdr(), ((TeamStats)first).getFkdr());
            }
        };
        List<TeamStats> sortedStats = CollectionsKt.sortedWith(allStats, new Comparator<Object>() {
            @Override
            public final int compare(Object first, Object second) {
                int result = byFkdr.compare(first, second);
                return result != 0 ? result : ComparisonsKt.compareValues(((TeamStats)second).getStars(), ((TeamStats)first).getStars());
            }
        });
        List<TeamStats> shownStats = new ArrayList<>();

        for (TeamStats teamStats : sortedStats) {
            if (teamStats.getKnown() == 0 || teamStats.getFkdr() >= minFkdr || minWinstreak > 0 && teamStats.getWs() >= minWinstreak) {
                shownStats.add(teamStats);
            }
        }

        int nextIndex = 0;

        for (TeamStats teamStats : shownStats) {
            int index = nextIndex++;
            if (index < 0) {
                CollectionsKt.throwIndexOverflow();
            }

            String teamName = teamStats.getTeam().name().toLowerCase(Locale.ROOT);
            if (teamName.length() > 0) {
                teamName = String.valueOf(teamName.charAt(0)).toUpperCase(Locale.ROOT) + teamName.substring(1);
            }

            String suffix = index == 0 ? " (TARGET)" : "";
            String description;
            if (teamStats.getKnown() == 0 && teamStats.getNicked() > 0) {
                description = teamStats.getNicked() == 1 ? "nicked" : "all nicked";
            } else if (teamStats.getKnown() == 0) {
                description = "unknown";
            } else {
                StringBuilder builder = new StringBuilder();
                builder.append(
                    ""
                        + BedwarsPrestige.Companion.forStars(teamStats.getStars()).getStarIcon()
                        + teamStats.getStars()
                        + ", "
                        + NumberUtil.format(teamStats.getFkdr())
                        + " FKDR"
                );
                if (minWinstreak > 0 && teamStats.getWs() >= minWinstreak) {
                    builder.append(", " + teamStats.getWs() + " WS");
                }

                if (teamStats.getNicked() > 0) {
                    builder.append(", " + teamStats.getNicked() + " nicked");
                }

                description = builder.toString();
            }

            messageQueue.add("/pc " + teamName + " team: " + description + suffix);
        }
    }

    private final int getWinstreak(HypixelData hypixelData) {
        JsonElement element = hypixelData.getByPath("stats.Bedwars.winstreak");
        JsonPrimitive primitive = element instanceof JsonPrimitive ? (JsonPrimitive)element : null;
        Integer winstreak = primitive != null ? JsonElementKt.getIntOrNull(primitive) : null;
        return winstreak != null ? winstreak : 0;
    }
}
