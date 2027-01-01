package wtf.loam.mod.feature;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** The cheats the anticheat can report. */
public enum CheatType {
    SCAFFOLD_A("Scaffold", "SCAFFOLD_A"),
    SCAFFOLD_B("Scaffold", "SCAFFOLD_B"),
    AUTO_BLOCK("Autoblock", "AUTOBLOCK"),
    NO_SLOW("No Slow", "NO_SLOW"),
    LEGIT_SCAFFOLD("Legit Scaffold", "LEGIT_SCAFFOLD"),
    KILLAURA_A("Killaura (A)", "KILLAURA_A"),
    KILLAURA_B("Killaura (B)", "KILLAURA_B");

    private final String displayName;
    private final String id;
    private static final CheatType[] values = createValues();
    private static final EnumEntries<CheatType> entries = EnumEntriesKt.enumEntries(values);

    CheatType(String displayName, String id) {
        this.displayName = displayName;
        this.id = id;
    }

    public final String getDisplayName() {
        return this.displayName;
    }

    public final String getId() {
        return this.id;
    }

    public static EnumEntries<CheatType> getEntries() {
        return entries;
    }

    private static final CheatType[] createValues() {
        return new CheatType[]{SCAFFOLD_A, SCAFFOLD_B, AUTO_BLOCK, NO_SLOW, LEGIT_SCAFFOLD, KILLAURA_A, KILLAURA_B};
    }
}
