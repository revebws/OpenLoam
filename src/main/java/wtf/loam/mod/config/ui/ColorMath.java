package wtf.loam.mod.config.ui;

import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;

/** Operations on ARGB colors. */
public final class ColorMath {
    public static final int mix(int from, int to, float progress) {
        return mixChannel(from, to, progress, 24)
            | mixChannel(from, to, progress, 16)
            | mixChannel(from, to, progress, 8)
            | mixChannel(from, to, progress, 0);
    }

    public static final int multiplyAlpha(int color, float alpha) {
        return RangesKt.coerceIn(MathKt.roundToInt((color >>> 24) * alpha), 0, 255) << 24 | color & 0xFFFFFF;
    }

    private static final int mixChannel(int from, int to, float progress, int shift) {
        int start = from >>> shift & 0xFF;
        return RangesKt.coerceIn(MathKt.roundToInt(start + ((to >>> shift & 0xFF) - start) * progress), 0, 255) << shift;
    }
}
