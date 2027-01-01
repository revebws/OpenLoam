package wtf.loam.mod.config;

import kotlin.jvm.internal.Intrinsics;

/** The config file exists but could not be read or parsed. */
public final class ConfigUnreadable implements ConfigLoadResult {
    private final Throwable cause;

    public ConfigUnreadable(Throwable cause) {
        this.cause = cause;
    }

    public final Throwable getCause() {
        return this.cause;
    }

    public final Throwable component1() {
        return this.cause;
    }

    public final ConfigUnreadable copy(Throwable cause) {
        return new ConfigUnreadable(cause);
    }

    public static ConfigUnreadable copyWithDefaults(ConfigUnreadable unreadable, Throwable cause, int mask, Object marker) {
        if ((mask & 1) != 0) {
            cause = unreadable.cause;
        }

        return unreadable.copy(cause);
    }

    @Override
    public String toString() {
        return "Unreadable(cause=" + this.cause + ')';
    }

    @Override
    public int hashCode() {
        return this.cause.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof ConfigUnreadable)) {
            return false;
        }

        ConfigUnreadable configUnreadable = (ConfigUnreadable)other;
        return Intrinsics.areEqual(this.cause, configUnreadable.cause);
    }
}
