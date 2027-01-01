package wtf.loam.mod.feature;

import com.mojang.authlib.GameProfile;
import java.util.WeakHashMap;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.util.EnumChatFormatting;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.feature.anticheat.CheatTracker;
import wtf.loam.mod.feature.anticheat.ScaffoldCheck;
import wtf.loam.mod.util.ChatBuilder;
import wtf.loam.mod.util.SoundPlayer;
import wtf.loam.mod.util.Utils;

/** Watches the other players of a game and announces in the chat those who fail a cheat check. */
public final class AntiCheatAlerts {
    private final WeakHashMap<EntityPlayer, CheatTracker> trackers = new WeakHashMap<>();

    @Subscribe
    public final void onTick(TickEvent e) {
        if (Utils.getMinecraft().thePlayer != null && Utils.getMinecraft().theWorld != null && LoamMod.INSTANCE.getGameDetector().isInGameOrReplay()) {
            for (EntityPlayer player : Utils.getMinecraft().theWorld.playerEntities) {
                if (player != null && !Intrinsics.areEqual(player, Utils.getMinecraft().thePlayer)) {
                    CheatTracker tracker = this.trackers.computeIfAbsent(player, key -> new CheatTracker());
                    tracker.update(player);
                    if (tracker.failsAutoBlock()) {
                        this.reportCheat(player, CheatType.AUTO_BLOCK);
                        tracker.blockHitCheck.reset();
                        tracker.autoBlockReported = true;
                        LoamMod.INSTANCE.getPlayerRegistry().flagAutoblock(player.getGameProfile().getName());
                    }

                    if (tracker.failsNoSlow()) {
                        this.reportCheat(player, CheatType.NO_SLOW);
                        tracker.noSlowCheck.reset();
                    }

                    if (tracker.failsLegitScaffold()) {
                        this.reportCheat(player, CheatType.LEGIT_SCAFFOLD);
                        tracker.legitScaffoldCheck.reset();
                    }

                    if (tracker.failsScaffoldA()) {
                        this.reportCheat(player, CheatType.SCAFFOLD_A);
                        tracker.towerCheck.reset(tracker);
                    }

                    if (tracker.failsScaffoldB()) {
                        this.reportCheat(player, CheatType.SCAFFOLD_B);
                        tracker.scaffoldCheck.reset();
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent e) {
        this.trackers.clear();
    }

    @Subscribe
    public final void onPreReceivePacket(PreReceivePacketEvent event) {
        if (event.getPacket() instanceof S02PacketChat && Utils.isChatMessage((S02PacketChat)event.getPacket())) {
            if (Intrinsics.areEqual(Utils.getPlainText(((S02PacketChat)event.getPacket()).getChatComponent()), "The game starts in 1 second!")) {
                ScaffoldCheck.setGameStartTime(System.currentTimeMillis());
            }
        }
    }

    private final void reportCheat(EntityPlayer player, CheatType cheatType) {
        if (!Utils.isTeammate(player.getName())) {
            GameProfile gameProfile = player.getGameProfile();
            if (gameProfile != null) {
                String playerName = EnumChatFormatting.getTextWithoutFormattingCodes(gameProfile.getName());
                Utils.printChat(message -> {
                    ChatBuilder.textWithDefaults(message, player.getDisplayName().getFormattedText(), null, null, 6, null);
                    ChatBuilder.textWithDefaults(message, " flags for ", EnumChatFormatting.WHITE, null, 4, null);
                    ChatBuilder.textWithDefaults(message, cheatType.getDisplayName(), EnumChatFormatting.AQUA, null, 4, null);
                    message.space();
                    message.text("[WDR]", EnumChatFormatting.DARK_RED, button -> {
                        button.setBold(true);
                        button.hover("Click to report to Hypixel", EnumChatFormatting.RED);
                        button.runCommand("/loam fastreport " + playerName);
                        return Unit.INSTANCE;
                    });
                    return Unit.INSTANCE;
                });
                if (LoamMod.INSTANCE.getConfig().isAnticheatFlagPlaySound()) {
                    SoundPlayer.playWithDefaults(SoundPlayer.INSTANCE, LoamMod.INSTANCE.getConfig().getAnticheatFlagSound(), 0.0F, 0.0F, 6, null);
                }
            }
        }
    }
}
