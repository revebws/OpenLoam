package wtf.loam.mod.config;

import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import wtf.loam.mod.feature.overlay.OverlayColumn;

/** Snapshot of the options of one overlay mode. */
public final class OverlayModeSettings {
    private final boolean enabled;
    private final boolean compactMode;
    private final OverlayColumn compactModeColumn;
    private final List<HighlightRule> highlightRules;
    private final List<OverlayColumn> columns;

    public OverlayModeSettings(boolean enabled, boolean compactMode, OverlayColumn compactModeColumn, List<HighlightRule> highlightRules, List<OverlayColumn> columns) {
        this.enabled = enabled;
        this.compactMode = compactMode;
        this.compactModeColumn = compactModeColumn;
        this.highlightRules = highlightRules;
        this.columns = columns;
    }

    public final boolean isEnabled() {
        return this.enabled;
    }

    public final boolean isCompactMode() {
        return this.compactMode;
    }

    public final OverlayColumn getCompactModeColumn() {
        return this.compactModeColumn;
    }

    public final List<HighlightRule> getHighlightRules() {
        return this.highlightRules;
    }

    public final List<OverlayColumn> getColumns() {
        return this.columns;
    }

    public final boolean component1() {
        return this.enabled;
    }

    public final boolean component2() {
        return this.compactMode;
    }

    public final OverlayColumn component3() {
        return this.compactModeColumn;
    }

    public final List<HighlightRule> component4() {
        return this.highlightRules;
    }

    public final List<OverlayColumn> component5() {
        return this.columns;
    }

    public final OverlayModeSettings copy(
        boolean enabled, boolean compactMode, OverlayColumn compactModeColumn, List<HighlightRule> highlightRules, List<OverlayColumn> columns
    ) {
        return new OverlayModeSettings(enabled, compactMode, compactModeColumn, highlightRules, columns);
    }

    public static OverlayModeSettings copyWithDefaults(
        OverlayModeSettings overlayModeSettings, boolean enabled, boolean compactMode, OverlayColumn compactModeColumn, List<HighlightRule> highlightRules, List<OverlayColumn> columns, int mask, Object marker
    ) {
        if ((mask & 1) != 0) {
            enabled = overlayModeSettings.enabled;
        }

        if ((mask & 2) != 0) {
            compactMode = overlayModeSettings.compactMode;
        }

        if ((mask & 4) != 0) {
            compactModeColumn = overlayModeSettings.compactModeColumn;
        }

        if ((mask & 8) != 0) {
            highlightRules = overlayModeSettings.highlightRules;
        }

        if ((mask & 16) != 0) {
            columns = overlayModeSettings.columns;
        }

        return overlayModeSettings.copy(enabled, compactMode, compactModeColumn, highlightRules, columns);
    }

    @Override
    public String toString() {
        return "OverlayModeSettings(enabled="
            + this.enabled
            + ", compactMode="
            + this.compactMode
            + ", compactModeColumn="
            + this.compactModeColumn
            + ", highlightRules="
            + this.highlightRules
            + ", columns="
            + this.columns
            + ')';
    }

    @Override
    public int hashCode() {
        return (((Boolean.hashCode(this.enabled) * 31 + Boolean.hashCode(this.compactMode)) * 31 + this.compactModeColumn.hashCode()) * 31 + this.highlightRules.hashCode()) * 31 + this.columns.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof OverlayModeSettings)) {
            return false;
        }

        OverlayModeSettings overlayModeSettings = (OverlayModeSettings)other;
        return this.enabled == overlayModeSettings.enabled
            && this.compactMode == overlayModeSettings.compactMode
            && Intrinsics.areEqual(this.compactModeColumn, overlayModeSettings.compactModeColumn)
            && Intrinsics.areEqual(this.highlightRules, overlayModeSettings.highlightRules)
            && Intrinsics.areEqual(this.columns, overlayModeSettings.columns);
    }
}
