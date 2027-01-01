package wtf.loam.mod.api;

import java.util.UUID;

/** Loads the Hypixel statistics of a player. */
public final class HypixelDataFetcher implements PlayerFetcher<HypixelData> {
    public static final HypixelDataFetcher INSTANCE = new HypixelDataFetcher();

    private HypixelDataFetcher() {
    }

    public HypixelData fetch(UUID id) {
        return API.INSTANCE.fetchHypixelData(id);
    }
}
