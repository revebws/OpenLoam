package wtf.loam.mod.feature.overlay.mode;

import kotlin.NoWhenBranchMatchedException;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.overlay.OverlayColumn;
import wtf.loam.mod.feature.overlay.OverlayElement;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.Spacer;
import wtf.loam.mod.feature.overlay.TextElement;
import wtf.loam.mod.rule.NumericColumn;
import wtf.loam.mod.util.BedwarsPrestige;
import wtf.loam.mod.util.FetchDone;
import wtf.loam.mod.util.FetchError;
import wtf.loam.mod.util.FetchPending;
import wtf.loam.mod.util.FetchState;
import wtf.loam.mod.util.FetchStates;

/** Column showing the Bed Wars star level. */
final class StarsColumn implements OverlayColumn, NumericColumn {
    public StarsColumn() {
    }

    @Override
    public String getLabel() {
        return "Stars";
    }

    @Override
    public OverlayElement createElement(PlayerData data, OverlayMode mode) {
        if (data.isNicked()) {
            return new TextElement("§5[NICK]", -1);
        }

        FetchState<HypixelData> fetchState = data.getHypixelData();
        if (fetchState instanceof FetchDone) {
            HypixelData hypixelData = ((FetchDone<HypixelData>)fetchState).getValue();
            return new TextElement(BedwarsPrestige.Companion.format(hypixelData), -1);
        } else if (fetchState instanceof FetchError) {
            ((FetchError)fetchState).getError();
            return new TextElement("§c[ERR]", -1);
        } else if (fetchState instanceof FetchPending) {
            return new Spacer(0);
        } else {
            throw new NoWhenBranchMatchedException();
        }
    }

    @Override
    public Double getNumericValue(PlayerData p) {
        FetchState<HypixelData> fetchState = p.getHypixelData();
        FetchState<Double> stars;
        if (fetchState instanceof FetchDone) {
            HypixelData hypixelData = ((FetchDone<HypixelData>)fetchState).getValue();
            stars = new FetchDone<>((double)hypixelData.getStars());
        } else if (fetchState instanceof FetchPending) {
            stars = FetchPending.INSTANCE;
        } else if (fetchState instanceof FetchError) {
            stars = new FetchError(((FetchError)fetchState).getError());
        } else {
            throw new NoWhenBranchMatchedException();
        }

        return FetchStates.valueOrNull(stars);
    }
}
