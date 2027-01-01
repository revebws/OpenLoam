package wtf.loam.mod.feature.overlay;

import wtf.loam.mod.api.GuildData;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.util.FetchStates;

/** Column showing the guild tag of a player. */
public final class GuildColumn implements OverlayColumn {
    @Override
    public String getLabel() {
        return "Guild";
    }

    @Override
    public OverlayElement createElement(PlayerData data, OverlayMode mode) {
        GuildData guildData = FetchStates.valueOrNull(data.getGuildData());
        return guildData != null ? new TextElement(guildData.getTagColor() + guildData.getTag(), -1) : new Spacer(0);
    }
}
