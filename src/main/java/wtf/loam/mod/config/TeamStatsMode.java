package wtf.loam.mod.config;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** How the stats of a team are combined. */
public enum TeamStatsMode {
    TOTAL,
    AVERAGE;

    private static final TeamStatsMode[] VALUES = createValues();
    private static final EnumEntries<TeamStatsMode> enumEntries = EnumEntriesKt.enumEntries(VALUES);

    public static EnumEntries<TeamStatsMode> getEnumEntries() {
        return enumEntries;
    }

    private static final TeamStatsMode[] createValues() {
        return new TeamStatsMode[]{TOTAL, AVERAGE};
    }
}
