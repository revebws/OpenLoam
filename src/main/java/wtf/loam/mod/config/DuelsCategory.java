package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;

/** Settings of the Duels features. */
public final class DuelsCategory extends Category {
    public static final DuelsCategory INSTANCE = new DuelsCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(DuelsCategory.class, "duelsChatStats", "getDuelsChatStats()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(DuelsCategory.class, "duelsPerformance", "getDuelsPerformance()Z", 0))
    };
    private static final OptionGroup generalGroup = Category.groupWithDefaults(INSTANCE, "General", null, 2, null);
    private static final ToggleOption duelsChatStatsOption = OptionGroup.toggleWithDefaults(
        generalGroup, "Chat Stats", "Shows your opponent's stats in chat when a Duels game starts. Needs an API key", false, 4, null
    );
    private static final ToggleOption duelsPerformanceOption = OptionGroup.toggleWithDefaults(
        generalGroup, "Performance Mode", "Hides glyph particles in Duels games", false, 4, null
    );

    private DuelsCategory() {
        super("Duels", "Duels stats and tweaks", "sword", "Gamemodes");
    }

    public final boolean getDuelsChatStats() {
        return duelsChatStatsOption.getValue(this, PROPERTIES[0]);
    }

    public final void setDuelsChatStats(boolean value) {
        duelsChatStatsOption.setValue(this, PROPERTIES[0], value);
    }

    public final boolean getDuelsPerformance() {
        return duelsPerformanceOption.getValue(this, PROPERTIES[1]);
    }

    public final void setDuelsPerformance(boolean value) {
        duelsPerformanceOption.setValue(this, PROPERTIES[1], value);
    }
}
