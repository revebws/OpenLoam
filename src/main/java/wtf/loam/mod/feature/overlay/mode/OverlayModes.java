package wtf.loam.mod.feature.overlay.mode;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import net.hypixel.data.type.ServerType;

/** List of the overlay modes. */
public final class OverlayModes {
    public static final OverlayModes INSTANCE = new OverlayModes();
    private static final List<OverlayMode> modes = CollectionsKt.listOf(
        BedwarsOverlay.INSTANCE, SkywarsOverlay.INSTANCE, DuelsOverlay.INSTANCE, MurderMysteryOverlay.INSTANCE
    );

    private OverlayModes() {
    }

    public final List<OverlayMode> getModes() {
        return modes;
    }

    public final OverlayMode findByServerType(ServerType serverType) {
        for (OverlayMode mode : modes) {
            if (mode.getGameType() == serverType) {
                return mode;
            }
        }

        return null;
    }

    public final OverlayMode findByReplayName(String name) {
        for (OverlayMode mode : modes) {
            if (Intrinsics.areEqual(mode.getReplayName(), name)) {
                return mode;
            }
        }

        return null;
    }
}
