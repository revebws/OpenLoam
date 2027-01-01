package wtf.loam.mod.feature.overlay;

import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.rule.NumericColumn;
import wtf.loam.mod.util.FetchStates;

/** Column showing the Hypixel network level. */
public final class NetworkLevelColumn implements OverlayColumn, NumericColumn {
    @Override
    public String getLabel() {
        return "NW";
    }

    @Override
    public OverlayElement createElement(PlayerData data, OverlayMode mode) {
        Double level = this.getNumericValue(data);
        TextElement levelText = level != null
            ? NumberTextFactory.createWithDefaults(TextElement.numbers, level.doubleValue(), StatColors.INSTANCE.getNetworkLevelColors(), null, 4, null)
            : null;
        return levelText != null ? levelText : new Spacer(0);
    }

    @Override
    public Double getNumericValue(PlayerData p) {
        HypixelData hypixelData = FetchStates.valueOrNull(p.getHypixelData());
        return hypixelData != null ? (double)hypixelData.getNetworkLevel() : null;
    }
}
