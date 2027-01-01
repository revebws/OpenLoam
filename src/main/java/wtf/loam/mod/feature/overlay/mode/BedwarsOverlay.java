package wtf.loam.mod.feature.overlay.mode;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonObject;
import net.hypixel.data.type.GameType;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.config.ColorConfig;
import wtf.loam.mod.feature.overlay.BedwarsPlayerData;
import wtf.loam.mod.feature.overlay.CommonColumns;
import wtf.loam.mod.feature.overlay.GameStats;
import wtf.loam.mod.feature.overlay.InGamePlayerData;
import wtf.loam.mod.feature.overlay.ModePlayerData;
import wtf.loam.mod.feature.overlay.OverlayColumn;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.PlayerDataExtensions;
import wtf.loam.mod.feature.overlay.StatColors;
import wtf.loam.mod.feature.overlay.StatColumn;
import wtf.loam.mod.util.BedwarsPrestige;
import wtf.loam.mod.util.NumberUtil;
import wtf.loam.mod.util.TeamColor;

/** Overlay for Bed Wars. */
public final class BedwarsOverlay extends OverlayMode {
    public static final BedwarsOverlay INSTANCE = new BedwarsOverlay();
    private static final Map<String, OverlayColumn> columns = MapsKt.plus(
        CommonColumns.INSTANCE.getColumns(),
        MapsKt.mapOf(
            TuplesKt.to("finals", INSTANCE.createColumn("Finals", StatColors.INSTANCE.getFinalKillsColors(), it -> it.getOrZero("final_kills_bedwars"))),
            TuplesKt.to("wins", INSTANCE.createColumn("Wins", StatColors.INSTANCE.getWinsColors(), it -> it.getOrZero("wins_bedwars"))),
            TuplesKt.to("beds", INSTANCE.createColumn("Beds", StatColors.INSTANCE.getBedsBrokenColors(), it -> it.getOrZero("beds_broken_bedwars"))),
            TuplesKt.to("ws", INSTANCE.createColumn("WS", StatColors.INSTANCE.getWinstreakColors(), it -> it.getOrNull("winstreak"))),
            TuplesKt.to(
                "fkdr",
                INSTANCE.createColumn(
                    "F/D",
                    StatColors.INSTANCE.getKillDeathRatioColors(),
                    it -> NumberUtil.ratio(it.getOrZero("final_kills_bedwars"), it.getOrZero("final_deaths_bedwars"))
                )
            ),
            TuplesKt.to(
                "kdr",
                INSTANCE.createColumn(
                    "K/D", StatColors.INSTANCE.getKillDeathRatioColors(), it -> NumberUtil.ratio(it.getOrZero("kills_bedwars"), it.getOrZero("deaths_bedwars"))
                )
            ),
            TuplesKt.to(
                "wlr",
                INSTANCE.createColumn(
                    "W/L", StatColors.INSTANCE.getWinLossRatioColors(), it -> NumberUtil.ratio(it.getOrZero("wins_bedwars"), it.getOrZero("losses_bedwars"))
                )
            ),
            TuplesKt.to(
                "bblr",
                INSTANCE.createColumn(
                    "BB/L",
                    StatColors.INSTANCE.getBedRatioColors(),
                    it -> NumberUtil.ratio(it.getOrZero("beds_broken_bedwars"), it.getOrZero("beds_lost_bedwars"))
                )
            ),
            TuplesKt.to("stars", new StarsColumn())
        )
    );
    private static final List<String> defaultColumns = CollectionsKt.listOf("stars", "name", "hp", "finals", "fkdr", "wins", "wlr", "beds", "bblr", "tags");
    private static final List<String> compactStats = CollectionsKt.listOf("finals", "wins", "beds", "ws", "fkdr", "kdr", "wlr", "bblr", "stars");
    private static final Comparator<PlayerData> comparator;

    private BedwarsOverlay() {
        super("Bedwars", GameType.BEDWARS);
    }

    private final StatColumn createColumn(String label, ColorConfig colors, Function1<GameStats, Double> value) {
        return new StatColumn(label, colors, it -> {
            JsonElement element = it.getByPath("stats.Bedwars");

            return new GameStats(element instanceof JsonObject ? (JsonObject)element : null, "");
        }, value);
    }

    @Override
    public Map<String, OverlayColumn> getColumns() {
        return columns;
    }

    @Override
    public List<String> getDefaultColumns() {
        return defaultColumns;
    }

    @Override
    public List<String> getCompactStats() {
        return compactStats;
    }

    @Override
    public String getDefaultCompactStat() {
        return "finals";
    }

    @Override
    public String getReplayName() {
        return "Bed Wars";
    }

    @Override
    public Comparator<PlayerData> getComparator() {
        return comparator;
    }

    public BedwarsSession createSession(String gameMode) {
        return new BedwarsSession(gameMode);
    }

    @Override
    public String getNamePrefix(HypixelData hypixel) {
        return BedwarsPrestige.Companion.format(hypixel);
    }

    static {
        final Comparator<Integer> teamOrder = ComparisonsKt.nullsLast(ComparisonsKt.naturalOrder());
        comparator = ComparisonsKt.then(new Comparator() {
            @Override
            public final int compare(Object left, Object right) {
                Comparator<Integer> order = teamOrder;
                InGamePlayerData leftData = ((PlayerData)left).getInGameData();
                ModePlayerData leftMode = leftData != null ? leftData.getMode() : null;
                BedwarsPlayerData leftBedwars = leftMode instanceof BedwarsPlayerData ? (BedwarsPlayerData)leftMode : null;
                TeamColor leftTeam = leftBedwars != null ? leftBedwars.getTeam() : null;
                Integer leftOrder = leftTeam != null ? leftTeam.ordinal() : null;
                InGamePlayerData rightData = ((PlayerData)right).getInGameData();
                ModePlayerData rightMode = rightData != null ? rightData.getMode() : null;
                BedwarsPlayerData rightBedwars = rightMode instanceof BedwarsPlayerData ? (BedwarsPlayerData)rightMode : null;
                TeamColor rightTeam = rightBedwars != null ? rightBedwars.getTeam() : null;
                Integer rightOrder = rightTeam != null ? rightTeam.ordinal() : null;
                return order.compare(leftOrder, rightOrder);
            }
        }, PlayerDataExtensions.createDataComparator(new Comparator() {
            @Override
            public final int compare(Object left, Object right) {
                return ComparisonsKt.compareValues(((HypixelData)right).getStars(), ((HypixelData)left).getStars());
            }
        }));
    }
}
