package wtf.loam.mod.feature.overlay.mode;

import kotlin.NoWhenBranchMatchedException;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.overlay.OverlayColumn;
import wtf.loam.mod.feature.overlay.OverlayElement;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.Spacer;
import wtf.loam.mod.feature.overlay.TextElement;
import wtf.loam.mod.util.FetchDone;
import wtf.loam.mod.util.FetchError;
import wtf.loam.mod.util.FetchPending;
import wtf.loam.mod.util.FetchState;

/** Column showing the SkyWars level. */
final class LevelColumn implements OverlayColumn {
    public LevelColumn() {
    }

    @Override
    public String getLabel() {
        return "Level";
    }

    @Override
    public OverlayElement createElement(PlayerData data, OverlayMode mode) {
        if (data.isNicked()) {
            return new TextElement("§5[NICK]", -1);
        }

        FetchState<HypixelData> fetchState = data.getHypixelData();
        if (fetchState instanceof FetchDone) {
            HypixelData hypixelData = ((FetchDone<HypixelData>)fetchState).getValue();
            return new TextElement(hypixelData.getFormattedSkywarsLevel(), -1);
        } else if (fetchState instanceof FetchError) {
            ((FetchError)fetchState).getError();
            return new TextElement("§c[ERR]", -1);
        } else if (fetchState instanceof FetchPending) {
            return new Spacer(0);
        } else {
            throw new NoWhenBranchMatchedException();
        }
    }
}
