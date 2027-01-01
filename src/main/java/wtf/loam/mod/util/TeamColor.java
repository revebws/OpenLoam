package wtf.loam.mod.util;

import java.util.Locale;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.EnumChatFormatting;

/** The Bed Wars team colors. */
public enum TeamColor {
    RED(
        "Red",
        'R',
        EnumChatFormatting.RED,
        0xFF5555,
        EnumChatFormatting.RED + "§l" + 'R' + " §r" + EnumChatFormatting.RED,
        String.valueOf(EnumChatFormatting.RED)
    ),
    BLUE(
        "Blue",
        'B',
        EnumChatFormatting.BLUE,
        0x5555FF,
        EnumChatFormatting.BLUE + "§l" + 'B' + " §r" + EnumChatFormatting.BLUE,
        String.valueOf(EnumChatFormatting.BLUE)
    ),
    GREEN(
        "Green",
        'G',
        EnumChatFormatting.GREEN,
        0x55FF55,
        EnumChatFormatting.GREEN + "§l" + 'G' + " §r" + EnumChatFormatting.GREEN,
        String.valueOf(EnumChatFormatting.GREEN)
    ),
    YELLOW(
        "Yellow",
        'Y',
        EnumChatFormatting.YELLOW,
        0xFFFF55,
        EnumChatFormatting.YELLOW + "§l" + 'Y' + " §r" + EnumChatFormatting.YELLOW,
        String.valueOf(EnumChatFormatting.YELLOW)
    ),
    AQUA(
        "Aqua",
        'A',
        EnumChatFormatting.AQUA,
        0x55FFFF,
        EnumChatFormatting.AQUA + "§l" + 'A' + " §r" + EnumChatFormatting.AQUA,
        String.valueOf(EnumChatFormatting.AQUA)
    ),
    WHITE("White", 'W', EnumChatFormatting.WHITE, 0xFFFFFF, "§lW §r§f", ""),
    PINK(
        "Pink",
        'P',
        EnumChatFormatting.LIGHT_PURPLE,
        0xFF55FF,
        EnumChatFormatting.LIGHT_PURPLE + "§l" + 'P' + " §r" + EnumChatFormatting.LIGHT_PURPLE,
        String.valueOf(EnumChatFormatting.LIGHT_PURPLE)
    ),
    GRAY(
        "Gray",
        'S',
        EnumChatFormatting.DARK_GRAY,
        0x555555,
        EnumChatFormatting.DARK_GRAY + "§l" + 'S' + " §r" + EnumChatFormatting.DARK_GRAY,
        String.valueOf(EnumChatFormatting.DARK_GRAY)
    );

    public static final TeamColor.Companion Companion = new TeamColor.Companion();
    private final String displayName;
    private final char letter;
    private final EnumChatFormatting chatColor;
    private final int rgb;
    private final String gamePrefix;
    private final String colorPrefix;
    private static final TeamColor[] values = createValues();
    private static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(values);

    TeamColor(String displayName, char letter, EnumChatFormatting chatColor, int rgb, String gamePrefix, String colorPrefix) {
        this.displayName = displayName;
        this.letter = letter;
        this.chatColor = chatColor;
        this.rgb = rgb;
        this.gamePrefix = gamePrefix;
        this.colorPrefix = colorPrefix;
    }

    public final EnumChatFormatting getChatColor() {
        return this.chatColor;
    }

    public final int getRgb() {
        return this.rgb;
    }

    public final String getGamePrefix() {
        return this.gamePrefix;
    }

    public final String getColorPrefix() {
        return this.colorPrefix;
    }

    public static EnumEntries<TeamColor> getEnumEntries() {
        return enumEntries;
    }

    private static final TeamColor[] createValues() {
        return new TeamColor[]{RED, BLUE, GREEN, YELLOW, AQUA, WHITE, PINK, GRAY};
    }

    public static final String getDisplayName(TeamColor teamColor) {
        return teamColor.displayName;
    }

    public static final class Companion {
        Companion() {
        }

        public final TeamColor fromGamePrefix(ScorePlayerTeam team) {
            for (TeamColor teamColor : TeamColor.getEnumEntries()) {
                if (Intrinsics.areEqual(teamColor.getGamePrefix(), team.getColorPrefix())) {
                    return teamColor;
                }
            }

            return null;
        }

        public final TeamColor fromColorPrefix(ScorePlayerTeam team) {
            for (TeamColor teamColor : TeamColor.getEnumEntries()) {
                if (Intrinsics.areEqual(teamColor.getColorPrefix(), team.getColorPrefix())) {
                    return teamColor;
                }
            }

            return null;
        }

        public final TeamColor findInLine(String line) {
            for (TeamColor teamColor : TeamColor.getEnumEntries()) {
                if (StringsKt.contains(line, TeamColor.getDisplayName(teamColor).toLowerCase(Locale.ROOT), false)) {
                    return teamColor;
                }
            }

            return null;
        }
    }
}
