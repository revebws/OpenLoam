package wtf.loam.mod.feature;

import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.network.play.server.S45PacketTitle.Type;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.util.Utils;

/** Reminds you in chat to buy a new trap after yours was triggered in Bedwars. */
public final class TrapNotifier {
    private int ticksUntilReminder;
    private boolean bedDestroyed;

    @Subscribe
    public final void onChatPacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S02PacketChat && Utils.isChatMessage((S02PacketChat)e.getPacket())) {
            String message = Utils.getPlainText(((S02PacketChat)e.getPacket()).getChatComponent());
            if (StringsKt.contains(message, "purchased", false) && StringsKt.endsWith(message, " Trap", false)) {
                this.ticksUntilReminder = 0;
            }

            if (Intrinsics.areEqual(message, "You have been eliminated!")) {
                this.ticksUntilReminder = 0;
            }
        }
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (this.ticksUntilReminder > 0) {
            this.ticksUntilReminder--;
            if (this.ticksUntilReminder == 0 && LoamMod.INSTANCE.getConfig().isMissingTrapReminder()) {
                Utils.printMessage("REMINDER: You do not have a trap");
            }
        }
    }

    @Subscribe
    public final void onTitlePacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S45PacketTitle && ((S45PacketTitle)e.getPacket()).getType() == Type.TITLE && LoamMod.INSTANCE.getGameDetector().isGameStarted()) {
            String title = Utils.getPlainText(((S45PacketTitle)e.getPacket()).getMessage());
            if (Intrinsics.areEqual(title, "TRAP TRIGGERED!")) {
                if (!this.bedDestroyed) {
                    this.ticksUntilReminder = 600; // 30 seconds
                }
            } else if (Intrinsics.areEqual(title, "BED DESTROYED!")) {
                this.bedDestroyed = true;
                this.ticksUntilReminder = 0;
            }
        }
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent e) {
        this.ticksUntilReminder = 0;
        this.bedDestroyed = false;
    }
}
