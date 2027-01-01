package wtf.loam.mod.feature.overlay.mode;

import kotlin.sequences.SequencesKt;
import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.PlayerDataExtensions;
import wtf.loam.mod.util.Utils;

/** Session of a Murder Mystery game. */
public final class MurderMysterySession implements GameSession {
    private final String gameMode;
    private final MurderMysteryOverlay overlayMode;

    public MurderMysterySession(String gameMode) {
        this.gameMode = gameMode;
        this.overlayMode = MurderMysteryOverlay.INSTANCE;
    }

    public final String getGameMode() {
        return this.gameMode;
    }

    public MurderMysteryOverlay getOverlayMode() {
        return this.overlayMode;
    }

    @Override
    public void collectPlayers(PlayerCollector cb) {
        for (NetworkPlayerInfo networkPlayerInfo : SequencesKt.asIterable(Utils.withoutNpcs(Utils.getTabPlayers(Utils.getMinecraft())))) {
            PlayerCollector.collectWithDefaults(cb, networkPlayerInfo, null, 2, null);
        }
    }

    @Override
    public boolean shouldShow(PlayerData p) {
        return PlayerDataExtensions.isInTabList(p);
    }
}
