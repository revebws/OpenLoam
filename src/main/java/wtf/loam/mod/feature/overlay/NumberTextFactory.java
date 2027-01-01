package wtf.loam.mod.feature.overlay;

import kotlin.jvm.functions.Function1;
import wtf.loam.mod.config.ColorConfig;
import wtf.loam.mod.config.ConfigExtensions;
import wtf.loam.mod.util.NumberUtil;

/** Creates text elements for numbers, coloured by value. */
public final class NumberTextFactory {
    NumberTextFactory() {
    }

    public final TextElement create(Number num, ColorConfig colors, Function1<Number, String> toString) {
        return new TextElement(toString.invoke(num), ConfigExtensions.getColorFor(colors, num) | 0xFF000000);
    }

    public static TextElement createWithDefaults(NumberTextFactory factory, Number number, ColorConfig colorConfig, Function1<Number, String> toString, int mask, Object unused) {
        if ((mask & 4) != 0) {
            toString = it -> NumberUtil.format(it.doubleValue());
        }

        return factory.create(number, colorConfig, toString);
    }
}
