package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;

/** Settings of the Minemen Club features. */
public final class MinemenCategory extends Category {
    public static final MinemenCategory INSTANCE = new MinemenCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MinemenCategory.class, "utils", "getUtils()Z", 0))
    };
    private static final OptionGroup generalGroup = Category.groupWithDefaults(INSTANCE, "General", null, 2, null);
    private static final ToggleOption utilsOption = OptionGroup.toggleWithDefaults(
        generalGroup, "Minemen Utilities", "Shows your opponent's name, health and division in the tab overlay on Minemen Club", false, 4, null
    );

    private MinemenCategory() {
        super("Minemen", "Utilities for Minemen Club", "sword-cross", "Gamemodes");
    }

    public final boolean getUtils() {
        return utilsOption.getValue(this, PROPERTIES[0]);
    }

    public final void setUtils(boolean value) {
        utilsOption.setValue(this, PROPERTIES[0], value);
    }
}
