package wtf.loam.mod.api;

import java.util.UUID;

/** Loads one kind of data about a player; used as key of the {@link PlayerCache}. */
public interface PlayerFetcher<T> {
    T fetch(UUID uuid);
}
