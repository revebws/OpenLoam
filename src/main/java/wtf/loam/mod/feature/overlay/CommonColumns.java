package wtf.loam.mod.feature.overlay;

import java.util.Map;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;

/** Columns available in every overlay mode. */
public final class CommonColumns {
    public static final CommonColumns INSTANCE = new CommonColumns();
    private static final NameColumn nameColumn = new NameColumn();
    private static final GuildColumn guildColumn = new GuildColumn();
    private static final NetworkLevelColumn networkLevelColumn = new NetworkLevelColumn();
    private static final IconTagColumn iconTagColumn = new IconTagColumn("Tags");
    private static final HealthColumn healthColumn = new HealthColumn();
    private static final Map<String, OverlayColumn> columns = MapsKt.mapOf(
        TuplesKt.to("name", nameColumn),
        TuplesKt.to("hp", healthColumn),
        TuplesKt.to("tags", iconTagColumn),
        TuplesKt.to("guild", guildColumn),
        TuplesKt.to("nw_level", networkLevelColumn)
    );

    private CommonColumns() {
    }

    public final NameColumn getNameColumn() {
        return nameColumn;
    }

    public final GuildColumn getGuildColumn() {
        return guildColumn;
    }

    public final NetworkLevelColumn getNetworkLevelColumn() {
        return networkLevelColumn;
    }

    public final IconTagColumn getIconTagColumn() {
        return iconTagColumn;
    }

    public final HealthColumn getHealthColumn() {
        return healthColumn;
    }

    public final Map<String, OverlayColumn> getColumns() {
        return columns;
    }
}
