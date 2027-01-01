package wtf.loam.mod.feature.overlay;

import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import wtf.loam.mod.util.FetchStates;
import wtf.loam.mod.util.Utils;

/** Stores the outcome of the guild request in the player data. */
public final class GuildDataCallback implements Function2<Object, Throwable, Unit> {
    final PlayerData playerData;

    public GuildDataCallback(PlayerData playerData) {
        this.playerData = playerData;
    }

    public final Unit invoke(Object result, Throwable throwable) {
        if (throwable != null) {
            this.playerData.setGuildData(FetchStates.fromResult(ResultKt.createFailure(Utils.unwrapCompletionException(throwable))));
        } else {
            this.playerData.setGuildData(FetchStates.fromResult(result));
        }

        return Unit.INSTANCE;
    }
}
