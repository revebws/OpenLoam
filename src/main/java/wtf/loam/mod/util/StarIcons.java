package wtf.loam.mod.util;

import java.util.Map;
import kotlin.TuplesKt;
import kotlin.collections.MapsKt;
import kotlin.text.Regex;

/** Star and bracket cosmetics of Bed Wars, by Hypixel id. */
public final class StarIcons {
    private static final Regex starRegex = new Regex("[✫✪⚝✥✭✯✵✰✦]");
    private static final Regex digitRegex = new Regex("(?<!§)\\d");
    private static final Map<String, Character> stars = MapsKt.mapOf(
        TuplesKt.to("star_black_open", '✫'),
        TuplesKt.to("star_white_circled", '✪'),
        TuplesKt.to("star_white_outlined", '⚝'),
        TuplesKt.to("star_four_clubs", '✥'),
        TuplesKt.to("star_black_outlined", '✭'),
        TuplesKt.to("star_nautical", '✯'),
        TuplesKt.to("star_pinwheel", '✵'),
        TuplesKt.to("star_hollow", '✰'),
        TuplesKt.to("star_four_pointed", '✦')
    );
    private static final Map<String, String> brackets = MapsKt.mapOf(
        TuplesKt.to("prestige_bracket_parenthesis", "()"), TuplesKt.to("prestige_bracket_double_angle_quotation_mark", "«»")
    );

    public static final Regex getDigitRegex() {
        return digitRegex;
    }

    public static final Regex getStarRegex() {
        return starRegex;
    }

    public static final Map<String, Character> getStars() {
        return stars;
    }

    public static final Map<String, String> getBrackets() {
        return brackets;
    }
}
