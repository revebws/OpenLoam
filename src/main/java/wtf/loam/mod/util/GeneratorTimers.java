package wtf.loam.mod.util;

import kotlin.Pair;
import kotlin.Triple;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/** Computes the state of the Bed Wars diamond and emerald generators from the time since the game started. */
public final class GeneratorTimers {
    public static final GeneratorTimers.Companion companion = new GeneratorTimers.Companion();
    private final long tierDuration;
    private final Triple<Long, Long, Long> diamondTimings;
    private final Triple<Long, Long, Long> emeraldTimings;
    private final long firstDiamondDelay;
    private final long firstEmeraldDelay;
    private final long startTime;
    private static final Triple<Long, Long, Long> defaultDiamondTimings;
    private static final Triple<Long, Long, Long> eightTeamsEmeraldTimings;
    private static final Triple<Long, Long, Long> fourTeamsEmeraldTimings;

    public GeneratorTimers(long tierDuration, Triple<Long, Long, Long> diamondTimings, Triple<Long, Long, Long> emeraldTimings, long firstDiamondDelay, long firstEmeraldDelay) {
        this.tierDuration = tierDuration;
        this.diamondTimings = diamondTimings;
        this.emeraldTimings = emeraldTimings;
        this.firstDiamondDelay = firstDiamondDelay;
        this.firstEmeraldDelay = firstEmeraldDelay;
        this.startTime = System.currentTimeMillis();
    }

    public final long getTierDuration() {
        return this.tierDuration;
    }

    public final Triple<Long, Long, Long> getDiamondTimings() {
        return this.diamondTimings;
    }

    public final Triple<Long, Long, Long> getEmeraldTimings() {
        return this.emeraldTimings;
    }

    public final long getFirstDiamondDelay() {
        return this.firstDiamondDelay;
    }

    public final long getFirstEmeraldDelay() {
        return this.firstEmeraldDelay;
    }

    /** Number of items generated so far: the three tiers are counted separately, each with its own cycle time. */
    private final int countGenerated(long tier1Start, long elapsed, long tier2Start, long tier3Start, Triple<Long, Long, Long> cycleTimes) {
        long count = 0L;
        if (elapsed >= tier3Start) {
            count += 1L + (elapsed - tier3Start) / cycleTimes.getThird();
        }

        if (elapsed >= tier2Start) {
            count += 1L + (RangesKt.coerceAtMost(elapsed, tier3Start - 1L) - tier2Start) / cycleTimes.getSecond();
        }

        if (elapsed >= tier1Start) {
            count += 1L + (RangesKt.coerceAtMost(elapsed, tier2Start - 1L) - tier1Start) / cycleTimes.getFirst();
        }

        return (int)count;
    }

    /** Seconds (rounded up) until the next item. */
    public final int getSecondsUntilNext(long tier1Start, long elapsed, long tier2Start, long tier3Start, Triple<Long, Long, Long> cycleTimes) {
        Pair<Long, Long> tier = elapsed >= tier3Start
            ? new Pair<>(tier3Start, cycleTimes.getThird())
            : (
                elapsed >= tier2Start
                    ? new Pair<>(tier2Start, cycleTimes.getSecond())
                    : (elapsed >= tier1Start ? new Pair<>(tier1Start, cycleTimes.getFirst()) : new Pair<>(0L, tier1Start))
            );
        long tierStart = tier.component1();
        long cycleTime = tier.component2();
        return (int)(((cycleTime + 999) / 1000) - ((elapsed - tierStart) % cycleTime) / 1000L);
    }

    public final GeneratorState getState(long now) {
        long elapsed = now - this.startTime;
        int diamondCount = this.countGenerated(this.firstDiamondDelay, elapsed, this.tierDuration * 1L, this.tierDuration * 3, this.diamondTimings);
        int emeraldCount = this.countGenerated(this.firstEmeraldDelay, elapsed, this.tierDuration * 2, this.tierDuration * 4, this.emeraldTimings);
        int diamondTimer = this.getSecondsUntilNext(this.firstDiamondDelay, elapsed, this.tierDuration * 1L, this.tierDuration * 3, this.diamondTimings);
        int emeraldTimer = this.getSecondsUntilNext(this.firstEmeraldDelay, elapsed, this.tierDuration * 2, this.tierDuration * 4, this.emeraldTimings);
        return new GeneratorState(diamondCount, emeraldCount, diamondTimer, emeraldTimer);
    }

    public static GeneratorState getStateWithDefaults(GeneratorTimers generatorTimers, long now, int mask, Object marker) {
        if ((mask & 1) != 0) {
            now = System.currentTimeMillis();
        }

        return generatorTimers.getState(now);
    }

    public static final Triple<Long, Long, Long> getDefaultDiamondTimings() {
        return defaultDiamondTimings;
    }

    public static final Triple<Long, Long, Long> getEightTeamsEmeraldTimings() {
        return eightTeamsEmeraldTimings;
    }

    public static final Triple<Long, Long, Long> getFourTeamsEmeraldTimings() {
        return fourTeamsEmeraldTimings;
    }

    static {
        int diamondTier1 = 30;
        int diamondTier2 = 23;
        double diamondTier3 = 11.5;
        defaultDiamondTimings = new Triple<>(diamondTier1 * 1000L, diamondTier2 * 1000L, (long)(diamondTier3 * 1000L));
        int eightsEmeraldTier1 = 65;
        int eightsEmeraldTier2 = 50;
        int eightsEmeraldTier3 = 35;
        eightTeamsEmeraldTimings = new Triple<>(eightsEmeraldTier1 * 1000L, eightsEmeraldTier2 * 1000L, eightsEmeraldTier3 * 1000L);
        int foursEmeraldTier1 = 55;
        int foursEmeraldTier2 = 40;
        int foursEmeraldTier3 = 27;
        fourTeamsEmeraldTimings = new Triple<>(foursEmeraldTier1 * 1000L, foursEmeraldTier2 * 1000L, foursEmeraldTier3 * 1000L);
    }

    public static final class Companion {
        Companion() {
        }

        private final long secondsToMillis(int seconds) {
            return seconds * 1000L;
        }

        private final long minutesToMillis(int minutes) {
            return minutes * 1000L * 60L;
        }

        private final long secondsToMillis(double seconds) {
            return (long)(seconds * 1000L);
        }

        private final long minutesToMillis(double minutes) {
            return (long)(minutes * 1000L * 60L);
        }

        /** The timers of a Hypixel mode id, or null if its generators are not known. */
        public final GeneratorTimers forMode(String mode) {
            if (StringsKt.startsWith(mode, "BEDWARS_EIGHT_", false)) {
                int tierMinutes = 6;
                return new GeneratorTimers(tierMinutes * 1000L * 60L, GeneratorTimers.getDefaultDiamondTimings(), GeneratorTimers.getEightTeamsEmeraldTimings(), 1 * 1000L, 30 * 1000L);
            }

            if (StringsKt.startsWith(mode, "BEDWARS_FOUR_", false)) {
                int tierMinutes = 6;
                return new GeneratorTimers(tierMinutes * 1000L * 60L, GeneratorTimers.getDefaultDiamondTimings(), GeneratorTimers.getFourTeamsEmeraldTimings(), 1 * 1000L, 30 * 1000L);
            }

            return null;
        }
    }
}
