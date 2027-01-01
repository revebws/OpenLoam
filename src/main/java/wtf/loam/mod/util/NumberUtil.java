package wtf.loam.mod.util;

import java.text.NumberFormat;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import net.minecraft.util.EnumChatFormatting;

/** Number formatting and color helpers. */
public final class NumberUtil {
    private static final Map<Integer, EnumChatFormatting> chatColors = MapsKt.mapOf(
        TuplesKt.to(0x000000, EnumChatFormatting.BLACK),
        TuplesKt.to(0x0000AA, EnumChatFormatting.DARK_BLUE),
        TuplesKt.to(0x00AA00, EnumChatFormatting.DARK_GREEN),
        TuplesKt.to(0x00AAAA, EnumChatFormatting.DARK_AQUA),
        TuplesKt.to(0xAA0000, EnumChatFormatting.DARK_RED),
        TuplesKt.to(0xAA00AA, EnumChatFormatting.DARK_PURPLE),
        TuplesKt.to(0xFFAA00, EnumChatFormatting.GOLD),
        TuplesKt.to(0xAAAAAA, EnumChatFormatting.GRAY),
        TuplesKt.to(0x555555, EnumChatFormatting.DARK_GRAY),
        TuplesKt.to(0x5555FF, EnumChatFormatting.BLUE),
        TuplesKt.to(0x55FF55, EnumChatFormatting.GREEN),
        TuplesKt.to(0x55FFFF, EnumChatFormatting.AQUA),
        TuplesKt.to(0xFF5555, EnumChatFormatting.RED),
        TuplesKt.to(0xFF55FF, EnumChatFormatting.LIGHT_PURPLE),
        TuplesKt.to(0xFFFF55, EnumChatFormatting.YELLOW),
        TuplesKt.to(0xFFFFFF, EnumChatFormatting.WHITE)
    );

    public static final String format(double value) {
        NumberFormat numberFormat = NumberFormat.getNumberInstance();
        numberFormat.setMaximumFractionDigits(2);
        numberFormat.setMinimumFractionDigits(0);
        return numberFormat.format(value);
    }

    public static final double ratio(Number numerator, Number denominator) {
        double divisor = denominator.doubleValue();
        return divisor == 0.0 ? numerator.doubleValue() : numerator.doubleValue() / divisor;
    }

    public static final EnumChatFormatting nearestChatColor(int rgb) {
        Iterator<Entry<Integer, EnumChatFormatting>> iterator = chatColors.entrySet().iterator();
        if (!iterator.hasNext()) {
            throw new NoSuchElementException();
        }

        Entry<Integer, EnumChatFormatting> nearest = iterator.next();
        if (iterator.hasNext()) {
            int nearestDistance = squaredColorDistance(rgb, ((Number)nearest.getKey()).intValue());

            do {
                Entry<Integer, EnumChatFormatting> candidate = iterator.next();
                int distance = squaredColorDistance(rgb, ((Number)candidate.getKey()).intValue());
                if (nearestDistance > distance) {
                    nearest = candidate;
                    nearestDistance = distance;
                }
            } while (iterator.hasNext());
        }

        return nearest.getValue();
    }

    private static final int squaredColorDistance(int rgb, int otherRgb) {
        int red = (rgb >> 16 & 0xFF) - (otherRgb >> 16 & 0xFF);
        int green = (rgb >> 8 & 0xFF) - (otherRgb >> 8 & 0xFF);
        int blue = (rgb & 0xFF) - (otherRgb & 0xFF);
        return red * red + green * green + blue * blue;
    }
}
