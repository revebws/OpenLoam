package wtf.loam.mod.rule;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** Logical operators of a colour rule. */
public enum LogicalOp {
    AND,
    OR;

    private static final LogicalOp[] constants = createConstants();
    private static final EnumEntries<LogicalOp> entries = EnumEntriesKt.enumEntries(constants);

    public static EnumEntries<LogicalOp> getEntries() {
        return entries;
    }

    private static final LogicalOp[] createConstants() {
        return new LogicalOp[]{AND, OR};
    }
}
