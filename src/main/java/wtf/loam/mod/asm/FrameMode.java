package wtf.loam.mod.asm;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** How a hook needs the stack map frames of the class it patches. */
public enum FrameMode {
    Expanded,
    Compressed,
    DontCare;

    private static final FrameMode[] values = createValues();
    private static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(values);

    public static EnumEntries<FrameMode> getEnumEntries() {
        return enumEntries;
    }

    private static final FrameMode[] createValues() {
        return new FrameMode[]{Expanded, Compressed, DontCare};
    }
}
