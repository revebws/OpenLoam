package wtf.loam.mod.config;

import kotlin.jvm.internal.Intrinsics;

/** A highlight rule as written by the user, before parsing. */
public final class HighlightRuleSpec {
    private final String rule;
    private final int color;
    private final boolean enabled;

    public HighlightRuleSpec(String rule, int color, boolean enabled) {
        this.rule = rule;
        this.color = color;
        this.enabled = enabled;
    }

    public final String getRule() {
        return this.rule;
    }

    public final int getColor() {
        return this.color;
    }

    public final boolean isEnabled() {
        return this.enabled;
    }

    public final String component1() {
        return this.rule;
    }

    public final int component2() {
        return this.color;
    }

    public final boolean component3() {
        return this.enabled;
    }

    public final HighlightRuleSpec copy(String rule, int color, boolean enabled) {
        return new HighlightRuleSpec(rule, color, enabled);
    }

    public static HighlightRuleSpec copyWithDefaults(HighlightRuleSpec highlightRuleSpec, String rule, int color, boolean enabled, int mask, Object marker) {
        if ((mask & 1) != 0) {
            rule = highlightRuleSpec.rule;
        }

        if ((mask & 2) != 0) {
            color = highlightRuleSpec.color;
        }

        if ((mask & 4) != 0) {
            enabled = highlightRuleSpec.enabled;
        }

        return highlightRuleSpec.copy(rule, color, enabled);
    }

    @Override
    public String toString() {
        return "HighlightRuleSpec(rule=" + this.rule + ", color=" + this.color + ", enabled=" + this.enabled + ')';
    }

    @Override
    public int hashCode() {
        return (this.rule.hashCode() * 31 + Integer.hashCode(this.color)) * 31 + Boolean.hashCode(this.enabled);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof HighlightRuleSpec)) {
            return false;
        }

        HighlightRuleSpec highlightRuleSpec = (HighlightRuleSpec)other;
        return Intrinsics.areEqual(this.rule, highlightRuleSpec.rule)
            && this.color == highlightRuleSpec.color
            && this.enabled == highlightRuleSpec.enabled;
    }
}
