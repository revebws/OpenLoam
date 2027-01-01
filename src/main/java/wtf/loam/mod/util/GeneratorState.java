package wtf.loam.mod.util;

/** Items generated so far and seconds until the next one, for the diamond and emerald generators. */
public final class GeneratorState {
    private final int diamondCount;
    private final int emeraldCount;
    private final int diamondTimer;
    private final int emeraldTimer;

    public GeneratorState(int diamondCount, int emeraldCount, int diamondTimer, int emeraldTimer) {
        this.diamondCount = diamondCount;
        this.emeraldCount = emeraldCount;
        this.diamondTimer = diamondTimer;
        this.emeraldTimer = emeraldTimer;
    }

    public final int getDiamondCount() {
        return this.diamondCount;
    }

    public final int getEmeraldCount() {
        return this.emeraldCount;
    }

    public final int getDiamondTimer() {
        return this.diamondTimer;
    }

    public final int getEmeraldTimer() {
        return this.emeraldTimer;
    }

    public final int component1() {
        return this.diamondCount;
    }

    public final int component2() {
        return this.emeraldCount;
    }

    public final int component3() {
        return this.diamondTimer;
    }

    public final int component4() {
        return this.emeraldTimer;
    }

    public final GeneratorState copy(int diamondCount, int emeraldCount, int diamondTimer, int emeraldTimer) {
        return new GeneratorState(diamondCount, emeraldCount, diamondTimer, emeraldTimer);
    }

    public static GeneratorState copyWithDefaults(GeneratorState generatorState, int diamondCount, int emeraldCount, int diamondTimer, int emeraldTimer, int mask, Object marker) {
        if ((mask & 1) != 0) {
            diamondCount = generatorState.diamondCount;
        }

        if ((mask & 2) != 0) {
            emeraldCount = generatorState.emeraldCount;
        }

        if ((mask & 4) != 0) {
            diamondTimer = generatorState.diamondTimer;
        }

        if ((mask & 8) != 0) {
            emeraldTimer = generatorState.emeraldTimer;
        }

        return generatorState.copy(diamondCount, emeraldCount, diamondTimer, emeraldTimer);
    }

    @Override
    public String toString() {
        return "State(diamondCount="
            + this.diamondCount
            + ", emeraldCount="
            + this.emeraldCount
            + ", diamondTimer="
            + this.diamondTimer
            + ", emeraldTimer="
            + this.emeraldTimer
            + ')';
    }

    @Override
    public int hashCode() {
        return ((Integer.hashCode(this.diamondCount) * 31 + Integer.hashCode(this.emeraldCount)) * 31 + Integer.hashCode(this.diamondTimer)) * 31 + Integer.hashCode(this.emeraldTimer);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof GeneratorState)) {
            return false;
        }

        GeneratorState other = (GeneratorState)obj;
        return this.diamondCount == other.diamondCount
            && this.emeraldCount == other.emeraldCount
            && this.diamondTimer == other.diamondTimer
            && this.emeraldTimer == other.emeraldTimer;
    }
}
