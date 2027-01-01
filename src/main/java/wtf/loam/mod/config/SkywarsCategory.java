package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;

/** Settings of the Skywars features. */
public final class SkywarsCategory extends Category {
    public static final SkywarsCategory INSTANCE = new SkywarsCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(SkywarsCategory.class, "skywarsHitboxes", "getSkywarsHitboxes()Z", 0))
    };
    private static final OptionGroup generalGroup = Category.groupWithDefaults(INSTANCE, "General", null, 2, null);
    private static final ToggleOption skywarsHitboxesOption = OptionGroup.toggleWithDefaults(
        generalGroup, "Prestige Hitbox Colors", "Colors player hitboxes by Skywars prestige. Needs the Skywars overlay", false, 4, null
    );

    private SkywarsCategory() {
        super("Skywars", "Skywars tweaks", "island", "Gamemodes");
    }

    public final boolean getSkywarsHitboxes() {
        return skywarsHitboxesOption.getValue(this, PROPERTIES[0]);
    }

    public final void setSkywarsHitboxes(boolean value) {
        skywarsHitboxesOption.setValue(this, PROPERTIES[0], value);
    }
}
