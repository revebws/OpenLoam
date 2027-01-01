package wtf.loam.mod.feature;

import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.hypixel.data.type.GameType;
import net.hypixel.data.type.ServerType;
import net.minecraft.network.play.server.S02PacketChat;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.command.StatsCommand;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.util.Utils;

/** Shows the stats of a player who says the name of the user in the chat of a game. */
public final class MentionStats {
    public static final MentionStats INSTANCE = new MentionStats();

    private MentionStats() {
    }

    @Subscribe
    public final void onPreReceivePacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S02PacketChat && Utils.isChatMessage((S02PacketChat)e.getPacket())) {
            Lazy<String> message = LazyKt.lazy(LazyThreadSafetyMode.NONE, () -> Utils.getPlainText(((S02PacketChat)e.getPacket()).getChatComponent()));
            ServerType serverType = LoamMod.INSTANCE.getGameDetector().getServerType();
            List<String> gameTypes = CollectionsKt.listOf(GameType.BEDWARS.name(), GameType.SKYWARS.name(), GameType.DUELS.name());
            if (serverType instanceof GameType
                && gameTypes.contains(serverType.name())
                && StringsKt.contains(getMessage(message), Utils.getMinecraft().thePlayer.getName(), true)
                && !StringsKt.startsWith(getMessage(message), "ONLINE: ", false)) {
                Regex senderRegex = new Regex("^(?:\\[[^]]+]\\s*)*(\\w+):\\s*(.*)");
                MatchResult matchResult = senderRegex.find(getMessage(message), 0);
                if (matchResult == null) {
                    return;
                }

                String sender = matchResult.getGroupValues().get(1);
                if (StringsKt.contains(matchResult.getGroupValues().get(2), Utils.getMinecraft().thePlayer.getName(), true)) {
                    StatsCommand.INSTANCE.execute(CollectionsKt.listOf(sender));
                }
            }
        }
    }

    private static final String getMessage(Lazy<String> lazy) {
        return lazy.getValue();
    }
}
