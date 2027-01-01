package wtf.loam.mod.util;

import kotlin.jvm.internal.Intrinsics;

/** Version of this build of the mod. */
public final class BuildInfo {
    private final boolean develop;
    private final String version;

    public BuildInfo(boolean develop, String version) {
        this.develop = develop;
        this.version = version;
    }

    public final boolean isDevelop() {
        return this.develop;
    }

    public final String getVersion() {
        return this.version;
    }

    public final boolean component1() {
        return this.develop;
    }

    public final String component2() {
        return this.version;
    }

    public final BuildInfo copy(boolean develop, String version) {
        return new BuildInfo(develop, version);
    }

    public static BuildInfo copyWithDefaults(BuildInfo buildInfo, boolean develop, String version, int mask, Object marker) {
        if ((mask & 1) != 0) {
            develop = buildInfo.develop;
        }

        if ((mask & 2) != 0) {
            version = buildInfo.version;
        }

        return buildInfo.copy(develop, version);
    }

    @Override
    public String toString() {
        return "BuildInfo(develop=" + this.develop + ", version=" + this.version + ')';
    }

    @Override
    public int hashCode() {
        return Boolean.hashCode(this.develop) * 31 + this.version.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof BuildInfo)) {
            return false;
        }

        BuildInfo other = (BuildInfo)obj;
        return this.develop == other.develop
            && Intrinsics.areEqual(this.version, other.version);
    }
}
