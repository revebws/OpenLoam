package wtf.loam.mod.feature;

import java.util.List;
import kotlin.text.StringsKt;
import wtf.loam.mod.api.HypixelData;

/** A Duels mode: its name, its key in the Hypixel API and which of its stats are worth showing. */
final class DuelsModeInfo {
    private final String label;
    private final String key;
    private final List<String> kitKeys;
    private final boolean meleeAccuracy;
    private final boolean bowAccuracy;
    private final boolean countsKills;
    private final boolean hidesWinstreak;

    public DuelsModeInfo(String label, String key, List<String> kitKeys, boolean meleeAccuracy, boolean bowAccuracy, boolean countsKills, boolean hidesWinstreak) {
        this.label = label;
        this.key = key;
        this.kitKeys = kitKeys;
        this.meleeAccuracy = meleeAccuracy;
        this.bowAccuracy = bowAccuracy;
        this.countsKills = countsKills;
        this.hidesWinstreak = hidesWinstreak;
    }

    public final String getLabel() {
        return this.label;
    }

    public final String getKey() {
        return this.key;
    }

    public final List<String> getKitKeys() {
        return this.kitKeys;
    }

    public final boolean hasMeleeAccuracy() {
        return this.meleeAccuracy;
    }

    public final boolean hasBowAccuracy() {
        return this.bowAccuracy;
    }

    public final boolean isCountsKills() {
        return this.countsKills;
    }

    public final boolean isHidesWinstreak() {
        return this.hidesWinstreak;
    }

    public final String getWinsKey() {
        return this.countsKills ? this.key + "_kills" : this.key + "_wins";
    }

    public final String getLossesKey() {
        return this.countsKills ? this.key + "_deaths" : this.key + "_losses";
    }

    public final boolean hasLowerTitleRequirements() {
        return DuelsModes.getLowerTitleRequirementModes().contains(this.key);
    }

    public final String getKitName(HypixelData data) {
        for (String kitKey : this.kitKeys) {
            String kit = DuelsModes.getStringStat(data, kitKey);
            if (kit != null && !StringsKt.isBlank(kit)) {
                return DuelsModes.getKitDisplayName(kit);
            }
        }

        return null;
    }

    public final Double getAccuracy(HypixelData data) {
        if (this.meleeAccuracy) {
            return this.toPercentage(DuelsModes.getIntStat(data, this.key + "_melee_hits"), DuelsModes.getIntStat(data, this.key + "_melee_swings"));
        }

        return this.bowAccuracy ? this.toPercentage(DuelsModes.getIntStat(data, this.key + "_bow_hits"), DuelsModes.getIntStat(data, this.key + "_bow_shots")) : null;
    }

    private final Double toPercentage(int hits, int attempts) {
        return attempts <= 0 ? null : hits * 100.0 / attempts;
    }
}
