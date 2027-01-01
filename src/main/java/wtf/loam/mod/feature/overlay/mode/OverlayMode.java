package wtf.loam.mod.feature.overlay.mode;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import kotlin.collections.MapsKt;
import net.hypixel.data.type.GameType;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.config.OverlayModeSettings;
import wtf.loam.mod.feature.overlay.OverlayColumn;
import wtf.loam.mod.feature.overlay.OverlayConfig;
import wtf.loam.mod.feature.overlay.OverlayElement;
import wtf.loam.mod.feature.overlay.PlayerData;

/** A game supported by the overlay, with its columns and settings. */
public abstract class OverlayMode {
    private final String name;
    private final GameType gameType;
    private Comparator<PlayerData> comparator;
    private String replayName;
    private boolean resolvesV2UuidsByName;
    private final OverlayConfig overlayConfig;

    OverlayMode(String name, GameType gameType) {
        this.name = name;
        this.gameType = gameType;
        this.overlayConfig = new OverlayConfig() {
            @Override
            public List<OverlayColumn> getColumns() {
                return OverlayMode.this.getSettings().getColumns();
            }

            @Override
            public String getNamePrefix(HypixelData hypixel) {
                return OverlayMode.this.getNamePrefix(hypixel);
            }

            @Override
            public OverlayElement getCompactStat(PlayerData p) {
                return OverlayMode.this.getSettings().getCompactModeColumn().createElement(p, OverlayMode.this);
            }
        };
    }

    public final String getName() {
        return this.name;
    }

    public final GameType getGameType() {
        return this.gameType;
    }

    public abstract Map<String, OverlayColumn> getColumns();

    public abstract List<String> getDefaultColumns();

    public abstract List<String> getCompactStats();

    public abstract String getDefaultCompactStat();

    public Comparator<PlayerData> getComparator() {
        return this.comparator;
    }

    public String getReplayName() {
        return this.replayName;
    }

    public boolean resolvesV2UuidsByName() {
        return this.resolvesV2UuidsByName;
    }

    public abstract GameSession createSession(String gameMode);

    public String getNamePrefix(HypixelData hypixel) {
        return null;
    }

    public final OverlayModeSettings getSettings() {
        return MapsKt.getValue(LoamMod.INSTANCE.getConfig().getOverlays(), this);
    }

    public final OverlayConfig getOverlayConfig() {
        return this.overlayConfig;
    }
}
