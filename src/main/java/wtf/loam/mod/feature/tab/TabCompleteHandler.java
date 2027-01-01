package wtf.loam.mod.feature.tab;

import java.util.ArrayList;
import java.util.HashSet;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.SequencesKt;
import net.hypixel.data.type.GameType;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S3APacketTabComplete;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.util.AccessorUtil;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** Limits the name completions in a replay to the players who are in it. */
public final class TabCompleteHandler {
    public static final TabCompleteHandler INSTANCE = new TabCompleteHandler();

    private TabCompleteHandler() {
    }

    @Subscribe
    public final void onReceivePacket(ReceivePacketEvent e) {
        Packet packet = e.getPacket();
        S3APacketTabComplete tabCompletePacket = packet instanceof S3APacketTabComplete ? (S3APacketTabComplete)packet : null;
        if (tabCompletePacket != null) {
            if (LoamMod.INSTANCE.getGameDetector().isPlaying(GameType.REPLAY) && LoamMod.INSTANCE.getConfig().isFixReplayAutoComplete()) {
                NetHandlerPlayClient netHandler = Utils.getMinecraft().getNetHandler();
                if (netHandler == null) {
                    return;
                }

                WorldClient world = Utils.getMinecraft().theWorld;
                if (world == null) {
                    return;
                }

                Scoreboard scoreboard = world.getScoreboard();
                if (scoreboard == null) {
                    return;
                }

                GuiScreen currentScreen = Utils.getMinecraft().currentScreen;
                GuiChat guiChat = currentScreen instanceof GuiChat ? (GuiChat)currentScreen : null;
                if (guiChat == null) {
                    return;
                }

                Object inputField;
                try {
                    inputField = AccessorUtil.INSTANCE.getInputField().get(guiChat);
                } catch (Throwable throwable) {
                    inputField = ResultKt.createFailure(throwable);
                }

                if (KotlinCompat.exceptionOrNull(inputField) != null) {
                    return;
                }

                Object waitingOnAutocomplete;
                try {
                    waitingOnAutocomplete = AccessorUtil.INSTANCE.getWaitingOnAutocomplete().get(guiChat);
                } catch (Throwable throwable) {
                    waitingOnAutocomplete = ResultKt.createFailure(throwable);
                }

                if (KotlinCompat.exceptionOrNull(waitingOnAutocomplete) != null) {
                    return;
                }

                if (!((Boolean)waitingOnAutocomplete) || ((GuiTextField)inputField).getText().length() > 0) {
                    return;
                }

                HashSet<String> knownNames = SequencesKt.toHashSet(
                    SequencesKt.map(
                        SequencesKt.filter(
                            CollectionsKt.asSequence(netHandler.getPlayerInfoMap()),
                            playerInfo -> !Intrinsics.areEqual(playerInfo.getGameProfile().getId(), Utils.getOwnUuid())
                        ),
                        playerInfo -> {
                            ScorePlayerTeam team = scoreboard.getPlayersTeam(playerInfo.getGameProfile().getName());
                            StringBuilder builder = new StringBuilder().append(playerInfo.getGameProfile().getName());
                            if (team != null) {
                                String suffix = team.getColorSuffix();
                                if (suffix != null) {
                                    return Utils.stripColors(builder.append(suffix).toString());
                                }
                            }

                            return Utils.stripColors(builder.append("").toString());
                        }
                    )
                );
                String[] completions = tabCompletePacket.func_149630_c();
                ArrayList<String> matches = new ArrayList<>();

                for (String completion : completions) {
                    if (knownNames.contains(completion)) {
                        matches.add(completion);
                    }
                }

                e.setPacket(new S3APacketTabComplete(matches.toArray(new String[0])));
            }
        }
    }
}
