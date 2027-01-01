package wtf.loam.mod.feature.overlay;

import wtf.loam.mod.feature.overlay.mode.OverlayMode;

/** A column of the overlay: a label and one element per player. */
public interface OverlayColumn {
    String getLabel();

    OverlayElement createElement(PlayerData playerData, OverlayMode overlayMode);
}
