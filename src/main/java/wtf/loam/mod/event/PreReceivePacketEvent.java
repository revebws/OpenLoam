package wtf.loam.mod.event;

import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;

/** Posted first, on the main thread, when a packet was received from the server; cancelling drops it. */
public final class PreReceivePacketEvent extends CancellableEvent {
    private final NetHandlerPlayClient netHandler;
    private final Packet<?> packet;

    public PreReceivePacketEvent(NetHandlerPlayClient netHandler, Packet<?> packet) {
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
}
