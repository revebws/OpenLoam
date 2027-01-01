package wtf.loam.mod.platform;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** Clients the mod can run on. */
public enum PlatformType {
    Lunar,
    Badlion,
    Forge;

    private static final PlatformType[] VALUES = createValues();
    private static final EnumEntries<PlatformType> ENTRIES = EnumEntriesKt.enumEntries(VALUES);

    public static EnumEntries<PlatformType> getEntries() {
        return ENTRIES;
    }

    private static final PlatformType[] createValues() {
        return new PlatformType[]{Lunar, Badlion, Forge};
    }
}
