package wtf.loam.mod.util;

import java.util.NoSuchElementException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.StringsKt;

/** The Bed Wars prestiges: required stars and colored example, used as a template. */
public enum BedwarsPrestige {
    STONE(0, "§7[0✫]"),
    IRON(100, "§f[100✫]"),
    GOLD(200, "§6[200✫]"),
    DIAMOND(300, "§b[300✫]"),
    EMERALD(400, "§2[400✫]"),
    SAPPHIRE(500, "§3[500✫]"),
    RUBY(600, "§4[600✫]"),
    CRYSTAL(700, "§d[700✫]"),
    OPAL(800, "§9[800✫]"),
    AMETHYST(900, "§5[900✫]"),
    RAINBOW(1000, "§c[§61§e0§a0§b0§d✪§5]"),
    IRON_PRIME(1100, "§7[§f1100§7✪]"),
    GOLD_PRIME(1200, "§7[§e1200§6✪§7]"),
    DIAMOND_PRIME(1300, "§7[§b1300§3✪§7]"),
    EMERALD_PRIME(1400, "§7[§a1400§2✪§7]"),
    SAPPHIRE_PRIME(1500, "§7[§31500§9✪§7]"),
    RUBY_PRIME(1600, "§7[§c1600§4✪§7]"),
    CRYSTAL_PRIME(1700, "§7[§d1700§5✪§7]"),
    OPAL_PRIME(1800, "§7[§91800§1✪§7]"),
    AMETHYST_PRIME(1900, "§7[§51900§8✪§7]"),
    MIRROR(2000, "§8[§72§f00§70⚝§8]"),
    LIGHT(2100, "§f[2§e10§60⚝]"),
    DAWN(2200, "§6[2§f20§b0§3⚝]"),
    DUSK(2300, "§5[2§d30§60§e⚝]"),
    AIR(2400, "§b[2§f40§70⚝§8]"),
    WIND(2500, "§f[2§a50§20⚝]"),
    NEBULA(2600, "§4[2§c60§d0⚝§5]"),
    THUNDER(2700, "§e[2§f70§80⚝]"),
    EARTH(2800, "§a[2§280§60⚝§e]"),
    WATER(2900, "§b[2§390§90⚝§1]"),
    FIRE(3000, "§e[3§600§c0✥§4]"),
    SUNRISE(3100, "§9[3§310§60✥§e]"),
    ECLIPSE(3200, "§c[§43§720§40§c✥]"),
    GAMMA(3300, "§9[33§d0§c0✥§4]"),
    MAJESTIC(3400, "§2[§a3§d40§50✥§2]"),
    ANDESINE(3500, "§c[3§450§20§a✥]"),
    MARINE(3600, "§a[36§b0§90✥§1]"),
    ELEMENT(3700, "§4[3§c70§b0§3✥]"),
    GALAXY(3800, "§1[3§98§500§d✥§1]"),
    ATOMIC(3900, "§c[3§a90§30§9✥]"),
    SUNSET(4000, "§5[4§c00§60✭§e]"),
    TIME(4100, "§e[4§61§c0§d0✭§5]"),
    WINTER(4200, "§1[§94§32§b0§f0§7✭]"),
    OBSIDIAN(4300, "§0[§54§830§50✭§0]"),
    SPRING(4400, "§2[4§a4§e0§60§5✭§d]"),
    ICE(4500, "§f[4§b50§30✭]"),
    SUMMER(4600, "§3[§b4§e60§60§d✭§5]"),
    SPINEL(4700, "§f[§44§c70§90§1✭§9]"),
    AUTUMN(4800, "§5[4§c8§60§e0§b✭§3]"),
    MYSTIC(4900, "§2[§a4§f90§a0✭§2]"),
    ETERNAL(5000, "§4[5§50§900§1✭§0]"),
    BURNOUT(5100, "§4[§c51§60§e0§f✭§4]"),
    COOLDOWN(5200, "§1[§95§32§b0§f0§e✭§1]"),
    OBLITERATION(5300, "§5[§d5§e3§f0§e0§d✭§5]"),
    ENDER(5400, "§3[§a5§24§80§20§a✭§3]"),
    BRUST(5500, "§2[§a5§e5§f0§b0§d✭§5]"),
    COMICAL(5600, "§4[§c5§e6§f0§e0§c✭§4]"),
    LUSTERLOST(5700, "§4[§65§27§30§90§5✭§8]"),
    MAELSTROM(5800, "§5[§c5§68§f0§b0§3✭§9]"),
    TIME_UNDONE(5900, "§7[§05§89§70§f0✭§7]"),
    UMBRELLA(6000, "§c[§f6000§c✭§f]"),
    LUMINOUS(6100, "§6[§e6§f100§b✭§3]"),
    TORTILLA(6200, "§e[§f6§e2§600§f✭§e]"),
    CORN(6300, "§a[§e6300§a✭§2]"),
    BITTERSWEET(6400, "§b[6§c400§a✭]"),
    SWEETSOUR(6500, "§3[6§a50§f0§a✭§3]"),
    POP(6600, "§9[§d6600§b✭§9]"),
    BUBBLEGUM(6700, "§5[§d6700§f✭§5]"),
    CONTRAST(6800, "§0[§668§e00§f✭]"),
    BLENDED(6900, "§a[690§20✭§8]"),
    ALLAY(7000, "§3[§b7000§f✭§3]"),
    BLAZE(7100, "§4[§c7§61§e0§c0§6✭§e]"),
    CREEPER(7200, "§2[§a7§f2§20§a0§f✭§8]"),
    DROWNED(7300, "§2[§373§b00§a✭§2]"),
    ENDERMAN(7400, "§8[7400§d✭§8]"),
    FROG(7500, "§6[7§250§f0✭]"),
    GHAST(7600, "§f[76§700§c✭§8]"),
    HOGLIN(7700, "§d[§c7700§6✭§d]"),
    IRON_GOLEM(7800, "§8[§77§f800§e✭§8]"),
    JERRY(7900, "§6[§f7§29§60§20§f✭§6]"),
    KRINGLE(8000, "§2[§a800§c0§4✭§2]"),
    LIQUID(8100, "§8[§78§f1§b0§30§9✭§1]"),
    MINT(8200, "§f[8200§a✭§f]"),
    NEGLECTED(8300, "§8[8§430§c0✭§8]"),
    ONION(8400, "§f[§d840§a0✭§f]"),
    POSER(8500, "§3[§68500§e✭§3]"),
    QUARTZ(8600, "§d[§f8600§e✭§d]"),
    RICH(8700, "§8[§68700✭§8]"),
    SANGUINE(8800, "§4[88§c00§f✭]"),
    TITANIC(8900, "§9[§b890§30✭§9]"),
    UNORTHODOX(9000, "§d[9000§5✭§8]"),
    VOLCANIC(9100, "§0[§c9§610§c0✭§4]"),
    WEEPING_CHERRY(9200, "§2[§d9200§a✭§2]"),
    X_RAY(9300, "§f[§89300§f✭]"),
    YEARN(9400, "§e[§69§44§800✭]"),
    ZEBRA(9500, "§0[9§850§70✭§f]"),
    CAUTION(9600, "§e[96§000§e✭§0]"),
    INDESCRIBABLE(9700, "§d[97§e00§b✭§e]"),
    FORGOTTEN(9800, "§0[§89800✭§0]"),
    FUSE(9900, "§8[§79§f900§e✭§f]"),
    PRESTIGIOUS(10000, "§9[§b1§f0000§c✭§4]");

    public static final BedwarsPrestiges Companion = new BedwarsPrestiges();
    private final int requiredStars;
    private final String template;
    private final char starIcon;
    private final int digitCount;
    private static final BedwarsPrestige[] values = createValues();
    private static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(values);

    BedwarsPrestige(int requiredStars, String template) {
        this.requiredStars = requiredStars;
        this.template = template;
        CharSequence charSequence = this.template;

        for (int i = 0; i < charSequence.length(); i++) {
            char character = charSequence.charAt(i);
            if (StringsKt.contains("✫✪⚝✥✭✯✵✰✦", character, false)) {
                this.starIcon = character;
                this.digitCount = SequencesKt.count(StarIcons.getDigitRegex().findAll(this.template, 0));
                return;
            }
        }

        throw new NoSuchElementException("Char sequence contains no character matching the predicate.");
    }

    public final int getRequiredStars() {
        return this.requiredStars;
    }

    public final char getStarIcon() {
        return this.starIcon;
    }

    /** Writes the star count over the digits of the template, keeping the color of each digit, and replaces its star and brackets. */
    public final String format(int stars, char starIcon, String brackets) {
        String digits = String.valueOf(RangesKt.coerceAtLeast(stars, 0));
        int extraDigits = digits.length() - this.digitCount;
        IntRef digitIndex = new IntRef();
        // the first digit of the template also takes the digits that do not fit
        Function1<MatchResult, CharSequence> replaceDigit = it -> {
            int start = digitIndex.element == 0 ? 0 : RangesKt.coerceIn(digitIndex.element + extraDigits, 0, digits.length());
            digitIndex.element++;
            return digits.substring(start, RangesKt.coerceIn(digitIndex.element + extraDigits, 0, digits.length()));
        };
        CharSequence withStars = StarIcons.getDigitRegex().replace(this.template, replaceDigit);
        String withIcon = StarIcons.getStarRegex().replace(withStars, String.valueOf(starIcon));
        return StringsKt.replace(StringsKt.replace(withIcon, '[', brackets.charAt(0), false), ']', brackets.charAt(1), false);
    }

    public static String formatWithDefaults(BedwarsPrestige prestige, int stars, char starIcon, String brackets, int mask, Object marker) {
        if (marker != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: format");
        }

        if ((mask & 2) != 0) {
            starIcon = prestige.starIcon;
        }

        if ((mask & 4) != 0) {
            brackets = "[]";
        }

        return prestige.format(stars, starIcon, brackets);
    }

    public static EnumEntries<BedwarsPrestige> getEnumEntries() {
        return enumEntries;
    }

    private static final BedwarsPrestige[] createValues() {
        return new BedwarsPrestige[]{
            STONE,
            IRON,
            GOLD,
            DIAMOND,
            EMERALD,
            SAPPHIRE,
            RUBY,
            CRYSTAL,
            OPAL,
            AMETHYST,
            RAINBOW,
            IRON_PRIME,
            GOLD_PRIME,
            DIAMOND_PRIME,
            EMERALD_PRIME,
            SAPPHIRE_PRIME,
            RUBY_PRIME,
            CRYSTAL_PRIME,
            OPAL_PRIME,
            AMETHYST_PRIME,
            MIRROR,
            LIGHT,
            DAWN,
            DUSK,
            AIR,
            WIND,
            NEBULA,
            THUNDER,
            EARTH,
            WATER,
            FIRE,
            SUNRISE,
            ECLIPSE,
            GAMMA,
            MAJESTIC,
            ANDESINE,
            MARINE,
            ELEMENT,
            GALAXY,
            ATOMIC,
            SUNSET,
            TIME,
            WINTER,
            OBSIDIAN,
            SPRING,
            ICE,
            SUMMER,
            SPINEL,
            AUTUMN,
            MYSTIC,
            ETERNAL,
            BURNOUT,
            COOLDOWN,
            OBLITERATION,
            ENDER,
            BRUST,
            COMICAL,
            LUSTERLOST,
            MAELSTROM,
            TIME_UNDONE,
            UMBRELLA,
            LUMINOUS,
            TORTILLA,
            CORN,
            BITTERSWEET,
            SWEETSOUR,
            POP,
            BUBBLEGUM,
            CONTRAST,
            BLENDED,
            ALLAY,
            BLAZE,
            CREEPER,
            DROWNED,
            ENDERMAN,
            FROG,
            GHAST,
            HOGLIN,
            IRON_GOLEM,
            JERRY,
            KRINGLE,
            LIQUID,
            MINT,
            NEGLECTED,
            ONION,
            POSER,
            QUARTZ,
            RICH,
            SANGUINE,
            TITANIC,
            UNORTHODOX,
            VOLCANIC,
            WEEPING_CHERRY,
            X_RAY,
            YEARN,
            ZEBRA,
            CAUTION,
            INDESCRIBABLE,
            FORGOTTEN,
            FUSE,
            PRESTIGIOUS
        };
    }
}
