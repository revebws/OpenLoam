package wtf.loam.mod.feature;

import java.util.List;
import kotlin.ResultKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.util.AccessorUtil;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** Sends your kills and broken beds to the party chat at the end of a Bedwars game, read from the tab list footer. */
public final class PartyGameStats {
    public static final PartyGameStats INSTANCE = new PartyGameStats();
    private static final Regex KILLS = new Regex("(?<!Final )Kills: (\\d+)");
    private static final Regex FINAL_KILLS = new Regex("Final Kills: (\\d+)");
    private static final Regex BEDS_BROKEN = new Regex("Beds Broken: (\\d+)");
    private static int ticksUntilSend;

    private PartyGameStats() {
    }

    private final int parseCount(Regex pattern, String text) {
        MatchResult match = pattern.find(text, 0);
        List<String> groupValues = match != null ? match.getGroupValues() : null;
        String count = groupValues != null ? groupValues.get(1) : null;
        return count != null ? Integer.parseInt(count) : 0;
    }

    private final void sendStats() {
        if (!LoamMod.INSTANCE.getGameDetector().isInParty()) {
            return;
        }

        Object result;
        try {
            Object value = AccessorUtil.INSTANCE.getFooter().get(Utils.getMinecraft().ingameGUI.getTabList());
            result = value instanceof IChatComponent ? value : null;
        } catch (Throwable throwable) {
            result = ResultKt.createFailure(throwable);
        }

        IChatComponent footer = (IChatComponent)(KotlinCompat.isFailure(result) ? null : result);
        if (footer != null) {
            String footerText = Utils.getPlainText(footer);
            int kills = this.parseCount(KILLS, footerText);
            int finalKills = this.parseCount(FINAL_KILLS, footerText);
            int bedsBroken = this.parseCount(BEDS_BROKEN, footerText);
            if (kills + finalKills + bedsBroken != 0) {
                Utils.getMinecraft().thePlayer.sendChatMessage("/pc " + kills + " Kill(s), " + finalKills + " Final(s), " + bedsBroken + " Bed(s)");
            }
        }
    }

    @Subscribe
    public final void onChatPacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S02PacketChat
            && Utils.isChatMessage((S02PacketChat)e.getPacket())
            && LoamMod.INSTANCE.getConfig().isPartyGameStats()
            && LoamMod.INSTANCE.getGameDetector().isGameStarted()) {
            String message = StringsKt.trim(Utils.getPlainText(((S02PacketChat)e.getPacket()).getChatComponent())).toString();
            if (StringsKt.startsWith(message, "1st Killer - ", false)) {
                LoamMod.INSTANCE.getGameDetector().requestPartyInfo();
                // Leave 2 seconds for the party info to arrive
                ticksUntilSend = 40;
            }
        }
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (ticksUntilSend != 0) {
            ticksUntilSend--;
            if (ticksUntilSend == 0) {
                this.sendStats();
            }
        }
    }
}
