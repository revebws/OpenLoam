package wtf.loam.mod.config.ui;

import java.util.HashMap;
import kotlin.ranges.RangesKt;

/** Frame-rate independent animations, each one identified by a key. */
public final class Animator {
    private final HashMap<Object, Float> values = new HashMap<>();
    private long lastFrameTime = System.nanoTime();
    private float frameSeconds;

    public final void beginFrame() {
        long now = System.nanoTime();
        this.frameSeconds = RangesKt.coerceIn((float)(now - this.lastFrameTime) / 1.0E9F, 0.0F, 0.1F);
        this.lastFrameTime = now;
    }

    public final float animate(Object key, float target, float speed) {
        Float previous = this.values.get(key);
        float current = previous != null ? previous : target;
        float next = Math.abs(target - current) < 0.001F
            ? target
            : current + (target - current) * (1.0F - (float)Math.exp(-speed * this.frameSeconds));
        this.values.put(key, next);
        return next;
    }

    public static float animateWithDefaults(Animator animator, Object key, float target, float speed, int mask, Object marker) {
        if ((mask & 4) != 0) {
            speed = 16.0F;
        }

        return animator.animate(key, target, speed);
    }

    public final float animateToggle(Object key, boolean active, float speed) {
        return this.animate(key, active ? 1.0F : 0.0F, speed);
    }

    public static float animateToggleWithDefaults(Animator animator, Object key, boolean active, float speed, int mask, Object marker) {
        if ((mask & 4) != 0) {
            speed = 16.0F;
        }

        return animator.animateToggle(key, active, speed);
    }

    /** Same as {@code approach}, for positions: stops when less than half a pixel is left. */
    public final float approachPixels(float current, float target, float speed) {
        return Math.abs(target - current) < 0.5F
            ? target
            : current + (target - current) * (1.0F - (float)Math.exp(-speed * this.frameSeconds));
    }

    public final float approach(float current, float target, float speed) {
        return Math.abs(target - current) < 0.001F
            ? target
            : current + (target - current) * (1.0F - (float)Math.exp(-speed * this.frameSeconds));
    }
}
