package wtf.loam.mod.feature.overlay;

import java.util.List;
import kotlin.collections.CollectionsKt;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;

/** Describes what an overlay shows: columns, header, footer and compact mode parts. */
public interface OverlayConfig {
    List<OverlayColumn> getColumns();

    default List<OverlayElement> getHeader() {
        return CollectionsKt.emptyList();
    }

    default List<OverlayElement> getFooter() {
        return CollectionsKt.emptyList();
    }

    default List<OverlayElement> getCompactHeader() {
        return this.getHeader();
    }

    default List<OverlayElement> getCompactFooter() {
        return this.getFooter();
    }

    default String getNamePrefix(HypixelData hypixel) {
        return null;
    }

    default OverlayElement getCompactStat(PlayerData p) {
        return null;
    }

    default OverlayElement getCompactSuffix(PlayerData p, OverlayMode mode) {
        return CommonColumns.INSTANCE.getHealthColumn().createElement(p, mode);
    }

    static List<OverlayElement> getHeaderDefault(OverlayConfig config) {
        return config.getHeader();
    }

    static List<OverlayElement> getFooterDefault(OverlayConfig config) {
        return config.getFooter();
    }

    static List<OverlayElement> getCompactHeaderDefault(OverlayConfig config) {
        return config.getCompactHeader();
    }

    static List<OverlayElement> getCompactFooterDefault(OverlayConfig config) {
        return config.getCompactFooter();
    }

    static String getNamePrefixDefault(OverlayConfig config, HypixelData hypixelData) {
        return config.getNamePrefix(hypixelData);
    }

    static OverlayElement getCompactStatDefault(OverlayConfig config, PlayerData playerData) {
        return config.getCompactStat(playerData);
    }

    static OverlayElement getCompactSuffixDefault(OverlayConfig config, PlayerData playerData, OverlayMode overlayMode) {
        return config.getCompactSuffix(playerData, overlayMode);
    }
}
