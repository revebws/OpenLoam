package wtf.loam.mod.event;

import net.minecraft.network.Packet;

/** Posted before a packet is sent to the server; cancelling drops it. */
public final class PreSendPacketEvent extends CancellableEvent {
    private final Packet<?> packet;

    public PreSendPacketEvent(Packet<?> packet) {
        super(false);
        this.packet = packet;
    }

    public final Packet<?> getPacket() {
        return this.packet;
    }
}
