package wtf.loam.mod.rule;

import kotlin.jvm.internal.Intrinsics;
import wtf.loam.mod.feature.overlay.PlayerData;

/** What a rule is evaluated against. */
public final class EvaluationContext {
    private final PlayerData player;

    public EvaluationContext(PlayerData player) {
        this.player = player;
    }

    public final PlayerData getPlayer() {
        return this.player;
    }

    public final PlayerData component1() {
        return this.player;
    }

    public final EvaluationContext copy(PlayerData player) {
        return new EvaluationContext(player);
    }

    public static EvaluationContext copyWithDefaults(EvaluationContext evaluationContext, PlayerData playerData, int mask, Object marker) {
        if ((mask & 1) != 0) {
            playerData = evaluationContext.player;
        }

        return evaluationContext.copy(playerData);
    }

    @Override
    public String toString() {
        return "EvaluationContext(player=" + this.player + ')';
    }

    @Override
    public int hashCode() {
        return this.player.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof EvaluationContext)) {
            return false;
        }

        return Intrinsics.areEqual(this.player, ((EvaluationContext)other).player);
    }
}
