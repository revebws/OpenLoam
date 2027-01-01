package wtf.loam.mod.feature.patpat;

import kotlin.ranges.RangesKt;

/** Progress of the pat animation of one entity, which lasts 5 ticks. */
public final class PatAnimation {
    public static final PatAnimationCompanion companion = new PatAnimationCompanion();
    private int ticks;

    public final void tick() {
        this.ticks++;
    }

    public final void reset() {
        this.ticks = 0;
    }

    public final boolean isFinished() {
        return this.ticks > 5;
    }

    public final float getProgress(float partialTicks) {
        return RangesKt.coerceAtMost((this.ticks + partialTicks) / 5.0F, 1.0F);
    }
}
