package wtf.loam.mod.config;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** Comparison operator of a color rule. */
public enum RuleOp {
    LTE,
    GTE;

    private static final RuleOp[] VALUES = createValues();
    private static final EnumEntries<RuleOp> enumEntries = EnumEntriesKt.enumEntries(VALUES);

    public static EnumEntries<RuleOp> getEnumEntries() {
        return enumEntries;
    }

    private static final RuleOp[] createValues() {
        return new RuleOp[]{LTE, GTE};
    }
}
