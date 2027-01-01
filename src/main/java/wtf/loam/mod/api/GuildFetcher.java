package wtf.loam.mod.api;

import java.util.UUID;

/** Loads the guild of a player. */
public final class GuildFetcher implements PlayerFetcher<GuildData> {
    public static final GuildFetcher INSTANCE = new GuildFetcher();

    private GuildFetcher() {
    }

    public GuildData fetch(UUID id) {
        return API.INSTANCE.fetchGuild(id);
    }
}
