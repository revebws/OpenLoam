package wtf.loam.mod.feature.overlay;

import wtf.loam.mod.feature.overlay.mode.OverlayMode;

/** Column showing the head and the formatted name of a player. */
public final class NameColumn implements OverlayColumn {
    @Override
    public String getLabel() {
        return "Name";
    }

    public RowElement createElement(PlayerData data, OverlayMode mode) {
        return new RowElement(new OverlayElement[]{HeadElement.companion.create(data), new TextElement(data.getDisplayName(), -1)}, 0);
    }
}
