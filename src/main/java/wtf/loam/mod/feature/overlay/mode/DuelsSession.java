package wtf.loam.mod.feature.overlay.mode;

import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.util.Utils;

/** Session of a Duels game; opponents are listed once the game has started. */
public final class DuelsSession implements GameSession {
    private final String gameMode;
    private boolean started;
    private final DuelsOverlay overlayMode;
    private final boolean showsHealth;

    public DuelsSession(String gameMode) {
        this.gameMode = gameMode;
        this.overlayMode = DuelsOverlay.INSTANCE;
        this.showsHealth = true;
    }

    public final String getGameMode() {
        return this.gameMode;
    }

    public final boolean isStarted() {
        return this.started;
    }

    public final void setStarted(boolean started) {
        this.started = started;
    }

    public DuelsOverlay getOverlayMode() {
        return this.overlayMode;
    }

    @Override
    public boolean showsHealth() {
        return this.showsHealth;
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (!this.started && Intrinsics.areEqual(Utils.getSidebarObjectiveName(), "duels_game")) {
            this.started = true;
        }
    }

    @Override
    public void collectPlayers(PlayerCollector cb) {
        for (NetworkPlayerInfo networkPlayerInfo : SequencesKt.asIterable(SequencesKt.filter(
            Utils.withoutNpcs(Utils.getTabPlayers(Utils.getMinecraft())), it -> this.started || Intrinsics.areEqual(it.getGameProfile().getId(), Utils.getOwnUuid())
        ))) {
            PlayerCollector.collectWithDefaults(cb, networkPlayerInfo, null, 2, null);
        }
    }
}
