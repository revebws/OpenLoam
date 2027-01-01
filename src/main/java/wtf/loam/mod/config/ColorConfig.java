package wtf.loam.mod.config;

import java.util.List;
import kotlin.jvm.internal.Intrinsics;

/** Picks a color for a number: the first matching rule wins, otherwise the default color is used. */
public final class ColorConfig {
    private final int defaultColor;
    private final List<ColorConfigRule> rules;

    public ColorConfig(int defaultColor, List<ColorConfigRule> rules) {
        this.defaultColor = defaultColor;
        this.rules = rules;
    }

    public final int getDefaultColor() {
        return this.defaultColor;
    }

    public final List<ColorConfigRule> getRules() {
        return this.rules;
    }

    public final int component1() {
        return this.defaultColor;
    }

    public final List<ColorConfigRule> component2() {
        return this.rules;
    }

    public final ColorConfig copy(int defaultColor, List<ColorConfigRule> rules) {
        return new ColorConfig(defaultColor, rules);
    }

    public static ColorConfig copyWithDefaults(ColorConfig colorConfig, int defaultColor, List<ColorConfigRule> rules, int mask, Object marker) {
        if ((mask & 1) != 0) {
            defaultColor = colorConfig.defaultColor;
        }

        if ((mask & 2) != 0) {
            rules = colorConfig.rules;
        }

        return colorConfig.copy(defaultColor, rules);
    }

    @Override
    public String toString() {
        return "ColorConfig(defaultColor=" + this.defaultColor + ", rules=" + this.rules + ')';
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(this.defaultColor) * 31 + this.rules.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof ColorConfig)) {
            return false;
        }

        ColorConfig colorConfig = (ColorConfig)other;
        return this.defaultColor == colorConfig.defaultColor
            && Intrinsics.areEqual(this.rules, colorConfig.rules);
    }
}
