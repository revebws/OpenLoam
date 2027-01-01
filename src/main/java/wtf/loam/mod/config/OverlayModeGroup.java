package wtf.loam.mod.config;

import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import wtf.loam.mod.feature.overlay.OverlayPreview;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;

/** The options of one overlay mode. */
public final class OverlayModeGroup {
    private final OptionGroup group;
    private final ToggleOption enabled;
    private final ToggleOption compactMode;
    private final Option<String> compactStat;
    private final ColumnsOption columns;
    private final HighlightRulesOption highlights;

    public OverlayModeGroup(OptionGroup group, OverlayMode mode) {
        this.group = group;
        this.enabled = OptionGroup.toggleWithDefaults(this.group, "Enabled", "Shows the " + mode.getName() + " overlay", false, 4, null);
        this.compactMode = OptionGroup.toggleWithDefaults(this.group, "Compact Mode", "Shows a single stat per player instead of columns", false, 4, null);
        this.compactStat = OptionGroup.choiceWithDefaults(
                this.group,
                "Compact Stat",
                "The stat shown next to each player in compact mode",
                mode.getDefaultCompactStat(),
                mode.getCompactStats(),
                (Function1<String, String>)it -> MapsKt.getValue(mode.getColumns(), it).getLabel(),
                (Function1<String, String>)it -> it,
                null,
                64,
                null
            )
            .enabledWhen(() -> this.compactMode.get());
        this.columns = this.group
            .columns(
                "Columns",
                "Which columns the overlay shows and in what order",
                mode.getDefaultColumns(),
                CollectionsKt.toList(mode.getColumns().keySet()),
                new OverlayPreview(mode),
                it -> MapsKt.getValue(mode.getColumns(), it).getLabel()
            );
        this.highlights = this.group.highlightRules("Highlights", "Highlights players in the overlay that match a rule", mode.getColumns());
    }

    public final OptionGroup getGroup() {
        return this.group;
    }

    public final ToggleOption getEnabled() {
        return this.enabled;
    }

    public final ToggleOption getCompactMode() {
        return this.compactMode;
    }

    public final Option<String> getCompactStat() {
        return this.compactStat;
    }

    public final ColumnsOption getColumns() {
        return this.columns;
    }

    public final HighlightRulesOption getHighlights() {
        return this.highlights;
    }
}
