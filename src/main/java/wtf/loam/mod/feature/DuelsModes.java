package wtf.loam.mod.feature;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;
import wtf.loam.mod.api.HypixelData;

/** The Duels modes the chat stats know, and helpers to read their stats from the Hypixel API. */
public final class DuelsModes {
    private static final List<String> skywarsKitKeys = CollectionsKt.listOf("sw_duels_kit_new3", "sw_duels_kit_new2", "sw_duels_kit_new1", "sw_duels_kit");
    private static final Set<String> lowerTitleRequirementModes = SetsKt.setOf(
        "boxing_duel",
        "bridge_duel",
        "bridge_doubles",
        "bridge_threes",
        "bridge_four",
        "bridge_2v2v2v2",
        "bridge_3v3v3v3",
        "capture_threes",
        "mw_duel",
        "mw_doubles",
        "potion_duel",
        "parkour_eight"
    );
    private static final Map<String, DuelsModeInfo> modesById = MapsKt.mapOf(
        TuplesKt.to("DUELS_CLASSIC_DUEL", new DuelsModeInfo("Classic", "classic_duel", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_SW_DUEL", new DuelsModeInfo("SkyWars", "sw_duel", skywarsKitKeys, false, false, false, false)),
        TuplesKt.to("DUELS_SUMO_DUEL", new DuelsModeInfo("Sumo", "sumo_duel", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_BRIDGE_DUEL", new DuelsModeInfo("Bridge", "bridge_duel", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_UHC_DUEL", new DuelsModeInfo("UHC", "uhc_duel", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_OP_DUEL", new DuelsModeInfo("OP", "op_duel", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_MW_DUEL", new DuelsModeInfo("Mega Walls", "mw_duel", CollectionsKt.listOf("mw_duels_class"), false, false, false, false)),
        TuplesKt.to("DUELS_BLITZ_DUEL", new DuelsModeInfo("Blitz", "blitz_duel", CollectionsKt.listOf("blitz_duels_kit"), false, false, false, false)),
        TuplesKt.to("DUELS_BOW_DUEL", new DuelsModeInfo("Bow", "bow_duel", CollectionsKt.emptyList(), false, true, false, false)),
        TuplesKt.to("DUELS_BOXING_DUEL", new DuelsModeInfo("Boxing", "boxing_duel", CollectionsKt.emptyList(), true, false, false, false)),
        TuplesKt.to("DUELS_COMBO_DUEL", new DuelsModeInfo("Combo", "combo_duel", CollectionsKt.emptyList(), true, false, false, false)),
        TuplesKt.to("DUELS_POTION_DUEL", new DuelsModeInfo("NoDebuff", "potion_duel", CollectionsKt.emptyList(), true, false, false, false)),
        TuplesKt.to("DUELS_SPLEEF_DUEL", new DuelsModeInfo("Spleef", "spleef_duel", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_BOWSPLEEF_DUEL", new DuelsModeInfo("Bow Spleef", "bowspleef_duel", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_SW_DOUBLES", new DuelsModeInfo("SkyWars Doubles", "sw_doubles", skywarsKitKeys, false, false, false, false)),
        TuplesKt.to("DUELS_CLASSIC_DOUBLES", new DuelsModeInfo("Classic Doubles", "classic_doubles", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_BRIDGE_DOUBLES", new DuelsModeInfo("Bridge Doubles", "bridge_doubles", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_UHC_DOUBLES", new DuelsModeInfo("UHC Doubles", "uhc_doubles", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_OP_DOUBLES", new DuelsModeInfo("OP Doubles", "op_doubles", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to(
            "DUELS_MW_DOUBLES", new DuelsModeInfo("Mega Walls Doubles", "mw_doubles", CollectionsKt.listOf("mw_duels_class"), false, false, false, true)
        ),
        TuplesKt.to("DUELS_UHC_FOUR", new DuelsModeInfo("UHC 4s", "uhc_four", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_BRIDGE_THREES", new DuelsModeInfo("Bridge 3s", "bridge_threes", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_BRIDGE_FOUR", new DuelsModeInfo("Bridge 4s", "bridge_four", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_BRIDGE_2V2V2V2", new DuelsModeInfo("Bridge 2v2v2v2", "bridge_2v2v2v2", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_BRIDGE_3V3V3V3", new DuelsModeInfo("Bridge 3v3v3v3", "bridge_3v3v3v3", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_CAPTURE_THREES", new DuelsModeInfo("Bridge CTF", "capture_threes", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_PARKOUR_EIGHT", new DuelsModeInfo("Parkour", "parkour_eight", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to("DUELS_DUEL_ARENA", new DuelsModeInfo("Duel Arena", "duel_arena", CollectionsKt.emptyList(), false, false, true, false)),
        TuplesKt.to("BEDWARS_TWO_ONE_DUELS", new DuelsModeInfo("Bedwars", "bedwars_two_one_duels", CollectionsKt.emptyList(), false, false, false, false)),
        TuplesKt.to(
            "BEDWARS_TWO_ONE_DUELS_RUSH",
            new DuelsModeInfo("Bedwars Rush", "bedwars_two_one_duels_rush", CollectionsKt.emptyList(), false, false, false, false)
        )
    );
    private static final List<String> kitPrefixes = CollectionsKt.listOf(
        "kit_", "ranked_", "mega_", "defending_team_", "attacking_team_", "mining_team_", "supporting_team_", "mini_solo_"
    );

    private static final String formatKitName(String kit) {
        String name = kit;

        for (String prefix : kitPrefixes) {
            name = StringsKt.replace(name, prefix, "", false);
        }

        List<String> parts = StringsKt.split(name, new char[]{'_', '-'}, false, 0);
        ArrayList<String> words = new ArrayList<>();

        for (String part : parts) {
            if (!StringsKt.isBlank(part)) {
                words.add(part);
            }
        }

        String displayName = CollectionsKt.joinToString(words, " ", "", "", -1, "...", (String word) -> {
            String lowerCase = word.toLowerCase(Locale.ROOT);
            return lowerCase.length() > 0
                ? new StringBuilder().append(String.valueOf(lowerCase.charAt(0)).toUpperCase(Locale.ROOT)).append(lowerCase.substring(1)).toString()
                : lowerCase;
        });
        if (StringsKt.contains(kit, "ranked_", false)) {
            displayName = "Ranked " + displayName;
        }

        if (StringsKt.contains(kit, "mega_", false)) {
            displayName = "Mega " + displayName;
        }

        if (StringsKt.contains(kit, "defending_team_", false) || StringsKt.contains(kit, "attacking_team_", false)) {
            displayName = "Insane " + displayName;
        }

        if (StringsKt.contains(kit, "mini_solo_", false)) {
            displayName = "Mini " + displayName;
        }

        return StringsKt.trim(displayName).toString();
    }

    private static final int readInt(HypixelData data, String key) {
        JsonElement element = data.getByPath("stats.Duels." + key);
        JsonPrimitive primitive = element instanceof JsonPrimitive ? (JsonPrimitive)element : null;
        if (primitive != null) {
            Integer value = JsonElementKt.getIntOrNull(primitive);
            if (value != null) {
                return value;
            }
        }

        return 0;
    }

    private static final String readString(HypixelData data, String key) {
        JsonElement element = data.getByPath("stats.Duels." + key);
        JsonPrimitive primitive = element instanceof JsonPrimitive ? (JsonPrimitive)element : null;
        if (primitive != null) {
            JsonPrimitive stringPrimitive = primitive.isString() ? primitive : null;
            if (stringPrimitive != null) {
                return stringPrimitive.getContent();
            }
        }

        return null;
    }

    public static final Set<String> getLowerTitleRequirementModes() {
        return lowerTitleRequirementModes;
    }

    public static final String getStringStat(HypixelData data, String key) {
        return readString(data, key);
    }

    public static final String getKitDisplayName(String kit) {
        return formatKitName(kit);
    }

    public static final int getIntStat(HypixelData data, String key) {
        return readInt(data, key);
    }

    public static final Map<String, DuelsModeInfo> getModesById() {
        return modesById;
    }
}
