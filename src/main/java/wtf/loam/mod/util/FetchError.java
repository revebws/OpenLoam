package wtf.loam.mod.util;

import kotlin.jvm.internal.Intrinsics;

/** Fetching the value failed. */
public final class FetchError implements FetchState {
    private final Throwable error;

    public FetchError(Throwable error) {
        this.error = error;
    }

    public final Throwable getError() {
        return this.error;
    }

    public final Throwable component1() {
        return this.error;
    }

    public final FetchError copy(Throwable error) {
        return new FetchError(error);
    }

    public static FetchError copyWithDefaults(FetchError fetchError, Throwable error, int mask, Object marker) {
        if ((mask & 1) != 0) {
            error = fetchError.error;
        }

        return fetchError.copy(error);
    }

    @Override
    public String toString() {
        return "Error(error=" + this.error + ')';
    }

    @Override
    public int hashCode() {
        return this.error.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof FetchError)) {
            return false;
        }

        return Intrinsics.areEqual(this.error, ((FetchError)obj).error);
    }
}
