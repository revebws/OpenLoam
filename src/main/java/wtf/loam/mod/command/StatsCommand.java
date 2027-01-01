package wtf.loam.mod.command;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import kotlin.KotlinNothingValueException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;
import net.hypixel.data.type.GameType;
import net.hypixel.data.type.ServerType;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.API;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.api.HypixelDataFetcher;
import wtf.loam.mod.api.PlayerCache;
import wtf.loam.mod.config.ColorConfig;
import wtf.loam.mod.config.ConfigExtensions;
import wtf.loam.mod.feature.overlay.StatColors;
import wtf.loam.mod.util.BedwarsPrestige;
import wtf.loam.mod.util.ChatBuilder;
import wtf.loam.mod.util.ChatBuilders;
import wtf.loam.mod.util.LoamException;
import wtf.loam.mod.util.NumberUtil;
import wtf.loam.mod.util.Utils;

/** /loam stats: prints the Hypixel statistics of a player for a game mode, by default the one being played. */
public final class StatsCommand extends SubCommand {
    public static final StatsCommand INSTANCE = new StatsCommand();

    private StatsCommand() {
        super("stats", "ls", "<player> <gameMode?>", false, "Shows a player's Hypixel stats");
    }

    @Override
    public CommandResult execute(List<String> args) {
        String playerName = CollectionsKt.firstOrNull(args);
        if (playerName == null) {
            return CommandResult.WRONG_USAGE;
        }

        ServerType requestedType = null;
        for (GameType gameType : GameTypeEntries.enumEntries) {
            if (StringsKt.equals(gameType.getDatabaseName(), CollectionsKt.getOrNull(args, 1), true)) {
                requestedType = gameType;
                break;
            }
        }

        ServerType serverType;
        if (requestedType != null) {
            serverType = requestedType;
        } else {
            serverType = LoamMod.INSTANCE.getGameDetector().getServerType();
            if (serverType == null) {
                return CommandResult.WRONG_USAGE;
            }
        }

        CompletableFuture<Pair<String, UUID>> playerLookup = Utils.supplyAsync(LoamMod.INSTANCE, () -> {
            Pair<String, UUID> player = API.INSTANCE.fetchUuid(playerName);
            if (player == null) {
                Utils.fail("Could not find a player with the name \"" + playerName + '"');
                throw new KotlinNothingValueException();
            } else {
                return player;
            }
        });
        Function1<Pair<String, UUID>, CompletionStage<IChatComponent>> fetchStats = player -> {
            Function1<HypixelData, IChatComponent> buildMessage = hypixelData -> {
                IChatComponent component = INSTANCE.buildStatsMessage(player.getFirst(), hypixelData, serverType);
                if (component == null) {
                    Utils.fail("Invalid game mode: " + serverType + ". Expected one of: " + GameType.BEDWARS + ", " + GameType.SKYWARS + ", " + GameType.DUELS);
                    throw new KotlinNothingValueException();
                } else {
                    return component;
                }
            };
            return PlayerCache.INSTANCE.get(player.getSecond(), HypixelDataFetcher.INSTANCE).thenApply(data -> buildMessage.invoke(data));
        };
        CompletableFuture<IChatComponent> message = ((CompletableFuture)playerLookup).thenCompose(player -> fetchStats.invoke((Pair<String, UUID>)player)).exceptionally(throwable -> {
            Throwable error = (Throwable)throwable;
            Throwable cause = error.getCause();
            Throwable reason = cause == null ? error : cause;
            String msg = reason instanceof LoamException ? ((LoamException)reason).getMsg() : "Error: " + reason.getMessage();

            return ChatBuilders.buildChat(chat -> {
                ChatBuilder.textWithDefaults(chat, msg, null, null, 6, null);
                return Unit.INSTANCE;
            });
        });
        Utils.thenAcceptOnMainThread(message, component -> {
            Utils.printComponent(component);
            return Unit.INSTANCE;
        });
        return CommandResult.OK;
    }

    /** Returns null when the game mode has no statistics here. */
    public final IChatComponent buildStatsMessage(String name, HypixelData data, ServerType serverType) {
        if (serverType == GameType.BEDWARS) {
            return this.buildBedwarsStats(name, data);
        } else if (serverType == GameType.SKYWARS) {
            return this.buildSkywarsStats(name, data);
        } else {
            return serverType == GameType.DUELS ? this.buildDuelsStats(name, data) : null;
        }
    }

    private final void appendPlayerName(ChatBuilder chat, String beforeRank, String afterRank, HypixelData data) {
        ChatBuilder.textWithDefaults(chat, beforeRank + data.getRankPrefix() + afterRank, null, null, 6, null);
    }

    private final void appendColoredStat(ChatBuilder chat, String label, double value, ColorConfig colorConfig) {
        ChatBuilder.textWithDefaults(chat, "  " + label + ' ', EnumChatFormatting.GRAY, null, 4, null);
        ChatBuilder.textWithDefaults(chat, NumberUtil.format(value), NumberUtil.nearestChatColor(ConfigExtensions.getColorFor(colorConfig, value)), null, 4, null);
    }

    private final void appendHoverTitle(ChatBuilder chat, String player, String gameMode) {
        ChatBuilder.textWithDefaults(chat, player, null, null, 6, null);
        ChatBuilder.textWithDefaults(chat, "  " + gameMode, EnumChatFormatting.GRAY, null, 4, null);
        chat.newLine();
    }

    private final void appendHoverStat(ChatBuilder chat, String label, int value) {
        chat.newLine();
        ChatBuilder.textWithDefaults(chat, label + ": ", EnumChatFormatting.GRAY, null, 4, null);
        ChatBuilder.textWithDefaults(chat, NumberUtil.format(value), EnumChatFormatting.WHITE, null, 4, null);
    }

    private final IChatComponent buildBedwarsStats(String name, HypixelData data) {
        return ChatBuilders.buildChat(
            chat -> {
                JsonElement element = data.getByPath("stats.Bedwars.winstreak");
                JsonPrimitive primitive = element instanceof JsonPrimitive ? (JsonPrimitive)element : null;
                Integer winstreak = primitive != null ? JsonElementKt.getIntOrNull(primitive) : null;
                INSTANCE.appendPlayerName(chat, BedwarsPrestige.Companion.format(data) + ' ', name, data);
                chat.hover(hover -> {
                    INSTANCE.appendHoverTitle(hover, data.getRankPrefix() + name, "Bed Wars");
                    INSTANCE.appendHoverStat(hover, "Final Kills", data.getFinalKills());
                    INSTANCE.appendHoverStat(hover, "Final Deaths", data.getFinalDeaths());
                    INSTANCE.appendHoverStat(hover, "Wins", data.getBedwarsWins());
                    INSTANCE.appendHoverStat(hover, "Losses", data.getBedwarsLosses());
                    INSTANCE.appendHoverStat(hover, "Beds Broken", data.getBedsBroken());
                    INSTANCE.appendHoverStat(hover, "Beds Lost", data.getBedsLost());
                    if (winstreak != null) {
                        INSTANCE.appendHoverStat(hover, "Winstreak", winstreak);
                    }

                    return Unit.INSTANCE;
                });
                INSTANCE.appendColoredStat(
                    chat, "F/D", NumberUtil.ratio(data.getFinalKills(), data.getFinalDeaths()), StatColors.INSTANCE.getKillDeathRatioColors()
                );
                INSTANCE.appendColoredStat(
                    chat, "W/L", NumberUtil.ratio(data.getBedwarsWins(), data.getBedwarsLosses()), StatColors.INSTANCE.getWinLossRatioColors()
                );
                INSTANCE.appendColoredStat(
                    chat, "BB/L", NumberUtil.ratio(data.getBedsBroken(), data.getBedsLost()), StatColors.INSTANCE.getBedRatioColors()
                );
                if (winstreak != null) {
                    INSTANCE.appendColoredStat(chat, "WS", winstreak, StatColors.INSTANCE.getWinstreakColors());
                }

                return Unit.INSTANCE;
            }
        );
    }

    private final IChatComponent buildSkywarsStats(String name, HypixelData data) {
        return ChatBuilders.buildChat(
            chat -> {
                INSTANCE.appendPlayerName(chat, data.getFormattedSkywarsLevel() + ' ', name, data);
                chat.hover(hover -> {
                    INSTANCE.appendHoverTitle(hover, data.getRankPrefix() + name, "SkyWars");
                    INSTANCE.appendHoverStat(hover, "Kills", data.getSkywarsKills());
                    INSTANCE.appendHoverStat(hover, "Deaths", data.getSkywarsDeaths());
                    INSTANCE.appendHoverStat(hover, "Wins", data.getSkywarsWins());
                    INSTANCE.appendHoverStat(hover, "Losses", data.getSkywarsLosses());
                    INSTANCE.appendHoverStat(hover, "Winstreak", data.getSkywarsWinstreak());
                    return Unit.INSTANCE;
                });
                INSTANCE.appendColoredStat(
                    chat, "K/D", NumberUtil.ratio(data.getSkywarsKills(), data.getSkywarsDeaths()), StatColors.INSTANCE.getKillDeathRatioColors()
                );
                INSTANCE.appendColoredStat(
                    chat, "W/L", NumberUtil.ratio(data.getSkywarsWins(), data.getSkywarsLosses()), StatColors.INSTANCE.getWinLossRatioColors()
                );
                INSTANCE.appendColoredStat(chat, "WS", data.getSkywarsWinstreak(), StatColors.INSTANCE.getWinstreakColors());
                return Unit.INSTANCE;
            }
        );
    }

    private final IChatComponent buildDuelsStats(String name, HypixelData data) {
        return ChatBuilders.buildChat(chat -> {
            INSTANCE.appendPlayerName(chat, "", name, data);
            chat.hover(hover -> {
                INSTANCE.appendHoverTitle(hover, data.getRankPrefix() + name, "Duels");
                INSTANCE.appendHoverStat(hover, "Kills", data.getDuelsKills());
                INSTANCE.appendHoverStat(hover, "Deaths", data.getDuelsDeaths());
                INSTANCE.appendHoverStat(hover, "Wins", data.getDuelsWins());
                INSTANCE.appendHoverStat(hover, "Losses", data.getDuelsLosses());
                INSTANCE.appendHoverStat(hover, "Winstreak", data.getDuelsWinstreak());
                return Unit.INSTANCE;
            });
            INSTANCE.appendColoredStat(chat, "K/D", NumberUtil.ratio(data.getDuelsKills(), data.getDuelsDeaths()), StatColors.INSTANCE.getKillDeathRatioColors());
            INSTANCE.appendColoredStat(chat, "W/L", NumberUtil.ratio(data.getDuelsWins(), data.getDuelsLosses()), StatColors.INSTANCE.getWinLossRatioColors());
            INSTANCE.appendColoredStat(chat, "WS", data.getDuelsWinstreak(), StatColors.INSTANCE.getWinstreakColors());
            return Unit.INSTANCE;
        });
    }
}
