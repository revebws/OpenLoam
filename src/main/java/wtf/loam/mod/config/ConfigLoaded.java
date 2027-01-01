package wtf.loam.mod.config;

/** The config file was read successfully. */
public final class ConfigLoaded implements ConfigLoadResult {
    public static final ConfigLoaded INSTANCE = new ConfigLoaded();

    private ConfigLoaded() {
    }

    @Override
    public String toString() {
        return "Loaded";
    }

    @Override
    public int hashCode() {
        return -1792200054;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof ConfigLoaded;
    }
}
