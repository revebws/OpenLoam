package wtf.loam.mod.util;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.BiConsumer;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.hypixel.data.type.GameType;
import net.hypixel.data.type.ServerType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.Session;
import wtf.loam.mod.LoamMod;

/** Minecraft, chat and future helpers used everywhere in the mod. */
public final class Utils {
    public static final EnumChatFormatting getPrimaryColor() {
        return LoamMod.INSTANCE.getConfig().getPrimaryColor();
    }

    public static final EnumChatFormatting getAccentColor() {
        return LoamMod.INSTANCE.getConfig().getAccentColor();
    }

    public static final String getChatPrefix() {
        return "" + getPrimaryColor() + '[' + getAccentColor() + "Loam" + getPrimaryColor() + "] ";
    }

    public static final void printMessage(String message) {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player != null) {
            player.addChatMessage(new ChatComponentText(getChatPrefix() + StringsKt.replace(message, "\n", '\n' + getChatPrefix(), false)));
        }
    }

    public static final void printComponent(IChatComponent component) {
        EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
        if (player != null) {
            player.addChatMessage(ChatBuilders.buildChat(chat -> {
                ChatBuilder.primaryWithDefaults(chat, "[", null, 2, null);
                ChatBuilder.accentWithDefaults(chat, "Loam", null, 2, null);
                ChatBuilder.primaryWithDefaults(chat, "] ", null, 2, null);
                chat.append(component);
                return Unit.INSTANCE;
            }));
        }
    }

    public static final void printChat(Function1<ChatBuilder, Unit> block) {
        printComponent(ChatBuilders.buildChat(block));
    }

    /** Names of the players in the tab list, without NPCs and the player himself. */
    public static final List<String> getTabPlayerNames() {
        NetHandlerPlayClient netHandler = getMinecraft().getNetHandler();
        if (netHandler != null) {
            Collection<NetworkPlayerInfo> playerInfoMap = netHandler.getPlayerInfoMap();
            if (playerInfoMap != null) {
                EntityPlayerSP player = getMinecraft().thePlayer;
                if (player == null) {
                    return CollectionsKt.emptyList();
                }

                List<NetworkPlayerInfo> otherPlayers = new ArrayList<>();

                for (NetworkPlayerInfo info : playerInfoMap) {
                    if (info.getGameProfile() != null
                        && !isNpc(info)
                        && !Intrinsics.areEqual(info.getGameProfile(), player.getGameProfile())) {
                        otherPlayers.add(info);
                    }
                }

                List<String> names = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(otherPlayers, 10));

                for (NetworkPlayerInfo info : otherPlayers) {
                    names.add(stripColors(info.getGameProfile().getName()));
                }

                return names;
            }
        }

        return CollectionsKt.emptyList();
    }

    public static final String getPlainText(IChatComponent receiver) {
        return stripColors(receiver.getUnformattedText());
    }

    public static final void showTitle(String title, String subtitle, int stay, int fadeIn, int fadeOut) {
        GuiIngame ingameGUI = getMinecraft().ingameGUI;
        if (ingameGUI != null) {
            ingameGUI.displayTitle(title, subtitle, fadeIn, stay, fadeOut);
        }
    }

    public static void showTitleWithDefaults(String title, String subtitle, int stay, int fadeIn, int fadeOut, int mask, Object marker) {
        if ((mask & 4) != 0) {
            stay = 100;
        }

        if ((mask & 8) != 0) {
            fadeIn = 0;
        }

        if ((mask & 16) != 0) {
            fadeOut = 0;
        }

        showTitle(title, subtitle, stay, fadeIn, fadeOut);
    }

    /** Types 0 and 1 are chat and system messages, 2 is the action bar. */
    public static final boolean isChatMessage(S02PacketChat receiver) {
        return receiver.getType() == 1 || receiver.getType() == 0;
    }

    public static final Minecraft getMinecraft() {
        return Minecraft.getMinecraft();
    }

    public static final <T> CompletableFuture<Void> thenAcceptOnMainThread(CompletableFuture<T> receiver, Function1<T, Unit> c) {
        Minecraft minecraft = getMinecraft();
        return receiver.thenAcceptAsync(value -> c.invoke(value), runnable -> minecraft.addScheduledTask(runnable));
    }

    public static final <T> CompletableFuture<T> whenCompleteOnMainThread(CompletableFuture<T> receiver, Function1<Object, Unit> c) {
        Function2<Object, Throwable, Unit> action = new Function2<Object, Throwable, Unit>() {
            public final Unit invoke(Object value, Throwable throwable) {
                if (throwable != null) {
                    c.invoke(ResultKt.createFailure(Utils.unwrapCompletionException(throwable)));
                } else {
                    c.invoke(value);
                }

                return Unit.INSTANCE;
            }
        };
        BiConsumer biConsumer = new FunctionBiConsumer(action);
        return receiver.whenCompleteAsync(biConsumer, new MinecraftExecutor(getMinecraft()));
    }

    public static final <T> CompletableFuture<T> logErrors(CompletableFuture<T> receiver) {
        Function2<Object, Throwable, Unit> printError = (value, throwable) -> {
            if (throwable != null) {
                throwable.printStackTrace();
            }

            return Unit.INSTANCE;
        };
        return receiver.whenComplete((value, throwable) -> printError.invoke(value, throwable));
    }

    public static final <T> CompletableFuture<T> supplyAsync(LoamMod receiver, Function0<T> f) {
        return CompletableFuture.supplyAsync(() -> f.invoke(), receiver.getExecutorService());
    }

    public static final <T> T produceIf(boolean condition, Function0<T> producer) {
        return condition ? producer.invoke() : null;
    }

    /** Players have a UUID of version 4, or 1 if they are nicked; any other version is an NPC. */
    public static final boolean isNpc(NetworkPlayerInfo receiver) {
        return !ArraysKt.contains(new Integer[]{1, 4}, Integer.valueOf(receiver.getGameProfile().getId().version()));
    }

    /** Hypixel gives nicked players a UUID of version 1. */
    public static final boolean isNicked(NetworkPlayerInfo receiver) {
        return receiver.getGameProfile().getId().version() == 1;
    }

    public static final String getSidebarObjectiveName() {
        WorldClient world = getMinecraft().theWorld;
        if (world != null) {
            Scoreboard scoreboard = world.getScoreboard();
            if (scoreboard != null) {
                ScoreObjective objectiveInDisplaySlot = scoreboard.getObjectiveInDisplaySlot(1);
                if (objectiveInDisplaySlot != null) {
                    return objectiveInDisplaySlot.getName();
                }
            }
        }

        return null;
    }

    public static final UUID getOwnUuid() {
        Session session = getMinecraft().getSession();
        if (session != null) {
            GameProfile profile = session.getProfile();
            if (profile != null) {
                return profile.getId();
            }
        }

        return null;
    }

    public static final String stripColors(String receiver) {
        return EnumChatFormatting.getTextWithoutFormattingCodes(receiver);
    }

    public static final Collection<NetworkPlayerInfo> getTabPlayers(Minecraft receiver) {
        NetHandlerPlayClient netHandler = receiver.getNetHandler();
        if (netHandler != null) {
            Collection<NetworkPlayerInfo> playerInfoMap = netHandler.getPlayerInfoMap();
            if (playerInfoMap != null) {
                return playerInfoMap;
            }
        }

        return CollectionsKt.emptyList();
    }

    public static final Sequence<NetworkPlayerInfo> withoutNpcs(Collection<NetworkPlayerInfo> receiver) {
        return SequencesKt.filterNot(CollectionsKt.asSequence(receiver), it -> isNpc(it));
    }

    public static final Void fail(String msg) {
        throw new LoamException(msg);
    }

    public static final <T> CompletableFuture<T> failedFuture(Throwable e) {
        CompletableFuture<T> future = new CompletableFuture<>();
        future.completeExceptionally(e);
        return future;
    }

    public static final boolean isTeammate(String name) {
        if (!LoamMod.INSTANCE.getGameDetector().isInGame()) {
            return false;
        }

        ServerType serverType = LoamMod.INSTANCE.getGameDetector().getServerType();
        if (serverType != GameType.SKYWARS && serverType != GameType.DUELS && serverType != GameType.BEDWARS) {
            return false;
        }

        EntityPlayerSP player = getMinecraft().thePlayer;
        if (player == null) {
            return false;
        }

        WorldClient world = getMinecraft().theWorld;
        if (world != null) {
            Scoreboard scoreboard = world.getScoreboard();
            if (scoreboard != null) {
                ScorePlayerTeam ownTeam = scoreboard.getPlayersTeam(player.getName());
                if (ownTeam == null) {
                    return false;
                }

                ScorePlayerTeam otherTeam = scoreboard.getPlayersTeam(name);
                if (otherTeam == null) {
                    return false;
                }


                return ownTeam.getColorPrefix() != null && Intrinsics.areEqual(ownTeam.getColorPrefix(), otherTeam.getColorPrefix());
            }
        }

        return false;
    }

    public static final <K, V> boolean putIfAbsent(Map<K, V> receiver, K key, Function0<V> value) {
        final BooleanRef added = new BooleanRef();
        Function1 mappingFunction = new Function1() {
            @Override
            public final Object invoke(Object missingKey) {
                added.element = true;
                return value.invoke();
            }
        };
        receiver.computeIfAbsent(key, new KotlinFunctionAdapter(mappingFunction));
        return added.element;
    }

    public static final Throwable unwrapCompletionException(Throwable receiver) {
        CompletionException completionException = receiver instanceof CompletionException ? (CompletionException)receiver : null;
        if (completionException != null) {
            Throwable cause = completionException.getCause();
            if (cause != null) {
                return cause;
            }
        }

        return receiver;
    }
}
