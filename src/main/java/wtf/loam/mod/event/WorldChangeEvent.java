package wtf.loam.mod.event;

import net.minecraft.client.multiplayer.WorldClient;

/** Posted when the client loads another world, or none. */
public final class WorldChangeEvent extends Event {
    private final WorldClient world;

    public WorldChangeEvent(WorldClient world) {
        super(false);
        this.world = world;
    }

    public final WorldClient getWorld() {
        return this.world;
    }
}
