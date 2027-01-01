package wtf.loam.mod.asm;

import kotlin.text.CharsKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/** Reads and removes {@code <#rrggbb>} colour codes in a text. */
public final class HexColorParser {
    public static final HexColorParser INSTANCE = new HexColorParser();
    public static final String PREFIX = "<#";

    private HexColorParser() {
    }

    public static final int getHexColour(String text, int defaultColor) {
        if (text != null && StringsKt.contains(text, "<#", false)) {
            try {
                int start = StringsKt.indexOf(text, "<#", 0, false) + 2;
                String hex = text.substring(start, start + 6);
                return (int)Long.parseLong("FF" + hex, CharsKt.checkRadix(16));
            } catch (Exception exception) {
                return defaultColor;
            }
        } else {
            return defaultColor;
        }
    }

    public static final String cleanString(String text) {
        return text != null && StringsKt.contains(text, "<#", false) ? new Regex("<#[A-Fa-f0-9]{6}>").replace(text, "") : text;
    }
}
