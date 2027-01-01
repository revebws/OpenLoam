package wtf.loam.mod.feature.overlay;

import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function2;
import wtf.loam.mod.util.FetchStates;
import wtf.loam.mod.util.Utils;

/** Stores the outcome of the Hypixel stats request in the player data. */
public final class HypixelDataCallback implements Function2<Object, Throwable, Unit> {
    final PlayerData playerData;

    public HypixelDataCallback(PlayerData playerData) {
        this.playerData = playerData;
    }

    public final Unit invoke(Object result, Throwable throwable) {
        if (throwable != null) {
            this.playerData.setHypixelData(FetchStates.fromResult(ResultKt.createFailure(Utils.unwrapCompletionException(throwable))));
        } else {
            this.playerData.setHypixelData(FetchStates.fromResult(result));
        }

        return Unit.INSTANCE;
    }
}
