package wtf.loam.mod.feature.overlay;

import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.API;
import wtf.loam.mod.api.GuildData;
import wtf.loam.mod.api.GuildFetcher;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.api.HypixelDataFetcher;
import wtf.loam.mod.api.PlayerCache;
import wtf.loam.mod.util.FetchError;
import wtf.loam.mod.util.FetchPending;
import wtf.loam.mod.util.FetchStates;
import wtf.loam.mod.util.FunctionBiConsumer;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.MinecraftExecutor;
import wtf.loam.mod.util.Utils;

/** Creates player data and fetches its UUID, stats, guild, skin and tags in the background. */
public final class PlayerDataLoader {
    public final PlayerData load(String name, PlayerIdentity identity, InGamePlayerData inGamePlayerData) {
        final PlayerData playerData = new PlayerData(
            name, FetchPending.INSTANCE, FetchPending.INSTANCE, FetchPending.INSTANCE, new ArrayList<>(), inGamePlayerData, null, false
        );
        CompletableFuture<UUID> uuidFuture;
        if (identity instanceof TrustedIdentity) {
            uuidFuture = CompletableFuture.completedFuture(((TrustedIdentity)identity).getId());
        } else if (Intrinsics.areEqual(identity, NickedIdentity.INSTANCE)) {
            uuidFuture = Utils.failedFuture(new NickedPlayerException());
        } else {
            if (!Intrinsics.areEqual(identity, UnknownIdentity.INSTANCE)) {
                throw new NoWhenBranchMatchedException();
            }

            Function1<Pair<String, UUID>, UUID> requireUuid = nameAndUuid -> {
                try {
                    UUID uuid = nameAndUuid != null ? nameAndUuid.getSecond() : null;
                    if (uuid != null) {
                        return uuid;
                    }

                    throw new UnknownUuidException();
                } catch (Exception checked) {
                    throw KotlinCompat.rethrow(checked);
                }
            };
            uuidFuture = Utils.logErrors(Utils.supplyAsync(LoamMod.INSTANCE, () -> API.INSTANCE.fetchUuid(name))).thenApply(it -> requireUuid.invoke(it));
        }

        Function2<Object, Throwable, Unit> onUuidResolved = new Function2<Object, Throwable, Unit>() {
            public final Unit invoke(Object value, Throwable throwable) {
                Object result = throwable != null ? ResultKt.createFailure(Utils.unwrapCompletionException(throwable)) : value;
                playerData.setUuid(FetchStates.fromResult(result));
                Throwable failureCause = KotlinCompat.exceptionOrNull(result);
                if (failureCause != null) {
                    FetchError fetchError = new FetchError(failureCause);
                    playerData.setHypixelData(fetchError);
                    playerData.setGuildData(fetchError);
                }

                if (KotlinCompat.isSuccess(result)) {
                    UUID uuid = (UUID)result;
                    CompletableFuture<HypixelData> hypixelDataFuture = PlayerCache.INSTANCE.get(uuid, HypixelDataFetcher.INSTANCE);
                    hypixelDataFuture.whenCompleteAsync(new FunctionBiConsumer(new HypixelDataCallback(playerData)), new MinecraftExecutor(Utils.getMinecraft()));
                    CompletableFuture<GuildData> guildDataFuture = PlayerCache.INSTANCE.get(uuid, GuildFetcher.INSTANCE);
                    guildDataFuture.whenCompleteAsync(new FunctionBiConsumer(new GuildDataCallback(playerData)), new MinecraftExecutor(Utils.getMinecraft()));
                    if (inGamePlayerData == null) {
                        Utils.thenAcceptOnMainThread(Utils.logErrors(Utils.supplyAsync(LoamMod.INSTANCE, new ProfileTexturesRequest(uuid, name))), new SkinLoadCallback(playerData));
                    }

                    for (String apiUrl : LoamMod.INSTANCE.getConfig().getCustomCubelifyApis()) {
                        Utils.thenAcceptOnMainThread(
                            Utils.logErrors(Utils.supplyAsync(LoamMod.INSTANCE, new CubelifyTagsRequest(apiUrl, name, uuid))), new CustomTagsCallback(playerData)
                        );
                    }
                }

                return Unit.INSTANCE;
            }
        };
        uuidFuture.whenCompleteAsync(new FunctionBiConsumer(onUuidResolved), new MinecraftExecutor(Utils.getMinecraft()));
        return playerData;
    }
}
