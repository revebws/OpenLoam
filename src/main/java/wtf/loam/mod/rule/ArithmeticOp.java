package wtf.loam.mod.rule;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** Arithmetic operators of a colour rule. */
public enum ArithmeticOp {
    PLUS,
    MINUS,
    TIMES,
    DIVIDE;

    private static final ArithmeticOp[] constants = createConstants();
    private static final EnumEntries<ArithmeticOp> entries = EnumEntriesKt.enumEntries(constants);

    public static EnumEntries<ArithmeticOp> getEntries() {
        return entries;
    }

    private static final ArithmeticOp[] createConstants() {
        return new ArithmeticOp[]{PLUS, MINUS, TIMES, DIVIDE};
    }
}
