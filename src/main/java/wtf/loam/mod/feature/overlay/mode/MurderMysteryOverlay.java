package wtf.loam.mod.feature.overlay.mode;

import java.util.List;
import java.util.Map;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonObject;
import net.hypixel.data.type.GameType;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.config.ColorConfig;
import wtf.loam.mod.feature.overlay.CommonColumns;
import wtf.loam.mod.feature.overlay.GameStats;
import wtf.loam.mod.feature.overlay.OverlayColumn;
import wtf.loam.mod.feature.overlay.StatColors;
import wtf.loam.mod.feature.overlay.StatColumn;
import wtf.loam.mod.util.NumberUtil;

/** Overlay for Murder Mystery. */
public final class MurderMysteryOverlay extends OverlayMode {
    public static final MurderMysteryOverlay INSTANCE = new MurderMysteryOverlay();
    private static final Map<String, OverlayColumn> columns = MapsKt.plus(
        CommonColumns.INSTANCE.getColumns(),
        MapsKt.mapOf(
            TuplesKt.to("wins", INSTANCE.createColumn("Wins", StatColors.INSTANCE.getWinsColors(), it -> it.getOrZero("wins"))),
            TuplesKt.to(
                "wlr",
                INSTANCE.createColumn(
                    "W/L", StatColors.INSTANCE.getWinLossRatioColors(), it -> NumberUtil.ratio(it.getOrZero("wins"), it.getOrZero("games") - it.getOrZero("wins"))
                )
            ),
            TuplesKt.to("kills", INSTANCE.createColumn("Kills", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("kills"))),
            TuplesKt.to(
                "kdr",
                INSTANCE.createColumn("K/D", StatColors.INSTANCE.getKillDeathRatioColors(), it -> NumberUtil.ratio(it.getOrZero("kills"), it.getOrZero("deaths")))
            ),
            TuplesKt.to("murderer_wins", INSTANCE.createColumn("Murderer", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("murderer_wins"))),
            TuplesKt.to("detective_wins", INSTANCE.createColumn("Detective", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("detective_wins"))),
            TuplesKt.to("hero", INSTANCE.createColumn("Hero", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("was_hero"))),
            TuplesKt.to("knife_kills", INSTANCE.createColumn("Knife", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("knife_kills"))),
            TuplesKt.to("thrown_knife_kills", INSTANCE.createColumn("Thrown", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("thrown_knife_kills"))),
            TuplesKt.to("bow_kills", INSTANCE.createColumn("Bow", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("bow_kills"))),
            TuplesKt.to("trap_kills", INSTANCE.createColumn("Traps", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("trap_kills"))),
            TuplesKt.to("suicides", INSTANCE.createColumn("Suicides", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("suicides"))),
            TuplesKt.to("gold", INSTANCE.createColumn("Gold", StatColors.INSTANCE.getPlainColors(), it -> it.getOrZero("coins_pickedup"))),
            TuplesKt.to(
                "gold_per_game",
                INSTANCE.createColumn(
                    "Gold/G", StatColors.INSTANCE.getPlainColors(), it -> NumberUtil.ratio(it.getOrZero("coins_pickedup"), it.getOrZero("games"))
                )
            )
        )
    );
    private static final List<String> defaultColumns = CollectionsKt.listOf("name", "wins", "wlr", "kills", "kdr", "murderer_wins", "detective_wins", "tags");
    private static final List<String> compactStats = CollectionsKt.listOf(
        "wins",
        "wlr",
        "kills",
        "kdr",
        "murderer_wins",
        "detective_wins",
        "hero",
        "knife_kills",
        "thrown_knife_kills",
        "bow_kills",
        "trap_kills",
        "suicides",
        "gold",
        "gold_per_game"
    );

    private MurderMysteryOverlay() {
        super("Murder Mystery", GameType.MURDER_MYSTERY);
    }

    private final GameStats getStats(HypixelData hypixelData) {
        JsonElement element = hypixelData.getByPath("stats.MurderMystery");
        JsonObject stats = element instanceof JsonObject ? (JsonObject)element : null;
        String gameMode = LoamMod.INSTANCE.getGameDetector().getMode();
        // per-mode stats are only used when the player has some for the current mode
        String statMode = gameMode != null
                && StringsKt.startsWith(gameMode, "MURDER_", false)
                && (stats != null ? stats.get((Object)("games_" + gameMode)) : null) != null
            ? gameMode
            : null;
        String modeSuffix = statMode != null ? '_' + statMode : null;
        return new GameStats(stats, modeSuffix != null ? modeSuffix : "");
    }

    private final StatColumn createColumn(String label, ColorConfig colors, Function1<GameStats, Double> value) {
        return new StatColumn(label, colors, data -> accessGetStats(this, data), value);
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

    public MurderMysterySession createSession(String gameMode) {
        return new MurderMysterySession(gameMode);
    }

    public static final GameStats accessGetStats(MurderMysteryOverlay murderMysteryOverlay, HypixelData hypixelData) {
        return murderMysteryOverlay.getStats(hypixelData);
    }
}
