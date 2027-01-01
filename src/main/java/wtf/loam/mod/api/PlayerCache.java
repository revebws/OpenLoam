package wtf.loam.mod.api;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.util.Utils;

/** Remembers the data fetched about players until the world changes. */
public final class PlayerCache {
    public static final PlayerCache INSTANCE = new PlayerCache();
    private static final ConcurrentHashMap<Pair<PlayerFetcher<?>, UUID>, CompletableFuture<?>> cache = new ConcurrentHashMap<>();

    private PlayerCache() {
    }

    public final <T> CompletableFuture<T> get(UUID uuid, PlayerFetcher<T> fetcher) {
        return (CompletableFuture<T>)cache.computeIfAbsent(TuplesKt.to(fetcher, uuid), cacheKey -> Utils.logErrors(Utils.supplyAsync(LoamMod.INSTANCE, () -> fetcher.fetch(uuid))));
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent event) {
        cache.clear();
    }
}
