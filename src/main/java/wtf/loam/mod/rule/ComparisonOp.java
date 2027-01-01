package wtf.loam.mod.rule;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** Comparison operators of a colour rule. */
public enum ComparisonOp {
    EQUALS,
    NOT_EQUALS,
    LESS_THAN,
    LESS_EQUALS,
    GREATER_THAN,
    GREATER_EQUALS;

    private static final ComparisonOp[] constants = createConstants();
    private static final EnumEntries<ComparisonOp> entries = EnumEntriesKt.enumEntries(constants);

    public static EnumEntries<ComparisonOp> getEntries() {
        return entries;
    }

    private static final ComparisonOp[] createConstants() {
        return new ComparisonOp[]{EQUALS, NOT_EQUALS, LESS_THAN, LESS_EQUALS, GREATER_THAN, GREATER_EQUALS};
    }
}
