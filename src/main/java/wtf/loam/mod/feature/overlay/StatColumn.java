package wtf.loam.mod.feature.overlay;

import kotlin.jvm.functions.Function1;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.config.ColorConfig;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.rule.NumericColumn;
import wtf.loam.mod.util.FetchDone;
import wtf.loam.mod.util.FetchState;
import wtf.loam.mod.util.FetchStates;

/** Column showing one numeric stat of a game. */
public final class StatColumn implements OverlayColumn, NumericColumn {
    private final String label;
    private final ColorConfig colors;
    private final Function1<HypixelData, GameStats> stats;
    private final Function1<GameStats, Double> value;

    public StatColumn(String label, ColorConfig colors, Function1<HypixelData, GameStats> stats, Function1<GameStats, Double> value) {
        this.label = label;
        this.colors = colors;
        this.stats = stats;
        this.value = value;
    }

    @Override
    public String getLabel() {
        return this.label;
    }

    @Override
    public OverlayElement createElement(PlayerData data, OverlayMode mode) {
        if (data.isNicked()) {
            return TextElement.numbers.create(0, this.colors, it -> "-");
        }

        FetchState<HypixelData> fetchState = data.getHypixelData();
        if (!(fetchState instanceof FetchDone)) {
            return new Spacer(0);
        }

        HypixelData hypixelData = ((FetchDone<HypixelData>)fetchState).getValue();
        Double statValue = this.value.invoke(this.stats.invoke(hypixelData));
        return statValue == null
            ? TextElement.numbers.create(Double.POSITIVE_INFINITY, this.colors, it -> "?")
            : NumberTextFactory.createWithDefaults(TextElement.numbers, statValue, this.colors, null, 4, null);
    }

    @Override
    public Double getNumericValue(PlayerData p) {
        HypixelData hypixelData = FetchStates.valueOrNull(p.getHypixelData());
        if (hypixelData == null) {
            return null;
        }

        return this.value.invoke(this.stats.invoke(hypixelData));
    }
}
