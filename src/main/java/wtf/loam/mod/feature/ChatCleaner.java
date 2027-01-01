package wtf.loam.mod.feature;

import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.hypixel.data.type.GameType;
import net.minecraft.network.play.server.S02PacketChat;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.util.ChatFilter;
import wtf.loam.mod.util.Utils;

/** Hides useless chat messages, mostly those of Bed Wars. */
public final class ChatCleaner {
    public static final ChatCleaner INSTANCE = new ChatCleaner();
    private static ChatFilter slumberFilter;

    private ChatCleaner() {
    }

    public final ChatFilter getSlumberFilter() {
        return slumberFilter;
    }

    public final void setSlumberFilter(ChatFilter newFilter) {
        slumberFilter = newFilter;
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (!LoamMod.INSTANCE.getGameDetector().isPlaying(GameType.BEDWARS) || !LoamMod.INSTANCE.getConfig().isCleanChat()) {
            slumberFilter = null;
        } else if (slumberFilter == null) {
            slumberFilter = SlumberFilters.createSlumberItemsFilter();
        }
    }

    @Subscribe(priority = -1000)
    public final void onPreReceivePacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S02PacketChat && Utils.isChatMessage((S02PacketChat)e.getPacket())) {
            Lazy<String> message = LazyKt.lazy(LazyThreadSafetyMode.NONE, () -> Utils.getPlainText(((S02PacketChat)e.getPacket()).getChatComponent()));
            if (slumberFilter != null && slumberFilter.shouldHide(((S02PacketChat)e.getPacket()).getChatComponent(), getMessage(message))) {
                e.setCancelled(true);
            } else if (LoamMod.INSTANCE.getGameDetector().isPlaying(GameType.BEDWARS)
                && LoamMod.INSTANCE.getConfig().isCleanChat()
                && (
                    StringsKt.startsWith(getMessage(message), "+", false) && StringsKt.contains(getMessage(message), "tokens!", false)
                        || StringsKt.startsWith(getMessage(message), "+", false) && StringsKt.contains(getMessage(message), "Slumber Tickets!", false)
                        || StringsKt.startsWith(getMessage(message), "+", false) && StringsKt.contains(getMessage(message), "Bed Wars XP!", false)
                        || StringsKt.startsWith(getMessage(message), "+", false) && StringsKt.contains(getMessage(message), "Bed Wars XP", false)
                        || StringsKt.startsWith(getMessage(message), "You purchased ", false)
                        || Intrinsics.areEqual(getMessage(message), "You cannot carry any more Comfy Pillows!")
                        || StringsKt.contains(getMessage(message), "Slumber Tickets! (", false)
                        || StringsKt.startsWith(getMessage(message), "You died while carrying", false)
                            && StringsKt.contains(getMessage(message), "Comfy Pillows!", false)
                )) {
                e.setCancelled(true);
            } else if (LoamMod.INSTANCE.getGameDetector().isOnHypixel()
                && LoamMod.INSTANCE.getConfig().isCleanChat()
                && (
                    Intrinsics.areEqual(getMessage(message), "This command is not available on this server!")
                        || StringsKt.startsWith(getMessage(message), "You already tipped everyone that has boosters active", false)
                        || StringsKt.startsWith(getMessage(message), "Cross-teaming is not allowed!", false)
                        || Intrinsics.areEqual(getMessage(message), "You will respawn in 5 seconds!")
                        || Intrinsics.areEqual(getMessage(message), "You will respawn in 4 seconds!")
                        || Intrinsics.areEqual(getMessage(message), "You will respawn in 3 seconds!")
                        || Intrinsics.areEqual(getMessage(message), "You will respawn in 2 seconds!")
                        || Intrinsics.areEqual(getMessage(message), "You will respawn in 1 seconds!")
                        || Intrinsics.areEqual(getMessage(message), "Woah there, slow down!")
                        || StringsKt.startsWith(getMessage(message), "Teaming is not allowed", false)
                )) {
                e.setCancelled(true);
            }
        }
    }

    private static final String getMessage(Lazy<String> lazy) {
        return lazy.getValue();
    }
}
