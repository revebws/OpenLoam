package wtf.loam.mod.config;

import java.util.Locale;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.IntRange;
import kotlin.reflect.KProperty;

/** Settings of the Bedwars features. */
public final class BedwarsCategory extends Category {
    public static final BedwarsCategory INSTANCE = new BedwarsCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "autoWho", "getAutoWho()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "partyGameStats", "getPartyGameStats()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "bedwarsTeamStats", "getBedwarsTeamStats()Z", 0)),
        Reflection.mutableProperty1(
            new MutablePropertyReference1Impl(BedwarsCategory.class, "bedwarsTeamStatsMode", "getBedwarsTeamStatsMode()Lwtf/loam/mod/config/TeamStatsMode;", 0)
        ),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "bedwarsTeamStatsMinFkdr", "getBedwarsTeamStatsMinFkdr()I", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "bedwarsTeamStatsMinWs", "getBedwarsTeamStatsMinWs()I", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "missingTrapReminder", "getMissingTrapReminder()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "bedDisconnectTimer", "getBedDisconnectTimer()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "middleClickInBedwarsGuis", "getMiddleClickInBedwarsGuis()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "blockDropProtection", "getBlockDropProtection()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "bedwarsHitboxes", "getBedwarsHitboxes()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "removeParticles", "getRemoveParticles()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(BedwarsCategory.class, "miningFatigueExpiry", "getMiningFatigueExpiry()Z", 0))
    };
    private static final OptionGroup statsGroup = Category.groupWithDefaults(INSTANCE, "Stats", null, 2, null);
    private static final ToggleOption autoWhoOption = OptionGroup.toggleWithDefaults(
        statsGroup, "Auto Who", "Runs /who when a Bedwars game starts", false, 4, null
    );
    private static final ToggleOption partyGameStatsOption = OptionGroup.toggleWithDefaults(
        statsGroup, "Party Game Stats", "Sends your kills, finals and beds to party chat when a Bedwars game ends", false, 4, null
    );
    private static final ToggleOption bedwarsTeamStatsOption = OptionGroup.toggleWithDefaults(
        statsGroup, "Enemy Team Stats", "Posts each enemy team's stats to party chat when a Bedwars game starts, highest FKDR first", false, 4, null
    );
    private static final Option<TeamStatsMode> bedwarsTeamStatsModeOption = OptionGroup.choiceWithDefaults(
            statsGroup, "Stat Mode", "Shows each team's stats as a total or an average", TeamStatsMode.TOTAL, TeamStatsMode.getEnumEntries(), (Function1<TeamStatsMode, String>)it -> {
                String name = it.name().toLowerCase(Locale.ROOT);
                return name.length() > 0
                    ? new StringBuilder().append(String.valueOf(name.charAt(0)).toUpperCase(Locale.ROOT)).append(name.substring(1)).toString()
                    : name;
            }, (Function1<TeamStatsMode, String>)it -> it.name(), null, 64, null
        )
        .visibleWhen(() -> INSTANCE.getBedwarsTeamStats());
    private static final Option<Integer> bedwarsTeamStatsMinFkdrOption = OptionGroup.sliderWithDefaults(
            statsGroup, "Min FKDR", "Hides enemy teams below this FKDR. Set to 0 to post every team", 0, new IntRange(0, 30), 0, 16, null
        )
        .visibleWhen(() -> INSTANCE.getBedwarsTeamStats());
    private static final Option<Integer> bedwarsTeamStatsMinWsOption = statsGroup.slider(
            "Min Winstreak", "Also keeps a team with this winstreak or higher, even when its FKDR is low, and shows the streak", 0, new IntRange(0, 200), 5
        )
        .visibleWhen(() -> INSTANCE.getBedwarsTeamStats());
    private static final OptionGroup remindersGroup = Category.groupWithDefaults(INSTANCE, "Reminders", null, 2, null);
    private static final ToggleOption missingTrapReminderOption = OptionGroup.toggleWithDefaults(
        remindersGroup, "Missing Trap Reminder", "Reminds you to buy a new trap 30 seconds after one is triggered", false, 4, null
    );
    private static final ToggleOption bedDisconnectTimerOption = OptionGroup.toggleWithDefaults(
        remindersGroup, "Bed Disconnect Timer", "Shows how long a fully disconnected team has left to rejoin, on the sidebar and in the overlay", false, 4, null
    );
    private static final OptionGroup utilitiesGroup = Category.groupWithDefaults(INSTANCE, "Utilities", null, 2, null);
    private static final ToggleOption middleClickInBedwarsGuisOption = OptionGroup.toggleWithDefaults(
        utilitiesGroup, "Middle Click in Menus", "Turns left clicks into middle clicks in Bedwars menus", false, 4, null
    );
    private static final ToggleOption blockDropProtectionOption = OptionGroup.toggleWithDefaults(
        utilitiesGroup, "Bow Drop Protection", "Stops you from dropping your bow in Bedwars", false, 4, null
    );
    private static final ToggleOption bedwarsHitboxesOption = OptionGroup.toggleWithDefaults(utilitiesGroup, "Team Hitbox Colors", null, false, 6, null);
    private static final ToggleOption removeParticlesOption = OptionGroup.toggleWithDefaults(
        utilitiesGroup, "Remove Particles", "Removes particles from glyphs and sponges", false, 4, null
    );
    private static final NotifierGroup magicMilkTimer = new NotifierGroup(Category.groupWithDefaults(INSTANCE, "Magic Milk Timer", null, 2, null), "note.pling");
    private static final NotifierGroup jumpBoostReminder = new NotifierGroup(
        Category.groupWithDefaults(INSTANCE, "Jump Boost Reminder", null, 2, null), "mob.rabbit.death"
    );
    private static final OptionGroup miningFatigueGroup = Category.groupWithDefaults(INSTANCE, "Mining Fatigue Notifier", null, 2, null);
    private static final NotifierGroup miningFatigueNotifier = new NotifierGroup(miningFatigueGroup, "note.pling");
    private static final ToggleOption miningFatigueExpiryOption = miningFatigueGroup.toggle(
        "Notify Before Expiry", "Also warns you shortly before mining fatigue wears off", true
    );
    private static final NotifierGroup outOfArrowsReminder = new NotifierGroup(Category.groupWithDefaults(INSTANCE, "Out of Arrows Reminder", null, 2, null), "random.bow");

    private BedwarsCategory() {
        super("Bedwars", "Bedwars stats and tweaks", "bed", "Gamemodes");
    }

    public final boolean getAutoWho() {
        return autoWhoOption.getValue(this, PROPERTIES[0]);
    }

    public final void setAutoWho(boolean value) {
        autoWhoOption.setValue(this, PROPERTIES[0], value);
    }

    public final boolean getPartyGameStats() {
        return partyGameStatsOption.getValue(this, PROPERTIES[1]);
    }

    public final void setPartyGameStats(boolean value) {
        partyGameStatsOption.setValue(this, PROPERTIES[1], value);
    }

    public final boolean getBedwarsTeamStats() {
        return bedwarsTeamStatsOption.getValue(this, PROPERTIES[2]);
    }

    public final void setBedwarsTeamStats(boolean value) {
        bedwarsTeamStatsOption.setValue(this, PROPERTIES[2], value);
    }

    public final TeamStatsMode getBedwarsTeamStatsMode() {
        return bedwarsTeamStatsModeOption.getValue(this, PROPERTIES[3]);
    }

    public final void setBedwarsTeamStatsMode(TeamStatsMode value) {
        bedwarsTeamStatsModeOption.setValue(this, PROPERTIES[3], value);
    }

    public final int getBedwarsTeamStatsMinFkdr() {
        return ((Number)bedwarsTeamStatsMinFkdrOption.getValue(this, PROPERTIES[4])).intValue();
    }

    public final void setBedwarsTeamStatsMinFkdr(int value) {
        bedwarsTeamStatsMinFkdrOption.setValue(this, PROPERTIES[4], value);
    }

    public final int getBedwarsTeamStatsMinWs() {
        return ((Number)bedwarsTeamStatsMinWsOption.getValue(this, PROPERTIES[5])).intValue();
    }

    public final void setBedwarsTeamStatsMinWs(int value) {
        bedwarsTeamStatsMinWsOption.setValue(this, PROPERTIES[5], value);
    }

    public final boolean getMissingTrapReminder() {
        return missingTrapReminderOption.getValue(this, PROPERTIES[6]);
    }

    public final void setMissingTrapReminder(boolean value) {
        missingTrapReminderOption.setValue(this, PROPERTIES[6], value);
    }

    public final boolean getBedDisconnectTimer() {
        return bedDisconnectTimerOption.getValue(this, PROPERTIES[7]);
    }

    public final void setBedDisconnectTimer(boolean value) {
        bedDisconnectTimerOption.setValue(this, PROPERTIES[7], value);
    }

    public final boolean getMiddleClickInBedwarsGuis() {
        return middleClickInBedwarsGuisOption.getValue(this, PROPERTIES[8]);
    }

    public final void setMiddleClickInBedwarsGuis(boolean value) {
        middleClickInBedwarsGuisOption.setValue(this, PROPERTIES[8], value);
    }

    public final boolean getBlockDropProtection() {
        return blockDropProtectionOption.getValue(this, PROPERTIES[9]);
    }

    public final void setBlockDropProtection(boolean value) {
        blockDropProtectionOption.setValue(this, PROPERTIES[9], value);
    }

    public final boolean getBedwarsHitboxes() {
        return bedwarsHitboxesOption.getValue(this, PROPERTIES[10]);
    }

    public final void setBedwarsHitboxes(boolean value) {
        bedwarsHitboxesOption.setValue(this, PROPERTIES[10], value);
    }

    public final boolean getRemoveParticles() {
        return removeParticlesOption.getValue(this, PROPERTIES[11]);
    }

    public final void setRemoveParticles(boolean value) {
        removeParticlesOption.setValue(this, PROPERTIES[11], value);
    }

    public final NotifierGroup getMagicMilkTimer() {
        return magicMilkTimer;
    }

    public final NotifierGroup getJumpBoostReminder() {
        return jumpBoostReminder;
    }

    public final NotifierGroup getMiningFatigueNotifier() {
        return miningFatigueNotifier;
    }

    public final boolean getMiningFatigueExpiry() {
        return miningFatigueExpiryOption.getValue(this, PROPERTIES[12]);
    }

    public final void setMiningFatigueExpiry(boolean value) {
        miningFatigueExpiryOption.setValue(this, PROPERTIES[12], value);
    }

    public final NotifierGroup getOutOfArrowsReminder() {
        return outOfArrowsReminder;
    }
}
