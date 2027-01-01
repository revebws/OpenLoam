package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;

/** Settings of the cheat detection: which checks run and how flags are announced. */
public final class AntiCheatCategory extends Category {
    public static final AntiCheatCategory INSTANCE = new AntiCheatCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(AntiCheatCategory.class, "autoBlock", "getAutoBlock()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(AntiCheatCategory.class, "noSlow", "getNoSlow()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(AntiCheatCategory.class, "legitScaffold", "getLegitScaffold()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(AntiCheatCategory.class, "scaffold", "getScaffold()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(AntiCheatCategory.class, "playSound", "getPlaySound()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(AntiCheatCategory.class, "sound", "getSound()Ljava/lang/String;", 0))
    };
    private static final OptionGroup checksGroup = Category.groupWithDefaults(INSTANCE, "Checks", null, 2, null);
    private static final ToggleOption autoBlockOption = OptionGroup.toggleWithDefaults(checksGroup, "Auto Block", null, false, 6, null);
    private static final ToggleOption noSlowOption = OptionGroup.toggleWithDefaults(checksGroup, "No Slow", null, false, 6, null);
    private static final ToggleOption legitScaffoldOption = OptionGroup.toggleWithDefaults(checksGroup, "Legit Scaffold", null, false, 6, null);
    private static final ToggleOption scaffoldOption = OptionGroup.toggleWithDefaults(checksGroup, "Scaffold", null, false, 6, null);
    private static final OptionGroup alertsGroup = Category.groupWithDefaults(INSTANCE, "Alerts", null, 2, null);
    private static final ToggleOption playSoundOption = OptionGroup.toggleWithDefaults(alertsGroup, "Play Sound on Flag", null, false, 6, null);
    private static final Option<String> soundOption = alertsGroup.sound("Flag Sound", "Minecraft sound name to play, for example note.pling", "note.pling")
        .enabledWhen(() -> INSTANCE.getPlaySound());

    private AntiCheatCategory() {
        super("AntiCheat", "Flags suspicious player behavior", "shield-alert", "General");
    }

    public final boolean getAutoBlock() {
        return autoBlockOption.getValue(this, PROPERTIES[0]);
    }

    public final void setAutoBlock(boolean value) {
        autoBlockOption.setValue(this, PROPERTIES[0], value);
    }

    public final boolean getNoSlow() {
        return noSlowOption.getValue(this, PROPERTIES[1]);
    }

    public final void setNoSlow(boolean value) {
        noSlowOption.setValue(this, PROPERTIES[1], value);
    }

    public final boolean getLegitScaffold() {
        return legitScaffoldOption.getValue(this, PROPERTIES[2]);
    }

    public final void setLegitScaffold(boolean value) {
        legitScaffoldOption.setValue(this, PROPERTIES[2], value);
    }

    public final boolean getScaffold() {
        return scaffoldOption.getValue(this, PROPERTIES[3]);
    }

    public final void setScaffold(boolean value) {
        scaffoldOption.setValue(this, PROPERTIES[3], value);
    }

    public final boolean getPlaySound() {
        return playSoundOption.getValue(this, PROPERTIES[4]);
    }

    public final void setPlaySound(boolean value) {
        playSoundOption.setValue(this, PROPERTIES[4], value);
    }

    public final String getSound() {
        return soundOption.getValue(this, PROPERTIES[5]);
    }

    public final void setSound(String value) {
        soundOption.setValue(this, PROPERTIES[5], value);
    }
}
