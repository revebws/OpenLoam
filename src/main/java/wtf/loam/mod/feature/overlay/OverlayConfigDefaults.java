package wtf.loam.mod.feature.overlay;

import java.util.List;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;

/** Static forwarders to the default methods of the overlay config. */
public final class OverlayConfigDefaults {
    @Deprecated
    public static List<OverlayElement> getHeader(OverlayConfig config) {
        return OverlayConfig.getHeaderDefault(config);
    }

    @Deprecated
    public static List<OverlayElement> getFooter(OverlayConfig config) {
        return OverlayConfig.getFooterDefault(config);
    }

    @Deprecated
    public static List<OverlayElement> getCompactHeader(OverlayConfig config) {
        return OverlayConfig.getCompactHeaderDefault(config);
    }

    @Deprecated
    public static List<OverlayElement> getCompactFooter(OverlayConfig config) {
        return OverlayConfig.getCompactFooterDefault(config);
    }

    @Deprecated
    public static String getNamePrefix(OverlayConfig config, HypixelData hypixel) {
        return OverlayConfig.getNamePrefixDefault(config, hypixel);
    }

    @Deprecated
    public static OverlayElement getCompactStat(OverlayConfig config, PlayerData p) {
        return OverlayConfig.getCompactStatDefault(config, p);
    }

    @Deprecated
    public static OverlayElement getCompactSuffix(OverlayConfig config, PlayerData p, OverlayMode mode) {
        return OverlayConfig.getCompactSuffixDefault(config, p, mode);
    }
}
