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
import wtf.loam.mod.feature.overlay.CommonColumns;
import wtf.loam.mod.feature.overlay.GameStats;
import wtf.loam.mod.feature.overlay.OverlayColumn;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.PlayerDataExtensions;
import wtf.loam.mod.feature.overlay.StatColors;
import wtf.loam.mod.feature.overlay.StatColumn;
import wtf.loam.mod.util.NumberUtil;

/** Overlay for SkyWars. */
public final class SkywarsOverlay extends OverlayMode {
    public static final SkywarsOverlay INSTANCE = new SkywarsOverlay();
    private static final Map<String, OverlayColumn> columns = MapsKt.plus(
        CommonColumns.INSTANCE.getColumns(),
        MapsKt.mapOf(
            TuplesKt.to("wins", INSTANCE.createColumn("Wins", StatColors.INSTANCE.getWinsColors(), it -> it.getOrZero("wins"))),
            TuplesKt.to(
                "wlr",
                INSTANCE.createColumn("W/L", StatColors.INSTANCE.getWinLossRatioColors(), it -> NumberUtil.ratio(it.getOrZero("wins"), it.getOrZero("losses")))
            ),
            TuplesKt.to("kills", INSTANCE.createColumn("Kills", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("kills"))),
            TuplesKt.to(
                "kdr",
                INSTANCE.createColumn("K/D", StatColors.INSTANCE.getKillDeathRatioColors(), it -> NumberUtil.ratio(it.getOrZero("kills"), it.getOrZero("deaths")))
            ),
            TuplesKt.to("ws", INSTANCE.createColumn("WS", StatColors.INSTANCE.getWinsColors(), it -> it.getOrNull("winstreak"))),
            TuplesKt.to("level", new LevelColumn())
        )
    );
    private static final List<String> defaultColumns = CollectionsKt.listOf("level", "name", "hp", "kills", "kdr", "wins", "wlr", "tags");
    private static final List<String> compactStats = CollectionsKt.listOf("wins", "wlr", "kills", "kdr", "ws", "level");
    private static final boolean resolvesV2UuidsByName = true;
    private static final Comparator<PlayerData> comparator = PlayerDataExtensions.createDataComparator(new Comparator() {
        @Override
        public final int compare(Object left, Object right) {
            return ComparisonsKt.compareValues(((HypixelData)right).getSkywarsExp(), ((HypixelData)left).getSkywarsExp());
        }
    });

    private SkywarsOverlay() {
        super("Skywars", GameType.SKYWARS);
    }

    private final StatColumn createColumn(String label, ColorConfig colors, Function1<GameStats, Double> value) {
        return new StatColumn(label, colors, it -> {
            JsonElement element = it.getByPath("stats.SkyWars");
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
        return "wins";
    }

    @Override
    public String getReplayName() {
        return "SkyWars";
    }

    @Override
    public boolean resolvesV2UuidsByName() {
        return resolvesV2UuidsByName;
    }

    @Override
    public Comparator<PlayerData> getComparator() {
        return comparator;
    }

    public SkywarsSession createSession(String gameMode) {
        return new SkywarsSession();
    }
}
