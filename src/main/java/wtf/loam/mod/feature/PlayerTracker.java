package wtf.loam.mod.feature;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.text.CharsKt;
import net.hypixel.data.type.GameType;
import net.minecraft.entity.player.EntityPlayer;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.mode.SkywarsOverlay;
import wtf.loam.mod.util.FetchStates;
import wtf.loam.mod.util.Utils;

/** Chooses the hitbox color of Skywars players from the color of their level. */
public final class PlayerTracker {
    public static final PlayerTracker INSTANCE = new PlayerTracker();

    private PlayerTracker() {
    }

    public final Integer getSkywarsHitboxColor(EntityPlayer player) {
        if (!LoamMod.INSTANCE.getGameDetector().isPlaying(GameType.SKYWARS) || !LoamMod.INSTANCE.getConfig().isSkywarsHitboxes()) {
            return null;
        }

        if (!SkywarsOverlay.INSTANCE.getSettings().isEnabled()) {
            return null;
        }

        PlayerData playerData = LoamMod.INSTANCE.getPlayerRegistry().getPlayers().get(player.getName().toLowerCase(Locale.ROOT));
        if (playerData == null) {
            return null;
        }

        if (playerData.isNicked()) {
            return 0xFFAA00AA;
        }

        HypixelData hypixelData = FetchStates.valueOrNull(playerData.getHypixelData());
        String formattedLevel = hypixelData != null ? hypixelData.getFormattedSkywarsLevel() : null;
        Character colorCode = formattedLevel != null ? this.getMostUsedColor(formattedLevel) : null;
        return colorCode != null ? Utils.getMinecraft().fontRendererObj.getColorCode(colorCode) | 0xFF000000 : null;
    }

    /** Returns the color code applied to the most characters of a formatted text, or null if it has no color. */
    private final Character getMostUsedColor(String formattedText) {
        Map<Character, Number> characterCounts = new LinkedHashMap<>();
        Character color = null;
        int index = 0;

        while (index < formattedText.length()) {
            if (formattedText.charAt(index) == '§' && index + 1 < formattedText.length()) {
                char code = Character.toLowerCase(formattedText.charAt(index + 1));
                if (CharsKt.digitToIntOrNull(code, 16) != null) {
                    color = code;
                } else if (code == 'r') {
                    color = null;
                }

                index += 2;
            } else {
                if (color != null) {
                    characterCounts.put(color, characterCounts.getOrDefault(color, 0).intValue() + 1);
                }

                index++;
            }
        }

        Iterator<Entry<Character, Number>> iterator = characterCounts.entrySet().iterator();
        Entry<Character, Number> mostUsed = null;
        if (iterator.hasNext()) {
            mostUsed = iterator.next();
            if (iterator.hasNext()) {
                int highestCount = mostUsed.getValue().intValue();

                do {
                    Entry<Character, Number> entry = iterator.next();
                    int count = entry.getValue().intValue();
                    if (highestCount < count) {
                        mostUsed = entry;
                        highestCount = count;
                    }
                } while (iterator.hasNext());
            }
        }

        return mostUsed != null ? mostUsed.getKey() : null;
    }
}
