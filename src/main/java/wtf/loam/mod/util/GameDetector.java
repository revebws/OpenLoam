package wtf.loam.mod.util;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.text.StringsKt;
import net.hypixel.data.type.GameType;
import net.hypixel.data.type.ServerType;
import net.hypixel.modapi.HypixelModAPI;
import net.hypixel.modapi.packet.impl.clientbound.ClientboundPartyInfoPacket;
import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket;
import net.hypixel.modapi.packet.impl.serverbound.ServerboundPartyInfoPacket;
import net.hypixel.modapi.serializer.PacketSerializer;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.DisconnectEvent;
import wtf.loam.mod.event.GameStartEvent;
import wtf.loam.mod.event.LocationUpdateEvent;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;

/** Tracks where the player is on Hypixel, using the Hypixel Mod API. */
public final class GameDetector {
    private NetHandlerPlayClient netHandler = Utils.getMinecraft().getNetHandler();
    private ServerType serverType;
    private String lobbyName;
    private String mode;
    private boolean gameStarted;
    private boolean inParty;

    public GameDetector() {
        HypixelModAPI.getInstance().setPacketSender(hypixelPacket -> {
            NetHandlerPlayClient netHandler = this.netHandler;
            if (netHandler == null) {
                return false;
            }

            if (!netHandler.getNetworkManager().isChannelOpen()) {
                this.netHandler = null;
                return false;
            }

            PacketBuffer buffer = new PacketBuffer(Unpooled.buffer());
            hypixelPacket.write(new PacketSerializer(buffer));
            netHandler.addToSendQueue(new C17PacketCustomPayload(hypixelPacket.getIdentifier(), buffer));
            return true;
        });
        HypixelModAPI.getInstance().subscribeToEventPacket(ClientboundLocationPacket.class);
        HypixelModAPI.getInstance().createHandler(ClientboundLocationPacket.class, clientboundLocationPacket -> {
            this.gameStarted = false;
            this.serverType = OptionalsKt.getOrNull(clientboundLocationPacket.getServerType());
            this.lobbyName = OptionalsKt.getOrNull(clientboundLocationPacket.getLobbyName());
            this.mode = OptionalsKt.getOrNull(clientboundLocationPacket.getMode());
            LoamMod.INSTANCE.getEventBus().post(new LocationUpdateEvent());
        });
        HypixelModAPI.getInstance()
            .createHandler(ClientboundPartyInfoPacket.class, clientboundPartyInfoPacket -> this.inParty = clientboundPartyInfoPacket.isInParty());
    }

    public final ServerType getServerType() {
        return this.serverType;
    }

    public final String getLobbyName() {
        return this.lobbyName;
    }

    public final String getMode() {
        return this.mode;
    }

    public final boolean isGameStarted() {
        return this.gameStarted;
    }

    public final boolean isInParty() {
        return this.inParty;
    }

    public final boolean isOnHypixel() {
        return this.serverType != null;
    }

    public final void requestPartyInfo() {
        HypixelModAPI.getInstance().sendPacket(new ServerboundPartyInfoPacket());
    }

    public final boolean isInGame() {
        return this.serverType instanceof GameType && this.serverType != GameType.REPLAY && this.lobbyName == null;
    }

    public final boolean isInGameOrReplay() {
        return this.isInGame() || this.isPlaying(GameType.REPLAY);
    }

    public final boolean isPlaying(GameType game) {
        return this.serverType == game && this.lobbyName == null;
    }

    public final boolean isInLobby(GameType game) {
        return this.serverType == game && this.lobbyName != null;
    }

    @Subscribe
    public final void onDisconnect(DisconnectEvent e) {
        this.serverType = null;
        this.lobbyName = null;
        this.mode = null;
        this.gameStarted = false;
        this.inParty = false;
    }

    @Subscribe(priority = 1000)
    public final void onTick(TickEvent e) {
        if (Intrinsics.areEqual(Utils.getSidebarObjectiveName(), "BForeboard") && this.isPlaying(GameType.BEDWARS) && this.mode != null) {
            if (!StringsKt.startsWith(this.mode, "BEDWARS_EIGHT_", false)
                && !StringsKt.startsWith(this.mode, "BEDWARS_FOUR_", false)
                && !Intrinsics.areEqual(this.mode, "BEDWARS_TWO_ONE_DUELS")
                && !Intrinsics.areEqual(this.mode, "BEDWARS_TWO_ONE_DUELS_RUSH")) {
                return;
            }

            if (!this.gameStarted) {
                this.gameStarted = true;
                LoamMod.INSTANCE.getEventBus().post(new GameStartEvent());
            }
        }
    }

    @Subscribe
    public final void onPreReceivePacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S3FPacketCustomPayload) {
            ByteBuf byteBuf = ((S3FPacketCustomPayload)e.getPacket()).getBufferData().duplicate();
            byteBuf.resetReaderIndex();
            this.netHandler = e.getNetHandler();

            try {
                HypixelModAPI.getInstance().handle(((S3FPacketCustomPayload)e.getPacket()).getChannelName(), new PacketSerializer(byteBuf));
            } catch (Exception exception) {
                exception.printStackTrace();
            }
        }
    }
}
