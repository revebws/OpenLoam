package wtf.loam.mod.util;

import kotlin.jvm.internal.Intrinsics;

/** The value was fetched. */
public final class FetchDone<T> implements FetchState<T> {
    private final T value;

    public FetchDone(T value) {
        this.value = value;
    }

    public final T getValue() {
        return this.value;
    }

    public final T component1() {
        return this.value;
    }

    public final FetchDone<T> copy(T value) {
        return new FetchDone<>(value);
    }

    public static FetchDone copyWithDefaults(FetchDone done, Object value, int mask, Object marker) {
        if ((mask & 1) != 0) {
            value = done.value;
        }

        return done.copy(value);
    }

    @Override
    public String toString() {
        return "Done(value=" + this.value + ')';
    }

    @Override
    public int hashCode() {
        return this.value == null ? 0 : this.value.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof FetchDone)) {
            return false;
        }

        return Intrinsics.areEqual(this.value, ((FetchDone)obj).value);
    }
}
