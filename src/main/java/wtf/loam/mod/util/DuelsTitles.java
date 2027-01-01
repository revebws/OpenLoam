package wtf.loam.mod.util;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;

/** Duels titles by number of wins. */
public final class DuelsTitles {
    public static final DuelsTitles INSTANCE = new DuelsTitles();
    private static final List<Pair<Integer, String>> overallTitles = INSTANCE.withAscendedLevels(
        CollectionsKt.listOf(
            TuplesKt.to(0, "None"),
            TuplesKt.to(100, "Rookie"),
            TuplesKt.to(120, "Rookie II"),
            TuplesKt.to(140, "Rookie III"),
            TuplesKt.to(160, "Rookie IV"),
            TuplesKt.to(180, "Rookie V"),
            TuplesKt.to(200, "Iron"),
            TuplesKt.to(260, "Iron II"),
            TuplesKt.to(320, "Iron III"),
            TuplesKt.to(380, "Iron IV"),
            TuplesKt.to(440, "Iron V"),
            TuplesKt.to(500, "Gold"),
            TuplesKt.to(600, "Gold II"),
            TuplesKt.to(700, "Gold III"),
            TuplesKt.to(800, "Gold IV"),
            TuplesKt.to(900, "Gold V"),
            TuplesKt.to(1000, "Diamond"),
            TuplesKt.to(1200, "Diamond II"),
            TuplesKt.to(1400, "Diamond III"),
            TuplesKt.to(1600, "Diamond IV"),
            TuplesKt.to(1800, "Diamond V"),
            TuplesKt.to(2000, "Master"),
            TuplesKt.to(2400, "Master II"),
            TuplesKt.to(2800, "Master III"),
            TuplesKt.to(3200, "Master IV"),
            TuplesKt.to(3600, "Master V"),
            TuplesKt.to(4000, "Legend"),
            TuplesKt.to(5200, "Legend II"),
            TuplesKt.to(6400, "Legend III"),
            TuplesKt.to(7600, "Legend IV"),
            TuplesKt.to(8800, "Legend V"),
            TuplesKt.to(10000, "Grandmaster"),
            TuplesKt.to(12000, "Grandmaster II"),
            TuplesKt.to(14000, "Grandmaster III"),
            TuplesKt.to(16000, "Grandmaster IV"),
            TuplesKt.to(18000, "Grandmaster V"),
            TuplesKt.to(20000, "Godlike"),
            TuplesKt.to(26000, "Godlike II"),
            TuplesKt.to(32000, "Godlike III"),
            TuplesKt.to(38000, "Godlike IV"),
            TuplesKt.to(44000, "Godlike V"),
            TuplesKt.to(50000, "CELESTIAL"),
            TuplesKt.to(60000, "CELESTIAL II"),
            TuplesKt.to(70000, "CELESTIAL III"),
            TuplesKt.to(80000, "CELESTIAL IV"),
            TuplesKt.to(90000, "CELESTIAL V"),
            TuplesKt.to(100000, "DIVINE"),
            TuplesKt.to(120000, "DIVINE II"),
            TuplesKt.to(140000, "DIVINE III"),
            TuplesKt.to(160000, "DIVINE IV"),
            TuplesKt.to(180000, "DIVINE V"),
            TuplesKt.to(200000, "ASCENDED")
        ),
        200000,
        20000,
        30
    );
    private static final List<Pair<Integer, String>> modeTitles = INSTANCE.withAscendedLevels(
        CollectionsKt.listOf(
            TuplesKt.to(0, "None"),
            TuplesKt.to(50, "Rookie"),
            TuplesKt.to(60, "Rookie II"),
            TuplesKt.to(70, "Rookie III"),
            TuplesKt.to(80, "Rookie IV"),
            TuplesKt.to(90, "Rookie V"),
            TuplesKt.to(100, "Iron"),
            TuplesKt.to(130, "Iron II"),
            TuplesKt.to(160, "Iron III"),
            TuplesKt.to(190, "Iron IV"),
            TuplesKt.to(220, "Iron V"),
            TuplesKt.to(250, "Gold"),
            TuplesKt.to(300, "Gold II"),
            TuplesKt.to(350, "Gold III"),
            TuplesKt.to(400, "Gold IV"),
            TuplesKt.to(450, "Gold V"),
            TuplesKt.to(500, "Diamond"),
            TuplesKt.to(600, "Diamond II"),
            TuplesKt.to(700, "Diamond III"),
            TuplesKt.to(800, "Diamond IV"),
            TuplesKt.to(900, "Diamond V"),
            TuplesKt.to(1000, "Master"),
            TuplesKt.to(1200, "Master II"),
            TuplesKt.to(1400, "Master III"),
            TuplesKt.to(1600, "Master IV"),
            TuplesKt.to(1800, "Master V"),
            TuplesKt.to(2000, "Legend"),
            TuplesKt.to(2600, "Legend II"),
            TuplesKt.to(3200, "Legend III"),
            TuplesKt.to(3800, "Legend IV"),
            TuplesKt.to(4400, "Legend V"),
            TuplesKt.to(5000, "Grandmaster"),
            TuplesKt.to(6000, "Grandmaster II"),
            TuplesKt.to(7000, "Grandmaster III"),
            TuplesKt.to(8000, "Grandmaster IV"),
            TuplesKt.to(9000, "Grandmaster V"),
            TuplesKt.to(10000, "Godlike"),
            TuplesKt.to(13000, "Godlike II"),
            TuplesKt.to(16000, "Godlike III"),
            TuplesKt.to(19000, "Godlike IV"),
            TuplesKt.to(22000, "Godlike V"),
            TuplesKt.to(25000, "CELESTIAL"),
            TuplesKt.to(30000, "CELESTIAL II"),
            TuplesKt.to(35000, "CELESTIAL III"),
            TuplesKt.to(40000, "CELESTIAL IV"),
            TuplesKt.to(45000, "CELESTIAL V"),
            TuplesKt.to(50000, "DIVINE"),
            TuplesKt.to(60000, "DIVINE II"),
            TuplesKt.to(70000, "DIVINE III"),
            TuplesKt.to(80000, "DIVINE IV"),
            TuplesKt.to(90000, "DIVINE V"),
            TuplesKt.to(100000, "ASCENDED")
        ),
        100000,
        10000,
        50
    );
    private static final List<Pair<Integer, String>> reducedModeTitles = INSTANCE.withAscendedLevels(
        CollectionsKt.listOf(
            TuplesKt.to(0, "None"),
            TuplesKt.to(25, "Rookie"),
            TuplesKt.to(30, "Rookie II"),
            TuplesKt.to(35, "Rookie III"),
            TuplesKt.to(40, "Rookie IV"),
            TuplesKt.to(45, "Rookie V"),
            TuplesKt.to(50, "Iron"),
            TuplesKt.to(65, "Iron II"),
            TuplesKt.to(80, "Iron III"),
            TuplesKt.to(95, "Iron IV"),
            TuplesKt.to(110, "Iron V"),
            TuplesKt.to(125, "Gold"),
            TuplesKt.to(150, "Gold II"),
            TuplesKt.to(175, "Gold III"),
            TuplesKt.to(200, "Gold IV"),
            TuplesKt.to(225, "Gold V"),
            TuplesKt.to(250, "Diamond"),
            TuplesKt.to(300, "Diamond II"),
            TuplesKt.to(350, "Diamond III"),
            TuplesKt.to(400, "Diamond IV"),
            TuplesKt.to(450, "Diamond V"),
            TuplesKt.to(500, "Master"),
            TuplesKt.to(600, "Master II"),
            TuplesKt.to(700, "Master III"),
            TuplesKt.to(800, "Master IV"),
            TuplesKt.to(900, "Master V"),
            TuplesKt.to(1000, "Legend"),
            TuplesKt.to(1300, "Legend II"),
            TuplesKt.to(1600, "Legend III"),
            TuplesKt.to(1900, "Legend IV"),
            TuplesKt.to(2200, "Legend V"),
            TuplesKt.to(2500, "Grandmaster"),
            TuplesKt.to(3000, "Grandmaster II"),
            TuplesKt.to(3500, "Grandmaster III"),
            TuplesKt.to(4000, "Grandmaster IV"),
            TuplesKt.to(4500, "Grandmaster V"),
            TuplesKt.to(5000, "Godlike"),
            TuplesKt.to(6500, "Godlike II"),
            TuplesKt.to(8000, "Godlike III"),
            TuplesKt.to(9500, "Godlike IV"),
            TuplesKt.to(11000, "Godlike V"),
            TuplesKt.to(12500, "CELESTIAL"),
            TuplesKt.to(15000, "CELESTIAL II"),
            TuplesKt.to(17500, "CELESTIAL III"),
            TuplesKt.to(20000, "CELESTIAL IV"),
            TuplesKt.to(22500, "CELESTIAL V"),
            TuplesKt.to(25000, "DIVINE"),
            TuplesKt.to(30000, "DIVINE II"),
            TuplesKt.to(35000, "DIVINE III"),
            TuplesKt.to(40000, "DIVINE IV"),
            TuplesKt.to(45000, "DIVINE V"),
            TuplesKt.to(50000, "ASCENDED")
        ),
        100000,
        10000,
        50
    );

    private DuelsTitles() {
    }

    public final String getOverallTitle(int wins) {
        return this.findTitle(wins, overallTitles);
    }

    public final String getModeTitle(int wins, boolean reduced) {
        return this.findTitle(wins, reduced ? reducedModeTitles : modeTitles);
    }

    private final String findTitle(int wins, List<Pair<Integer, String>> titles) {
        String title = "None";
        for (int next = titles.size() - 1; next >= 0;) {
            int i = next--;
            if (wins >= titles.get(i).getFirst()) {
                title = titles.get(i).getSecond();
                break;
            }
        }

        return this.getTitleColor(title) + title;
    }

    private final String getTitleColor(String title) {
        String lowercaseTitle = title.toLowerCase(Locale.ROOT);
        if (Intrinsics.areEqual(title, "None")) {
            return "§7";
        } else if (StringsKt.contains(lowercaseTitle, "rookie", false)) {
            return "§8";
        } else if (StringsKt.contains(lowercaseTitle, "iron", false)) {
            return "§f";
        } else if (StringsKt.contains(lowercaseTitle, "gold", false)) {
            return "§6";
        } else if (StringsKt.contains(lowercaseTitle, "diamond", false)) {
            return "§3";
        } else if (StringsKt.contains(lowercaseTitle, "grandmaster", false)) {
            return "§e§l";
        } else if (StringsKt.contains(lowercaseTitle, "master", false)) {
            return "§2";
        } else if (StringsKt.contains(lowercaseTitle, "legend", false)) {
            return "§4§l";
        } else if (StringsKt.contains(lowercaseTitle, "godlike", false)) {
            return "§5§l";
        } else if (StringsKt.contains(title, "CELESTIAL", false)) {
            return "§b§l";
        } else if (StringsKt.contains(title, "DIVINE", false)) {
            return "§d§l";
        } else {
            return StringsKt.contains(title, "ASCENDED", false) ? "§c§l" : "§7";
        }
    }

    private final String toRomanNumeral(int number) {
        List<Pair<Integer, String>> numerals = CollectionsKt.listOf(
            TuplesKt.to(50, "L"),
            TuplesKt.to(40, "XL"),
            TuplesKt.to(10, "X"),
            TuplesKt.to(9, "IX"),
            TuplesKt.to(5, "V"),
            TuplesKt.to(4, "IV"),
            TuplesKt.to(1, "I")
        );
        int remaining = number;
        StringBuilder roman = new StringBuilder();

        for (Pair<Integer, String> entry : numerals) {
            int value = ((Number)entry.component1()).intValue();
            String numeral = entry.component2();

            while (remaining >= value) {
                roman.append(numeral);
                remaining -= value;
            }
        }

        return roman.toString();
    }

    /** Adds the titles after "ASCENDED": one every {@code step} wins, numbered from II. */
    private final List<Pair<Integer, String>> withAscendedLevels(List<Pair<Integer, String>> titles, int ascendedWins, int step, int count) {
        Iterable<Integer> levels = new IntRange(1, count);
        List<Pair<Integer, String>> ascendedTitles = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(levels, 10));
        Iterator<Integer> iterator = levels.iterator();

        while (iterator.hasNext()) {
            int level = ((IntIterator)iterator).nextInt();
            ascendedTitles.add(TuplesKt.to(ascendedWins + level * step, "ASCENDED " + INSTANCE.toRomanNumeral(level + 1)));
        }

        return CollectionsKt.plus(titles, ascendedTitles);
    }
}
