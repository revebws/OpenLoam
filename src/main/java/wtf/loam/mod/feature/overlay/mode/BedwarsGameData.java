package wtf.loam.mod.feature.overlay.mode;

import kotlin.jvm.internal.Intrinsics;
import wtf.loam.mod.util.GeneratorTimers;

/** State of a started Bed Wars game. */
public final class BedwarsGameData {
    private final GeneratorTimers timers;

    public BedwarsGameData(GeneratorTimers generatorTimers) {
        this.timers = generatorTimers;
    }

    public final GeneratorTimers getTimers() {
        return this.timers;
    }

    public final GeneratorTimers component1() {
        return this.timers;
    }

    public final BedwarsGameData copy(GeneratorTimers generatorTimers) {
        return new BedwarsGameData(generatorTimers);
    }

    public static BedwarsGameData copyWithDefaults(BedwarsGameData gameData, GeneratorTimers generatorTimers, int mask, Object unused) {
        if ((mask & 1) != 0) {
            generatorTimers = gameData.timers;
        }

        return gameData.copy(generatorTimers);
    }

    @Override
    public String toString() {
        return "GameData(timers=" + this.timers + ')';
    }

    @Override
    public int hashCode() {
        return this.timers == null ? 0 : this.timers.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof BedwarsGameData)) {
            return false;
        }

        return Intrinsics.areEqual(this.timers, ((BedwarsGameData)other).timers);
    }
}
