package wtf.loam.mod.feature;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.config.ColorConfig;
import wtf.loam.mod.config.ConfigExtensions;
import wtf.loam.mod.feature.overlay.StatColors;
import wtf.loam.mod.util.ChatBuilder;
import wtf.loam.mod.util.ChatBuilders;
import wtf.loam.mod.util.ClickableTextBuilder;
import wtf.loam.mod.util.DuelsTitles;
import wtf.loam.mod.util.NumberUtil;
import wtf.loam.mod.util.Utils;

/** Builds the chat line with the Duels stats of an opponent; hovering it compares them with those of the current mode. */
final class DuelsChatStats {
    public static final DuelsChatStats INSTANCE = new DuelsChatStats();

    private DuelsChatStats() {
    }

    public final IChatComponent buildStatsMessage(String name, HypixelData data, String mode) {
        return ChatBuilders.buildChat(
            chat -> {
                int duelsWins = data.getDuelsWins();
                int duelsLosses = data.getDuelsLosses();
                int duelsKills = data.getDuelsKills();
                int duelsDeaths = data.getDuelsDeaths();
                int duelsWinstreak = data.getDuelsWinstreak();
                int bestWinstreak = DuelsModes.getIntStat(data, "best_overall_winstreak");
                Integer gamesPlayed = DuelsModes.getIntStat(data, "games_played_duels");
                int games = gamesPlayed > 0 ? gamesPlayed : duelsWins + duelsLosses;
                DuelsModeInfo modeInfo = mode != null ? (DuelsModeInfo)DuelsModes.getModesById().get(mode) : null;
                String modeLabel = modeInfo != null ? modeInfo.getLabel() : null;
                int modeWins = modeInfo != null ? DuelsModes.getIntStat(data, modeInfo.getWinsKey()) : 0;
                int modeLosses = modeInfo != null ? DuelsModes.getIntStat(data, modeInfo.getLossesKey()) : 0;
                int modeWinstreak = modeInfo != null ? DuelsModes.getIntStat(data, "current_winstreak_mode_" + modeInfo.getKey()) : 0;
                int modeBestWinstreak = modeInfo != null ? DuelsModes.getIntStat(data, "best_winstreak_mode_" + modeInfo.getKey()) : 0;
                boolean hasModeStats = modeInfo != null && modeWins + modeLosses > 0;

                ChatBuilder.accentWithDefaults(chat, "✦ ", null, 2, null);
                ChatBuilder.textWithDefaults(chat, data.getRankPrefix() + name, null, null, 6, null);
                INSTANCE.appendDash(chat);
                ChatBuilder.textWithDefaults(chat, modeLabel == null ? "Duels" : modeLabel, EnumChatFormatting.GRAY, null, 4, null);
                chat.hover(
                    hover -> {
                        ChatBuilder.textWithDefaults(hover, data.getRankPrefix() + name, null, null, 6, null);
                        List<Triple<String, String, String>> rows;
                        if (hasModeStats) {
                            Triple<String, String, String>[] modeRows = new Triple[]{new Triple<>(null, "Duels", modeLabel), null, null, null, null, null};
                            modeRows[1] = new Triple<>("Title", DuelsTitles.INSTANCE.getOverallTitle(duelsWins), DuelsTitles.INSTANCE.getModeTitle(modeWins, modeInfo.hasLowerTitleRequirements()));
                            modeRows[2] = new Triple<>(
                                "Wins",
                                INSTANCE.formatColored(duelsWins, StatColors.INSTANCE.getWinsColors()),
                                INSTANCE.formatColored(modeWins, StatColors.INSTANCE.getWinsColors())
                            );
                            modeRows[3] = new Triple<>(
                                "W/L",
                                INSTANCE.formatColored(NumberUtil.ratio(duelsWins, duelsLosses), StatColors.INSTANCE.getWinLossRatioColors()),
                                INSTANCE.formatColored(NumberUtil.ratio(modeWins, modeLosses), StatColors.INSTANCE.getWinLossRatioColors())
                            );
                            modeRows[4] = new Triple<>(
                                "WS",
                                INSTANCE.formatColored(duelsWinstreak, StatColors.INSTANCE.getWinstreakColors()),
                                INSTANCE.formatColored(modeWinstreak, StatColors.INSTANCE.getWinstreakColors())
                            );
                            modeRows[5] = new Triple<>(
                                "Best WS",
                                INSTANCE.formatColored(bestWinstreak, StatColors.INSTANCE.getWinstreakColors()),
                                INSTANCE.formatColored(modeBestWinstreak, StatColors.INSTANCE.getWinstreakColors())
                            );
                            rows = CollectionsKt.listOf(modeRows);
                        } else {
                            rows = CollectionsKt.listOf(
                                new Triple<>(null, "Duels", null),
                                new Triple<>("Title", DuelsTitles.INSTANCE.getOverallTitle(duelsWins), null),
                                new Triple<>("Wins", INSTANCE.formatColored(duelsWins, StatColors.INSTANCE.getWinsColors()), null),
                                new Triple<>("W/L", INSTANCE.formatColored(NumberUtil.ratio(duelsWins, duelsLosses), StatColors.INSTANCE.getWinLossRatioColors()), null),
                                new Triple<>("K/D", INSTANCE.formatColored(NumberUtil.ratio(duelsKills, duelsDeaths), StatColors.INSTANCE.getKillDeathRatioColors()), null),
                                new Triple<>("WS", INSTANCE.formatColored(duelsWinstreak, StatColors.INSTANCE.getWinstreakColors()), null),
                                new Triple<>("Best WS", INSTANCE.formatColored(bestWinstreak, StatColors.INSTANCE.getWinstreakColors()), null),
                                new Triple<>("Games", NumberUtil.format(games), null)
                            );
                        }

                        INSTANCE.appendTable(hover, rows);
                        return Unit.INSTANCE;
                    }
                );

                boolean showKills = hasModeStats && modeInfo.isCountsKills();
                int wins = hasModeStats ? modeWins : duelsWins;
                chat.newLine();
                INSTANCE.appendLinePrefix(chat);
                INSTANCE.appendStat(chat, showKills ? "Kills" : "Wins", wins, StatColors.INSTANCE.getWinsColors());
                INSTANCE.appendGap(chat);
                INSTANCE.appendStat(
                    chat, showKills ? "KDR" : "WLR", NumberUtil.ratio(wins, hasModeStats ? modeLosses : duelsLosses), StatColors.INSTANCE.getWinLossRatioColors()
                );
                if (!showKills) {
                    INSTANCE.appendGap(chat);
                    INSTANCE.appendStat(chat, "KDR", NumberUtil.ratio(duelsKills, duelsDeaths), StatColors.INSTANCE.getKillDeathRatioColors());
                }

                chat.newLine();
                INSTANCE.appendLinePrefix(chat);
                if (!hasModeStats || !modeInfo.isHidesWinstreak()) {
                    INSTANCE.appendStat(chat, "WS", hasModeStats ? modeWinstreak : duelsWinstreak, StatColors.INSTANCE.getWinstreakColors());
                    INSTANCE.appendGap(chat);
                    INSTANCE.appendStat(chat, "Best WS", hasModeStats ? modeBestWinstreak : bestWinstreak, StatColors.INSTANCE.getWinstreakColors());
                    INSTANCE.appendGap(chat);
                }

                ChatBuilder.textWithDefaults(chat, "Games: ", EnumChatFormatting.WHITE, null, 4, null);
                ChatBuilder.textWithDefaults(chat, NumberUtil.format(games), EnumChatFormatting.WHITE, null, 4, null);
                if (hasModeStats) {
                    Double accuracy = modeInfo.getAccuracy(data);
                    if (accuracy != null) {
                        INSTANCE.appendGap(chat);
                        ChatBuilder.textWithDefaults(chat, "ACC: ", EnumChatFormatting.WHITE, null, 4, null);
                        ChatBuilder.textWithDefaults(chat, NumberUtil.format(accuracy) + '%', EnumChatFormatting.WHITE, null, 4, null);
                    }

                    String kit = modeInfo.getKitName(data);
                    if (kit != null) {
                        INSTANCE.appendGap(chat);
                        ChatBuilder.textWithDefaults(chat, "Kit: ", EnumChatFormatting.WHITE, null, 4, null);
                        ChatBuilder.textWithDefaults(chat, kit, EnumChatFormatting.WHITE, null, 4, null);
                    }
                }

                return Unit.INSTANCE;
            }
        );
    }

    public final IChatComponent buildNickedMessage(String name) {
        return ChatBuilders.buildChat(chat -> {
            ChatBuilder.accentWithDefaults(chat, "✦ ", null, 2, null);
            ChatBuilder.textWithDefaults(chat, name, EnumChatFormatting.WHITE, null, 4, null);
            INSTANCE.appendDash(chat);
            chat.text("Nicked", EnumChatFormatting.RED, nickedText -> {
                nickedText.setBold(true);
                return Unit.INSTANCE;
            });
            chat.hover(hover -> {
                ChatBuilder.textWithDefaults(hover, "This player is nicked", EnumChatFormatting.RED, null, 4, null);
                return Unit.INSTANCE;
            });
            return Unit.INSTANCE;
        });
    }

    private final void appendDash(ChatBuilder chatBuilder) {
        ChatBuilder.textWithDefaults(chatBuilder, "  -  ", EnumChatFormatting.DARK_GRAY, null, 4, null);
    }

    private final void appendGap(ChatBuilder chatBuilder) {
        ChatBuilder.textWithDefaults(chatBuilder, "   ", null, null, 6, null);
    }

    private final void appendLinePrefix(ChatBuilder chatBuilder) {
        ChatBuilder.accentWithDefaults(chatBuilder, " » ", null, 2, null);
    }

    private final void appendStat(ChatBuilder chatBuilder, String label, double value, ColorConfig colorConfig) {
        ChatBuilder.textWithDefaults(chatBuilder, label + ": ", EnumChatFormatting.WHITE, null, 4, null);
        ChatBuilder.textWithDefaults(chatBuilder, NumberUtil.format(value), NumberUtil.nearestChatColor(ConfigExtensions.getColorFor(colorConfig, value)), null, 4, null);
    }

    private final String formatColored(double value, ColorConfig colorConfig) {
        return NumberUtil.nearestChatColor(ConfigExtensions.getColorFor(colorConfig, value)).toString() + NumberUtil.format(value);
    }

    private final int getSpaceWidth() {
        return RangesKt.coerceAtLeast(Utils.getMinecraft().fontRendererObj.getCharWidth(' '), 2);
    }

    private final int padTo(ChatBuilder chatBuilder, int currentX, int targetX) {
        int gap = targetX - currentX;
        if (gap <= 0) {
            return currentX;
        }

        // a bold space is one pixel wider than a normal one: look for a mix of both that fills the gap exactly
        int spaceWidth = this.getSpaceWidth();
        int boldSpaceWidth = spaceWidth + 1;
        int maxBoldSpaces = gap / boldSpaceWidth;
        int boldSpaces = 0;
        if (boldSpaces <= maxBoldSpaces) {
            while (true) {
                int remaining = gap - boldSpaceWidth * boldSpaces;
                if (remaining % spaceWidth == 0) {
                    int spaces = remaining / spaceWidth;
                    if (spaces > 0) {
                        ChatBuilder.textWithDefaults(chatBuilder, "§r" + StringsKt.repeat(" ", spaces), null, null, 6, null);
                    }

                    for (int i = 0; i < boldSpaces; i++) {
                        ChatBuilder.textWithDefaults(chatBuilder, " ", null, (Function1<ClickableTextBuilder, Unit>)space -> {
                            space.setBold(true);
                            return Unit.INSTANCE;
                        }, 2, null);
                    }

                    return targetX;
                }

                if (boldSpaces == maxBoldSpaces) {
                    break;
                }

                boldSpaces++;
            }
        }

        int closestSpaces = (gap + spaceWidth / 2) / spaceWidth;
        if (closestSpaces > 0) {
            ChatBuilder.textWithDefaults(chatBuilder, "§r" + StringsKt.repeat(" ", closestSpaces), null, null, 6, null);
        }

        return currentX + closestSpaces * spaceWidth;
    }

    private final int appendCell(ChatBuilder chatBuilder, String label, String value, int labelWidth, int startX) {
        FontRenderer fontRenderer = Utils.getMinecraft().fontRendererObj;
        if (label == null) {
            ChatBuilder.textWithDefaults(chatBuilder, value, EnumChatFormatting.WHITE, null, 4, null);
            return startX + fontRenderer.getStringWidth(value);
        }

        String labelText = label + ": ";
        ChatBuilder.textWithDefaults(chatBuilder, labelText, EnumChatFormatting.GRAY, null, 4, null);
        int valueX = this.padTo(chatBuilder, startX + fontRenderer.getStringWidth(labelText), startX + labelWidth);
        ChatBuilder.textWithDefaults(chatBuilder, value, EnumChatFormatting.WHITE, null, 4, null);
        return valueX + fontRenderer.getStringWidth(value);
    }

    private final void appendTable(ChatBuilder chatBuilder, List<Triple<String, String, String>> rows) {
        FontRenderer fontRenderer = Utils.getMinecraft().fontRendererObj;
        int columnGap = this.getSpaceWidth() * (this.getSpaceWidth() - 1);
        ArrayList<Triple<String, String, String>> labelledRows = new ArrayList<>();

        for (Triple<String, String, String> row : rows) {
            if (row.getFirst() != null) {
                labelledRows.add(row);
            }
        }

        Iterator<Triple<String, String, String>> labelledIterator = labelledRows.iterator();
        Comparable<Integer> maxLabelWidth = null;
        if (labelledIterator.hasNext()) {
            Triple<String, String, String> firstRow = labelledIterator.next();
            maxLabelWidth = fontRenderer.getStringWidth(firstRow.getFirst() + ": ");

            while (labelledIterator.hasNext()) {
                Triple<String, String, String> row = labelledIterator.next();
                Integer width = fontRenderer.getStringWidth(row.getFirst() + ": ");
                if (maxLabelWidth.compareTo(width) < 0) {
                    maxLabelWidth = width;
                }
            }
        }

        int widestLabel = maxLabelWidth != null ? (Integer)maxLabelWidth : 0;
        int labelColumnWidth = widestLabel > 0 ? widestLabel + columnGap : 0;

        Iterator<Triple<String, String, String>> rowIterator = rows.iterator();
        if (!rowIterator.hasNext()) {
            throw new NoSuchElementException();
        }

        int firstColumnWidth = getFirstColumnWidth(fontRenderer, labelColumnWidth, rowIterator.next());

        while (rowIterator.hasNext()) {
            int width = getFirstColumnWidth(fontRenderer, labelColumnWidth, rowIterator.next());
            if (firstColumnWidth < width) {
                firstColumnWidth = width;
            }
        }

        int secondColumnX = firstColumnWidth + columnGap;

        for (Triple<String, String, String> row : rows) {
            chatBuilder.newLine();
            int endX = this.appendCell(chatBuilder, row.getFirst(), row.getSecond(), labelColumnWidth, 0);
            String modeValue = row.getThird();
            if (modeValue != null) {
                this.padTo(chatBuilder, endX, secondColumnX);
                this.appendCell(chatBuilder, row.getFirst(), modeValue, labelColumnWidth, secondColumnX);
            }
        }
    }

    private static final int getFirstColumnWidth(FontRenderer fontRenderer, int labelColumnWidth, Triple<String, String, String> row) {
        return row.getFirst() == null ? fontRenderer.getStringWidth(row.getSecond()) : labelColumnWidth + fontRenderer.getStringWidth(row.getSecond());
    }
}
