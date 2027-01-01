package wtf.loam.mod.config;

import kotlin.jvm.internal.Intrinsics;

/** The config file could not be written. */
public final class ConfigSaveFailed implements ConfigSaveResult {
    private final Throwable cause;

    public ConfigSaveFailed(Throwable cause) {
        this.cause = cause;
    }

    public final Throwable getCause() {
        return this.cause;
    }

    public final Throwable component1() {
        return this.cause;
    }

    public final ConfigSaveFailed copy(Throwable cause) {
        return new ConfigSaveFailed(cause);
    }

    public static ConfigSaveFailed copyWithDefaults(ConfigSaveFailed readFailed, Throwable cause, int mask, Object marker) {
        if ((mask & 1) != 0) {
            cause = readFailed.cause;
        }

        return readFailed.copy(cause);
    }

    @Override
    public String toString() {
        return "Failed(cause=" + this.cause + ')';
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

        if (!(other instanceof ConfigSaveFailed)) {
            return false;
        }

        ConfigSaveFailed configSaveFailed = (ConfigSaveFailed)other;
        return Intrinsics.areEqual(this.cause, configSaveFailed.cause);
    }
}
