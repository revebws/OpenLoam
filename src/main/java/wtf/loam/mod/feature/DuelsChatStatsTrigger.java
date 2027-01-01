package wtf.loam.mod.feature;

import net.hypixel.data.type.GameType;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.LocationUpdateEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;

/** Looks up the opponents once per Duels game to print their stats in the chat. */
public final class DuelsChatStatsTrigger {
    public static final DuelsChatStatsTrigger INSTANCE = new DuelsChatStatsTrigger();
    private static DuelsOpponentLookup opponentLookup;

    private DuelsChatStatsTrigger() {
    }

    @Subscribe
    public final void onLocationUpdate(LocationUpdateEvent e) {
        opponentLookup = LoamMod.INSTANCE.getGameDetector().getServerType() == GameType.DUELS && LoamMod.INSTANCE.getGameDetector().getLobbyName() == null
            ? new DuelsOpponentLookup(LoamMod.INSTANCE.getGameDetector().getMode())
            : null;
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (LoamMod.INSTANCE.getConfig().isDuelsChatStats() && opponentLookup != null) {
            opponentLookup.tick();
        }
    }
}
