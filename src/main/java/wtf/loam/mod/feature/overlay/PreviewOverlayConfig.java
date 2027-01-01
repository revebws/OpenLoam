package wtf.loam.mod.feature.overlay;

import java.util.List;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;

/** Config of a mode with its columns replaced by the ones being previewed. */
public final class PreviewOverlayConfig implements OverlayConfig {
    private final OverlayConfig modeConfig;
    private final List<OverlayColumn> columns;

    PreviewOverlayConfig(OverlayPreview preview, List<OverlayColumn> columns) {
        this.modeConfig = OverlayPreview.getMode(preview).getOverlayConfig();
        this.columns = columns;
    }

    @Override
    public List<OverlayColumn> getColumns() {
        return this.columns;
    }

    @Override
    public List<OverlayElement> getHeader() {
        return this.modeConfig.getHeader();
    }

    @Override
    public List<OverlayElement> getFooter() {
        return this.modeConfig.getFooter();
    }

    @Override
    public List<OverlayElement> getCompactHeader() {
        return this.modeConfig.getCompactHeader();
    }

    @Override
    public List<OverlayElement> getCompactFooter() {
        return this.modeConfig.getCompactFooter();
    }

    @Override
    public String getNamePrefix(HypixelData hypixel) {
        return this.modeConfig.getNamePrefix(hypixel);
    }

    @Override
    public OverlayElement getCompactStat(PlayerData p) {
        return this.modeConfig.getCompactStat(p);
    }

    @Override
    public OverlayElement getCompactSuffix(PlayerData p, OverlayMode mode) {
        return this.modeConfig.getCompactSuffix(p, mode);
    }
}
