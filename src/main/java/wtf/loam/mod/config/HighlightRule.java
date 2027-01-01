package wtf.loam.mod.config;

import kotlin.jvm.internal.Intrinsics;
import wtf.loam.mod.rule.Condition;

/** A parsed highlight rule: players matching the condition get the color. */
public final class HighlightRule {
    private final Condition condition;
    private final int color;

    public HighlightRule(Condition condition, int color) {
        this.condition = condition;
        this.color = color;
    }

    public final Condition getCondition() {
        return this.condition;
    }

    public final int getColor() {
        return this.color;
    }

    public final Condition component1() {
        return this.condition;
    }

    public final int component2() {
        return this.color;
    }

    public final HighlightRule copy(Condition condition, int color) {
        return new HighlightRule(condition, color);
    }

    public static HighlightRule copyWithDefaults(HighlightRule highlightRule, Condition condition, int color, int mask, Object marker) {
        if ((mask & 1) != 0) {
            condition = highlightRule.condition;
        }

        if ((mask & 2) != 0) {
            color = highlightRule.color;
        }

        return highlightRule.copy(condition, color);
    }

    @Override
    public String toString() {
        return "HighlightRule(condition=" + this.condition + ", color=" + this.color + ')';
    }

    @Override
    public int hashCode() {
        return this.condition.hashCode() * 31 + Integer.hashCode(this.color);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof HighlightRule)) {
            return false;
        }

        HighlightRule highlightRule = (HighlightRule)other;
        return Intrinsics.areEqual(this.condition, highlightRule.condition)
            && this.color == highlightRule.color;
    }
}
