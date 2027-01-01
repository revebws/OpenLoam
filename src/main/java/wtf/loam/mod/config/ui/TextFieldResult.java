package wtf.loam.mod.config.ui;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** What a key press did in a text field. */
public enum TextFieldResult {
    Used,
    Changed,
    Commit,
    Cancel;

    private static final TextFieldResult[] VALUES = createValues();
    private static final EnumEntries<TextFieldResult> ENTRIES = EnumEntriesKt.enumEntries(VALUES);

    public static EnumEntries<TextFieldResult> getEntries() {
        return ENTRIES;
    }

    private static final TextFieldResult[] createValues() {
        return new TextFieldResult[]{Used, Changed, Commit, Cancel};
    }
}
