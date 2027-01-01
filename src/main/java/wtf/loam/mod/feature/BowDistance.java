package wtf.loam.mod.feature;

import java.util.Arrays;
import kotlin.Unit;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.BowReleaseEvent;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.util.ChatBuilder;
import wtf.loam.mod.util.ChatBuilders;
import wtf.loam.mod.util.Utils;

/** Appends the distance of the shot to the "<player> is on <n> HP!" message of a bow hit. */
public final class BowDistance {
    private Vec3 shotPosition;
    private final Regex hitMessageRegex = new Regex("^(\\w+) is on .* HP!$");

    public final Vec3 getShotPosition() {
        return this.shotPosition;
    }

    public final void setShotPosition(Vec3 position) {
        this.shotPosition = position;
    }

    public final Regex getHitMessageRegex() {
        return this.hitMessageRegex;
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent e) {
        this.shotPosition = null;
    }

    @Subscribe
    public final void onBowRelease(BowReleaseEvent e) {
        this.shotPosition = Utils.getMinecraft().thePlayer.getPositionVector();
    }

    @Subscribe
    public final void onPreReceivePacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S02PacketChat
            && Utils.isChatMessage((S02PacketChat)e.getPacket())
            && this.shotPosition != null
            && LoamMod.INSTANCE.getGameDetector().isOnHypixel()) {
            MatchResult matchResult = this.hitMessageRegex.matchEntire(Utils.getPlainText(((S02PacketChat)e.getPacket()).getChatComponent()));
            if (matchResult != null) {
                String targetName = matchResult.getGroupValues().get(1);
                EntityPlayer target = Utils.getMinecraft().theWorld.getPlayerEntityByName(targetName);
                if (target != null) {
                    double distance = target.getPositionVector().distanceTo(this.shotPosition);
                    e.setCancelled(true);
                    Utils.getMinecraft().thePlayer.addChatMessage(ChatBuilders.buildChat(chat -> {
                        chat.append(((S02PacketChat)e.getPacket()).getChatComponent());
                        Object[] formatArgs = new Object[]{distance};
                        ChatBuilder.textWithDefaults(chat, String.format(" (%.1f blocks)", Arrays.copyOf(formatArgs, formatArgs.length)), EnumChatFormatting.DARK_GRAY, null, 4, null);
                        return Unit.INSTANCE;
                    }));
                }
            }
        }
    }
}
