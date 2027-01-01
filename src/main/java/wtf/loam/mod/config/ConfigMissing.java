package wtf.loam.mod.config;

/** There is no config file yet. */
public final class ConfigMissing implements ConfigLoadResult {
    public static final ConfigMissing INSTANCE = new ConfigMissing();

    private ConfigMissing() {
    }

    @Override
    public String toString() {
        return "Missing";
    }

    @Override
    public int hashCode() {
        return 1009176449;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof ConfigMissing;
    }
}
