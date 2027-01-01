package wtf.loam.mod.event;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.entity.player.EntityPlayer;

/** Collects a prefix and a suffix to show around the nametag of a player. */
public final class ModifyNametagEvent extends Event {
    private final EntityPlayer player;
    private String prefix;
    private String suffix;

    public ModifyNametagEvent(EntityPlayer player, String prefix, String suffix) {
        super(false);
        this.player = player;
        this.prefix = prefix;
        this.suffix = suffix;
    }

    public final EntityPlayer getPlayer() {
        return this.player;
    }

    public final String getPrefix() {
        return this.prefix;
    }

    public final void setPrefix(String value) {
        this.prefix = value;
    }

    public final String getSuffix() {
        return this.suffix;
    }

    public final void setSuffix(String value) {
        this.suffix = value;
    }

    public final EntityPlayer component1() {
        return this.player;
    }

    public final String component2() {
        return this.prefix;
    }

    public final String component3() {
        return this.suffix;
    }

    public final ModifyNametagEvent copy(EntityPlayer player, String prefix, String suffix) {
        return new ModifyNametagEvent(player, prefix, suffix);
    }

    public static ModifyNametagEvent copyWithDefaults(
        ModifyNametagEvent event, EntityPlayer player, String prefix, String suffix, int mask, Object marker
    ) {
        if ((mask & 1) != 0) {
            player = event.player;
        }

        if ((mask & 2) != 0) {
            prefix = event.prefix;
        }

        if ((mask & 4) != 0) {
            suffix = event.suffix;
        }

        return event.copy(player, prefix, suffix);
    }

    @Override
    public String toString() {
        return "ModifyNametagEvent(player=" + this.player + ", prefix=" + this.prefix + ", suffix=" + this.suffix + ')';
    }

    @Override
    public int hashCode() {
        return (this.player.hashCode() * 31 + this.prefix.hashCode()) * 31 + this.suffix.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof ModifyNametagEvent)) {
            return false;
        }

        ModifyNametagEvent other = (ModifyNametagEvent)obj;
        return Intrinsics.areEqual(this.player, other.player)
            && Intrinsics.areEqual(this.prefix, other.prefix)
            && Intrinsics.areEqual(this.suffix, other.suffix);
    }
}
