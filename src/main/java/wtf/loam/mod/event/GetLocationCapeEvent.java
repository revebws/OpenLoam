package wtf.loam.mod.event;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;

/** Lets subscribers replace the cape texture of a player. */
public final class GetLocationCapeEvent extends Event {
    private final NetworkPlayerInfo info;
    private ResourceLocation loc;

    public GetLocationCapeEvent(NetworkPlayerInfo info, ResourceLocation loc) {
        super(false);
        this.info = info;
        this.loc = loc;
    }

    public final NetworkPlayerInfo getInfo() {
        return this.info;
    }

    public final ResourceLocation getLoc() {
        return this.loc;
    }

    public final void setLoc(ResourceLocation loc) {
        this.loc = loc;
    }

    public final NetworkPlayerInfo component1() {
        return this.info;
    }

    public final ResourceLocation component2() {
        return this.loc;
    }

    public final GetLocationCapeEvent copy(NetworkPlayerInfo info, ResourceLocation loc) {
        return new GetLocationCapeEvent(info, loc);
    }

    public static GetLocationCapeEvent copyWithDefaults(
        GetLocationCapeEvent event, NetworkPlayerInfo info, ResourceLocation loc, int mask, Object marker
    ) {
        if ((mask & 1) != 0) {
            info = event.info;
        }

        if ((mask & 2) != 0) {
            loc = event.loc;
        }

        return event.copy(info, loc);
    }

    @Override
    public String toString() {
        return "GetLocationCapeEvent(info=" + this.info + ", loc=" + this.loc + ')';
    }

    @Override
    public int hashCode() {
        return this.info.hashCode() * 31 + (this.loc == null ? 0 : this.loc.hashCode());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof GetLocationCapeEvent)) {
            return false;
        }

        GetLocationCapeEvent other = (GetLocationCapeEvent)obj;
        return Intrinsics.areEqual(this.info, other.info)
            && Intrinsics.areEqual(this.loc, other.loc);
    }
}
