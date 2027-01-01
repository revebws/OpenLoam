package wtf.loam.mod.feature.overlay;

import java.util.ArrayList;
import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import wtf.loam.mod.config.ColorConfig;
import wtf.loam.mod.config.ColorConfigRule;
import wtf.loam.mod.config.RuleOp;

/** Default colours of the stats, by value. */
public final class StatColors {
    public static final StatColors INSTANCE = new StatColors();
    private static final ColorConfig plainColors = new ColorConfig(0xAAAAAA, CollectionsKt.emptyList());
    private static final ColorConfig networkLevelColors = new ColorConfig(0x5555FF, CollectionsKt.emptyList());
    private static final ColorConfig finalKillsColors = INSTANCE.createThresholds(
        0xAAAAAA,
        TuplesKt.to(100000.0, 0xAA00AA),
        TuplesKt.to(50000.0, 0xFF55FF),
        TuplesKt.to(25000.0, 0xAA0000),
        TuplesKt.to(15000.0, 0xFF5555),
        TuplesKt.to(7500.0, 0xFFAA00),
        TuplesKt.to(5000.0, 0xFFFF55),
        TuplesKt.to(2500.0, 0x00AA00),
        TuplesKt.to(1000.0, 0x55FF55),
        TuplesKt.to(500.0, 0xFFFFFF)
    );
    private static final ColorConfig killDeathRatioColors = INSTANCE.createThresholds(
        0xAAAAAA,
        TuplesKt.to(100.0, 0xAA00AA),
        TuplesKt.to(50.0, 0xFF55FF),
        TuplesKt.to(30.0, 0xAA0000),
        TuplesKt.to(20.0, 0xFF5555),
        TuplesKt.to(10.0, 0xFFAA00),
        TuplesKt.to(7.0, 0xFFFF55),
        TuplesKt.to(5.0, 0x00AA00),
        TuplesKt.to(3.0, 0x55FF55),
        TuplesKt.to(1.0, 0xFFFFFF)
    );
    private static final ColorConfig winsColors = INSTANCE.createThresholds(
        0xAAAAAA,
        TuplesKt.to(30000.0, 0xAA00AA),
        TuplesKt.to(15000.0, 0xFF55FF),
        TuplesKt.to(7500.0, 0xAA0000),
        TuplesKt.to(4500.0, 0xFF5555),
        TuplesKt.to(2250.0, 0xFFAA00),
        TuplesKt.to(1500.0, 0xFFFF55),
        TuplesKt.to(450.0, 0x00AA00),
        TuplesKt.to(300.0, 0x55FF55),
        TuplesKt.to(150.0, 0xFFFFFF)
    );
    private static final ColorConfig winLossRatioColors = INSTANCE.createThresholds(
        0xAAAAAA,
        TuplesKt.to(30.0, 0xAA00AA),
        TuplesKt.to(15.0, 0xFF55FF),
        TuplesKt.to(9.0, 0xAA0000),
        TuplesKt.to(6.0, 0xFF5555),
        TuplesKt.to(3.0, 0xFFAA00),
        TuplesKt.to(2.1, 0xFFFF55),
        TuplesKt.to(1.5, 0x00AA00),
        TuplesKt.to(0.9, 0x55FF55),
        TuplesKt.to(0.3, 0xFFFFFF)
    );
    private static final ColorConfig bedsBrokenColors = INSTANCE.createThresholds(
        0xAAAAAA,
        TuplesKt.to(50000.0, 0xAA00AA),
        TuplesKt.to(25000.0, 0xFF55FF),
        TuplesKt.to(12500.0, 0xAA0000),
        TuplesKt.to(7500.0, 0xFF5555),
        TuplesKt.to(3750.0, 0xFFAA00),
        TuplesKt.to(2500.0, 0xFFFF55),
        TuplesKt.to(1250.0, 0x00AA00),
        TuplesKt.to(500.0, 0x55FF55),
        TuplesKt.to(250.0, 0xFFFFFF)
    );
    private static final ColorConfig bedRatioColors = INSTANCE.createThresholds(
        0xAAAAAA,
        TuplesKt.to(20.0, 0xAA00AA),
        TuplesKt.to(10.0, 0xFF55FF),
        TuplesKt.to(6.0, 0xAA0000),
        TuplesKt.to(4.0, 0xFF5555),
        TuplesKt.to(2.0, 0xFFAA00),
        TuplesKt.to(1.4, 0xFFFF55),
        TuplesKt.to(1.0, 0x00AA00),
        TuplesKt.to(0.6, 0x55FF55),
        TuplesKt.to(0.2, 0xFFFFFF)
    );
    private static final ColorConfig winstreakColors = INSTANCE.createThresholds(
        0xAAAAAA,
        TuplesKt.to(1000.0, 0xAA00AA),
        TuplesKt.to(750.0, 0xFF55FF),
        TuplesKt.to(500.0, 0xAA0000),
        TuplesKt.to(350.0, 0xFF5555),
        TuplesKt.to(200.0, 0xFFAA00),
        TuplesKt.to(100.0, 0xFFFF55),
        TuplesKt.to(50.0, 0x00AA00),
        TuplesKt.to(25.0, 0xFFFFFF)
    );
    private static final ColorConfig healthColors = INSTANCE.createThresholds(
        0xAA0000, TuplesKt.to(20.0, 0x00AA00), TuplesKt.to(16.0, 0x55FF55), TuplesKt.to(11.0, 0xFFFF55), TuplesKt.to(6.0, 0xFF5555)
    );

    private StatColors() {
    }

    public final ColorConfig getPlainColors() {
        return plainColors;
    }

    public final ColorConfig getNetworkLevelColors() {
        return networkLevelColors;
    }

    public final ColorConfig getFinalKillsColors() {
        return finalKillsColors;
    }

    public final ColorConfig getKillDeathRatioColors() {
        return killDeathRatioColors;
    }

    public final ColorConfig getWinsColors() {
        return winsColors;
    }

    public final ColorConfig getWinLossRatioColors() {
        return winLossRatioColors;
    }

    public final ColorConfig getBedsBrokenColors() {
        return bedsBrokenColors;
    }

    public final ColorConfig getBedRatioColors() {
        return bedRatioColors;
    }

    public final ColorConfig getWinstreakColors() {
        return winstreakColors;
    }

    public final ColorConfig getHealthColors() {
        return healthColors;
    }

    private final ColorConfig createThresholds(int defaultColor, Pair<Double, Integer>... thresholds) {
        List<ColorConfigRule> rules = new ArrayList<>(thresholds.length);
        for (Pair<Double, Integer> threshold : thresholds) {
            rules.add(new ColorConfigRule(RuleOp.GTE, threshold.component1(), threshold.component2()));
        }

        return new ColorConfig(defaultColor, rules);
    }
}
