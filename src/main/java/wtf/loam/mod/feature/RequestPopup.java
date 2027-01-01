package wtf.loam.mod.feature;

import kotlin.collections.ArrayDeque;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.EnumChatFormatting;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.KeyPressEvent;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.RenderOverlayEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.util.SoundPlayer;
import wtf.loam.mod.util.Utils;

/** Shows party invites, friend requests and duel requests as a popup answered with a key. */
public final class RequestPopup {
    public static final RequestPopup INSTANCE = new RequestPopup();
    private static final Regex partyInviteRegex = new Regex(
        "^(?:\\[[^\\]]+] )?(\\w{1,16}) has invited you to join (?:their|.*?(\\w{1,16})\\Ws) party!$", RegexOption.MULTILINE
    );
    private static final Regex friendRequestRegex = new Regex("^Friend request from (?:\\[[^\\]]+] )?(\\w{1,16})$", RegexOption.MULTILINE);
    private static final Regex duelRequestRegex = new Regex("^(?:\\[[^\\]]+] )?(\\w{1,16}) has invited you to (.+) Duels!$", RegexOption.MULTILINE);
    private static final ArrayDeque<PopupRequest> pendingRequests = new ArrayDeque<>();
    private static PopupRequest currentRequest;
    private static long shownSince;

    private RequestPopup() {
    }

    private final PopupRequest parseRequest(String message) {
        MatchResult partyMatch = partyInviteRegex.find(message, 0);
        if (partyMatch != null) {
            Destructured destructured = partyMatch.getDestructured();
            if (destructured != null) {
                String sender = destructured.getMatch().getGroupValues().get(1);
                String partyLeader = destructured.getMatch().getGroupValues().get(2);
                return new PopupRequest(
                    partyLeader.length() == 0 ? "Party invite from " + sender : sender + " wants you to join " + partyLeader + "'s party",
                    "/party accept " + sender,
                    null
                );
            }
        }

        MatchResult friendMatch = friendRequestRegex.find(message, 0);
        if (friendMatch != null) {
            Destructured destructured = friendMatch.getDestructured();
            if (destructured != null) {
                String sender = destructured.getMatch().getGroupValues().get(1);
                return new PopupRequest("Friend request from " + sender, "/friend accept " + sender, "/friend deny " + sender);
            }
        }

        MatchResult duelMatch = duelRequestRegex.find(message, 0);
        if (duelMatch != null) {
            Destructured destructured = duelMatch.getDestructured();
            if (destructured != null) {
                String sender = destructured.getMatch().getGroupValues().get(1);
                String duelMode = destructured.getMatch().getGroupValues().get(2);
                return new PopupRequest(duelMode + " Duel request from " + sender, "/duel accept " + sender, null);
            }
        }

        return null;
    }

    private final void drawCenteredText(String line, int y) {
        float x = (new ScaledResolution(Utils.getMinecraft()).getScaledWidth() - Utils.getMinecraft().fontRendererObj.getStringWidth(line)) / 2.0F;
        Utils.getMinecraft().fontRendererObj.drawStringWithShadow(line, x, y, 0xFFFAFAF9);
    }

    @Subscribe
    public final void onPreReceivePacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S02PacketChat && Utils.isChatMessage((S02PacketChat)e.getPacket()) && LoamMod.INSTANCE.getConfig().isRequestPopups()) {
            if (LoamMod.INSTANCE.getGameDetector().getLobbyName() != null) {
                PopupRequest request = this.parseRequest(Utils.getPlainText(((S02PacketChat)e.getPacket()).getChatComponent()));
                if (request != null) {
                    pendingRequests.add(request);
                    SoundPlayer.INSTANCE.play("note.pling", 1.0F, 2.0F);
                }
            }
        }
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (currentRequest == null || System.currentTimeMillis() - shownSince >= 10000L) {
            currentRequest = pendingRequests.removeFirstOrNull();
            shownSince = System.currentTimeMillis();
        }
    }

    @Subscribe
    public final void onKeyPress(KeyPressEvent e) {
        boolean acceptPressed = LoamMod.INSTANCE.getKeybindings().getPopupAcceptKey().isPressed();
        boolean denyPressed = LoamMod.INSTANCE.getKeybindings().getPopupDenyKey().isPressed();
        if (currentRequest != null) {
            PopupRequest request = currentRequest;
            String command;
            if (acceptPressed) {
                command = request.getAcceptCommand();
            } else {
                if (!denyPressed) {
                    return;
                }

                command = request.getDenyCommand();
            }

            if (command != null) {
                Utils.getMinecraft().thePlayer.sendChatMessage(command);
            }

            currentRequest = null;
        }
    }

    @Subscribe
    public final void onRenderOverlay(RenderOverlayEvent e) {
        if (currentRequest != null) {
            PopupRequest request = currentRequest;
            int width = Math.max(210, Utils.getMinecraft().fontRendererObj.getStringWidth(request.getTitle()) + 24);
            int left = new ScaledResolution(Utils.getMinecraft()).getScaledWidth() / 2 - width / 2;
            float timeLeft = RangesKt.coerceAtLeast(1.0F - (float)(System.currentTimeMillis() - shownSince) / 10000L, 0.0F);
            Gui.drawRect(left - 1, 49, left + width + 1, 91, 0xFF44403C);
            Gui.drawRect(left, 50, left + width, 90, 0xFF1C1917);
            Gui.drawRect(left, 88, left + (int)(width * timeLeft), 90, 0xFFD97706);
            String acceptKey = GameSettings.getKeyDisplayString(LoamMod.INSTANCE.getKeybindings().getPopupAcceptKey().getKeyCode());
            String denyKey = GameSettings.getKeyDisplayString(LoamMod.INSTANCE.getKeybindings().getPopupDenyKey().getKeyCode());
            String denyLabel = request.getDenyCommand() != null ? "Deny" : "Dismiss";
            this.drawCenteredText(request.getTitle(), 59);
            this.drawCenteredText("" + EnumChatFormatting.GREEN + '[' + acceptKey + "] Accept  " + EnumChatFormatting.RED + '[' + denyKey + "] " + denyLabel, 72);
        }
    }
}
