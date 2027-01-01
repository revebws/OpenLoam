package wtf.loam.mod.config;

/** The config file was written successfully. */
public final class ConfigSaved implements ConfigSaveResult {
    public static final ConfigSaved INSTANCE = new ConfigSaved();

    private ConfigSaved() {
    }

    @Override
    public String toString() {
        return "Saved";
    }

    @Override
    public int hashCode() {
        return 1073699193;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof ConfigSaved;
    }
}
