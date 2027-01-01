package wtf.loam.mod.feature.tab;

import java.util.HashSet;
import java.util.Locale;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.SequencesKt;
import net.hypixel.data.type.GameType;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.ChatComponentText;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.util.Utils;

/** Answers the /who that replays do not support with the players of the tab list. */
public final class AutoWho {
    public static final AutoWho INSTANCE = new AutoWho();

    private AutoWho() {
    }

    @Subscribe
    public final void onReceivePacket(ReceivePacketEvent e) {
        Packet packet = e.getPacket();
        S02PacketChat chatPacket = packet instanceof S02PacketChat ? (S02PacketChat)packet : null;
        if (chatPacket != null) {
            if (LoamMod.INSTANCE.getGameDetector().isPlaying(GameType.REPLAY) && LoamMod.INSTANCE.getConfig().isAddAutoWhoInReplay()) {
                if (!Intrinsics.areEqual(chatPacket.getChatComponent().getUnformattedText().toLowerCase(Locale.ROOT), "command not supported!")) {
                    return;
                }

                NetHandlerPlayClient netHandler = Utils.getMinecraft().getNetHandler();
                if (netHandler == null) {
                    return;
                }

                HashSet<String> playerNames = SequencesKt.toHashSet(
                    SequencesKt.map(
                        SequencesKt.filter(
                            CollectionsKt.asSequence(netHandler.getPlayerInfoMap()),
                            playerInfo -> !Intrinsics.areEqual(playerInfo.getGameProfile().getId(), Utils.getOwnUuid())
                        ),
                        playerInfo -> Utils.stripColors(playerInfo.getGameProfile().getName())
                    )
                );
                e.setCancelled(true);
                Utils.getMinecraft()
                    .thePlayer
                    .addChatMessage(new ChatComponentText("ONLINE: " + CollectionsKt.joinToString(playerNames, ", ", "", "", -1, "...", null)));
            }
        }
    }
}
