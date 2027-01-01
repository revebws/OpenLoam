package wtf.loam.mod.feature.overlay;

import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;

/** The UUID of the player is known. */
public final class TrustedIdentity implements PlayerIdentity {
    private final UUID id;

    public TrustedIdentity(UUID id) {
        this.id = id;
    }

    public final UUID getId() {
        return this.id;
    }

    public final UUID component1() {
        return this.id;
    }

    public final TrustedIdentity copy(UUID id) {
        return new TrustedIdentity(id);
    }

    public static TrustedIdentity copyWithDefaults(TrustedIdentity trustedSkin, UUID uuid, int mask, Object unused) {
        if ((mask & 1) != 0) {
            uuid = trustedSkin.id;
        }

        return trustedSkin.copy(uuid);
    }

    @Override
    public String toString() {
        return "Trusted(id=" + this.id + ')';
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof TrustedIdentity)) {
            return false;
        }

        return Intrinsics.areEqual(this.id, ((TrustedIdentity)other).id);
    }
}
