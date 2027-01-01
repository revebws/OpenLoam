package wtf.loam.mod.util;

import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.NoSuchElementException;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import wtf.loam.mod.api.HypixelData;

/** Finds and formats the Bed Wars prestiges. */
public final class BedwarsPrestiges {
    BedwarsPrestiges() {
    }

    /** The highest prestige reached with this number of stars. */
    public final BedwarsPrestige forStars(int stars) {
        List<BedwarsPrestige> prestiges = BedwarsPrestige.getEnumEntries();
        ListIterator<BedwarsPrestige> iterator = prestiges.listIterator(prestiges.size());

        while (iterator.hasPrevious()) {
            BedwarsPrestige prestige = iterator.previous();
            if (RangesKt.coerceAtLeast(stars, 0) >= prestige.getRequiredStars()) {
                return prestige;
            }
        }

        throw new NoSuchElementException("List contains no element matching the predicate.");
    }

    /** The prestige with this Hypixel cosmetic id ("prestige_scheme_..."), or null. */
    public final BedwarsPrestige forScheme(String scheme) {
        for (BedwarsPrestige prestige : BedwarsPrestige.getEnumEntries()) {
            if (Intrinsics.areEqual("prestige_scheme_" + prestige.name().toLowerCase(Locale.ROOT), scheme)) {
                return prestige;
            }
        }

        return null;
    }

    /** Formats the star count with the color scheme, star and brackets the player selected on Hypixel. */
    public final String format(int stars, String scheme, String star, String bracket) {
        BedwarsPrestige prestige = this.forStars(stars);
        BedwarsPrestige selectedPrestige = this.forScheme(scheme);
        if (selectedPrestige == null) {
            selectedPrestige = prestige;
        }

        Character selectedStar = (Character)StarIcons.getStars().get(star);
        char starIcon = selectedStar != null ? selectedStar : prestige.getStarIcon();
        String brackets = (String)StarIcons.getBrackets().get(bracket);
        if (brackets == null) {
            brackets = "[]";
        }

        return selectedPrestige.format(stars, starIcon, brackets);
    }

    public static String formatWithDefaults(BedwarsPrestiges prestiges, int stars, String scheme, String star, String bracket, int mask, Object marker) {
        if ((mask & 2) != 0) {
            scheme = "";
        }

        if ((mask & 4) != 0) {
            star = "";
        }

        if ((mask & 8) != 0) {
            bracket = "";
        }

        return prestiges.format(stars, scheme, star, bracket);
    }

    public final String format(HypixelData data) {
        return this.format(data.getStars(), data.getActivePrestigeScheme(), data.getActiveStar(), data.getActivePrestigeBracket());
    }
}
