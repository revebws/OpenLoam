package wtf.loam.mod.feature.overlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.config.ColumnsPreview;
import wtf.loam.mod.config.OverlayCategory;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;

/** Preview of the overlay columns in the config screen, filled with the user's own stats. */
public final class OverlayPreview implements ColumnsPreview {
    private static final SelfPlayerProvider selfPlayerProvider = new SelfPlayerProvider();
    private final OverlayMode mode;
    private static PlayerData cachedPlayer;

    public OverlayPreview(OverlayMode mode) {
        this.mode = mode;
    }

    @Override
    public Pair<Integer, Integer> getSize(List<String> keys) {
        return LoamMod.INSTANCE.getPlayerRegistry().getOverlayRenderer().measurePreview(this.getPreviewPlayers(), this.createPreviewConfig(keys), this.mode);
    }

    @Override
    public void render(List<String> keys) {
        int backgroundColor = OverlayCategory.INSTANCE.getBackgroundOpacity() << 24;
        LoamMod.INSTANCE.getPlayerRegistry().getOverlayRenderer().renderPreview(this.getPreviewPlayers(), this.createPreviewConfig(keys), this.mode, backgroundColor);
    }

    private final OverlayConfig createPreviewConfig(List<String> keys) {
        Map<String, OverlayColumn> availableColumns = this.mode.getColumns();
        List<OverlayColumn> columns = new ArrayList<>();

        for (String key : keys) {
            OverlayColumn overlayColumn = availableColumns.get(key);
            if (overlayColumn != null) {
                columns.add(overlayColumn);
            }
        }

        return new PreviewOverlayConfig(this, columns);
    }

    private final List<PlayerData> getPreviewPlayers() {
        return CollectionsKt.listOf(selfPlayerProvider.getOrLoad());
    }

    public static final OverlayMode getMode(OverlayPreview preview) {
        return preview.mode;
    }

    public static final PlayerData getCachedPlayer() {
        return cachedPlayer;
    }

    public static final SelfPlayerProvider getSelfPlayerProvider() {
        return selfPlayerProvider;
    }

    public static final void setCachedPlayer(PlayerData value) {
        cachedPlayer = value;
    }
}
