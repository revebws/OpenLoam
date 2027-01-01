package wtf.loam.mod.config.ui;

import kotlin.ranges.RangesKt;

/** Immutable rectangle. */
public final class Rect {
    private final float x;
    private final float y;
    private final float width;
    private final float height;

    public Rect(float x, float y, float width, float height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public final float getX() {
        return this.x;
    }

    public final float getY() {
        return this.y;
    }

    public final float getWidth() {
        return this.width;
    }

    public final float getHeight() {
        return this.height;
    }

    public final float getRight() {
        return this.x + this.width;
    }

    public final float getBottom() {
        return this.y + this.height;
    }

    public final float getCenterY() {
        return this.y + this.height / 2.0F;
    }

    public final boolean contains(float pointX, float pointY) {
        return pointX >= this.x && pointX < this.getRight() && pointY >= this.y && pointY < this.getBottom();
    }

    public final Rect inset(float amount) {
        return new Rect(this.x + amount, this.y + amount, this.width - amount * 2.0F, this.height - amount * 2.0F);
    }

    public final Rect intersect(Rect other) {
        float left = Math.max(this.x, other.x);
        float top = Math.max(this.y, other.y);
        return new Rect(
            left,
            top,
            RangesKt.coerceAtLeast(Math.min(this.getRight(), other.getRight()) - left, 0.0F),
            RangesKt.coerceAtLeast(Math.min(this.getBottom(), other.getBottom()) - top, 0.0F)
        );
    }

    public final float component1() {
        return this.x;
    }

    public final float component2() {
        return this.y;
    }

    public final float component3() {
        return this.width;
    }

    public final float component4() {
        return this.height;
    }

    public final Rect copy(float x, float y, float width, float height) {
        return new Rect(x, y, width, height);
    }

    public static Rect copyWithDefaults(Rect rect, float x, float y, float width, float height, int mask, Object marker) {
        if ((mask & 1) != 0) {
            x = rect.x;
        }

        if ((mask & 2) != 0) {
            y = rect.y;
        }

        if ((mask & 4) != 0) {
            width = rect.width;
        }

        if ((mask & 8) != 0) {
            height = rect.height;
        }

        return rect.copy(x, y, width, height);
    }

    @Override
    public String toString() {
        return "Rect(x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height=" + this.height + ')';
    }

    @Override
    public int hashCode() {
        return ((Float.hashCode(this.x) * 31 + Float.hashCode(this.y)) * 31 + Float.hashCode(this.width)) * 31 + Float.hashCode(this.height);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Rect)) {
            return false;
        }

        Rect other = (Rect)obj;
        return Float.compare(this.x, other.x) == 0
            && Float.compare(this.y, other.y) == 0
            && Float.compare(this.width, other.width) == 0
            && Float.compare(this.height, other.height) == 0;
    }
}
