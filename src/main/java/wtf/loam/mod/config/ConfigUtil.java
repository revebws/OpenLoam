package wtf.loam.mod.config;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.FilesKt;
import kotlin.text.StringsKt;
import net.minecraft.util.EnumChatFormatting;

/** Location of the config directory, and names and RGB values of the chat colors. */
public final class ConfigUtil {
    private static final List<EnumChatFormatting> chatColors;
    private static final Map<EnumChatFormatting, Integer> chatColorRgb;

    private static final File resolveConfigDirectory() {
        String userHome = System.getProperty("user.home");
        File directory = new File(userHome, ".loam");
        directory.mkdirs();
        File oldConfig;
        if (StringsKt.startsWith(System.getProperty("os.name"), "Windows", false)) {
            String appData = System.getenv("APPDATA");
            oldConfig = new File(appData == null ? userHome : appData, "loam/config.json");
        } else {
            String xdgConfigHome = System.getenv("XDG_CONFIG_HOME");
            oldConfig = new File(
                xdgConfigHome != null && !StringsKt.isBlank(xdgConfigHome) ? xdgConfigHome : userHome + "/.config", "loam/config.json"
            );
        }

        // migrate the config from its previous location
        File config = new File(directory, "config.json");
        if (!config.exists() && oldConfig.exists()) {
            try {
                FilesKt.copyTo(oldConfig, config, false, 8192);
            } catch (Throwable throwable) {
                ResultKt.createFailure(throwable);
            }
        }

        return directory;
    }

    private static final String formatColorName(EnumChatFormatting color) {
        return CollectionsKt.joinToString(
            StringsKt.split(color.name().toLowerCase(Locale.ROOT), new char[]{'_'}, false, 0),
            " ",
            "",
            "",
            -1,
            "...",
            word -> word.length() > 0
                ? new StringBuilder().append(String.valueOf(word.charAt(0)).toUpperCase(Locale.ROOT)).append(word.substring(1)).toString()
                : word
        );
    }

    private static final int lookupRgb(EnumChatFormatting color) {
        Integer rgb = chatColorRgb.get(color);
        return rgb != null ? rgb : 0xFFFFFF;
    }

    public static final File getConfigDirectory() {
        return resolveConfigDirectory();
    }

    public static final int getRgb(EnumChatFormatting color) {
        return lookupRgb(color);
    }

    public static final List<EnumChatFormatting> getChatColors() {
        return chatColors;
    }

    public static final String getColorName(EnumChatFormatting color) {
        return formatColorName(color);
    }

    static {
        Iterable<EnumChatFormatting> formattings = ChatColorEntries.enumEntries;
        List<EnumChatFormatting> colors = new ArrayList<>();

        for (EnumChatFormatting formatting : formattings) {
            if (formatting.isColor()) {
                colors.add(formatting);
            }
        }

        chatColors = colors;
        chatColorRgb = MapsKt.mapOf(
            TuplesKt.to(EnumChatFormatting.BLACK, 0x000000),
            TuplesKt.to(EnumChatFormatting.DARK_BLUE, 0x0000AA),
            TuplesKt.to(EnumChatFormatting.DARK_GREEN, 0x00AA00),
            TuplesKt.to(EnumChatFormatting.DARK_AQUA, 0x00AAAA),
            TuplesKt.to(EnumChatFormatting.DARK_RED, 0xAA0000),
            TuplesKt.to(EnumChatFormatting.DARK_PURPLE, 0xAA00AA),
            TuplesKt.to(EnumChatFormatting.GOLD, 0xFFAA00),
            TuplesKt.to(EnumChatFormatting.GRAY, 0xAAAAAA),
            TuplesKt.to(EnumChatFormatting.DARK_GRAY, 0x555555),
            TuplesKt.to(EnumChatFormatting.BLUE, 0x5555FF),
            TuplesKt.to(EnumChatFormatting.GREEN, 0x55FF55),
            TuplesKt.to(EnumChatFormatting.AQUA, 0x55FFFF),
            TuplesKt.to(EnumChatFormatting.RED, 0xFF5555),
            TuplesKt.to(EnumChatFormatting.LIGHT_PURPLE, 0xFF55FF),
            TuplesKt.to(EnumChatFormatting.YELLOW, 0xFFFF55),
            TuplesKt.to(EnumChatFormatting.WHITE, 0xFFFFFF)
        );
    }
}
