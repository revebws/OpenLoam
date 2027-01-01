package wtf.loam.mod.feature;

import wtf.loam.mod.LoamMod;
import wtf.loam.mod.config.LegacyConfig;
import wtf.loam.mod.util.GameDetector;

/** Shortcuts to the config and the game detector for the features of this package. */
public final class FeatureContext {
    private static final LegacyConfig config() {
        return LoamMod.INSTANCE.getConfig();
    }

    private static final GameDetector gameDetector() {
        return LoamMod.INSTANCE.getGameDetector();
    }

    public static final LegacyConfig getConfig() {
        return config();
    }

    public static final GameDetector getGameDetector() {
        return gameDetector();
    }
}
