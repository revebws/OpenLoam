package wtf.loam.mod.rule;

import wtf.loam.mod.feature.overlay.PlayerData;

/** Overlay column whose value is a number and can be used in colour rules. */
public interface NumericColumn {
    Double getNumericValue(PlayerData playerData);
}
