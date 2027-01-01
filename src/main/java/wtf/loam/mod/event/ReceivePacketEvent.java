package wtf.loam.mod.event;

import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;

/** Posted right before a received packet is handled, after the handlers that may drop it; the packet can be replaced. */
public final class ReceivePacketEvent extends CancellableEvent {
    private final NetHandlerPlayClient netHandler;
    private Packet<?> packet;

    public ReceivePacketEvent(NetHandlerPlayClient netHandler, Packet<?> packet) {
        super(false);
        this.netHandler = netHandler;
        this.packet = packet;
    }

    public final NetHandlerPlayClient getNetHandler() {
        return this.netHandler;
    }

    public final Packet<?> getPacket() {
        return this.packet;
    }

    public final void setPacket(Packet<?> value) {
        this.packet = value;
    }
}
