package wtf.loam.mod.config;

import kotlin.NoWhenBranchMatchedException;

/** Helpers for notifier modes and color configs. */
public final class ConfigExtensions {
    public static final boolean isDisabled(NotifierMode mode) {
        return !mode.isSound() && !mode.isTitle() && !mode.isMessage();
    }

    public static final int getColorFor(ColorConfig config, Number n) {
        double value = n.doubleValue();

        for (ColorConfigRule rule : config.getRules()) {
            boolean matches;
            switch (rule.getOp()) {
                case LTE:
                    matches = value <= rule.getNumber();
                    break;
                case GTE:
                    matches = value >= rule.getNumber();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }

            if (matches) {
                return rule.getColor();
            }
        }

        return config.getDefaultColor();
    }
}
