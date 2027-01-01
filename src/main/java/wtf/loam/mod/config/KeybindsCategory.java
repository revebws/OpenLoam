package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;
import org.lwjgl.input.Keyboard;

/** The key bindings of the mod. */
public final class KeybindsCategory extends Category {
    public static final KeybindsCategory INSTANCE = new KeybindsCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(KeybindsCategory.class, "nick", "getNick()I", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(KeybindsCategory.class, "pat", "getPat()I", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(KeybindsCategory.class, "popupAccept", "getPopupAccept()I", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(KeybindsCategory.class, "popupDeny", "getPopupDeny()I", 0))
    };
    private static final OptionGroup generalGroup = Category.groupWithDefaults(INSTANCE, "General", null, 2, null);
    private static final KeybindOption nickOption = OptionGroup.keybindWithDefaults(generalGroup, "Generate Nick", null, 0, 6, null);
    private static final KeybindOption patOption = OptionGroup.keybindWithDefaults(generalGroup, "Pat", "Pats the player you are looking at", 0, 4, null);
    private static final KeybindOption popupAcceptOption = generalGroup.keybind("Accept Request", "Accepts the request shown in the request popup", Keyboard.KEY_Y);
    private static final KeybindOption popupDenyOption = generalGroup.keybind(
        "Deny Request", "Denies or dismisses the request shown in the request popup", Keyboard.KEY_N
    );

    private KeybindsCategory() {
        super("Keybinds", "Click a binding, then press a key to set it. Escape clears it", "keyboard", "General");
    }

    public final int getNick() {
        return nickOption.getValue(this, PROPERTIES[0]);
    }

    public final void setNick(int value) {
        nickOption.setValue(this, PROPERTIES[0], value);
    }

    public final int getPat() {
        return patOption.getValue(this, PROPERTIES[1]);
    }

    public final void setPat(int value) {
        patOption.setValue(this, PROPERTIES[1], value);
    }

    public final int getPopupAccept() {
        return popupAcceptOption.getValue(this, PROPERTIES[2]);
    }

    public final void setPopupAccept(int value) {
        popupAcceptOption.setValue(this, PROPERTIES[2], value);
    }

    public final int getPopupDeny() {
        return popupDenyOption.getValue(this, PROPERTIES[3]);
    }

    public final void setPopupDeny(int value) {
        popupDenyOption.setValue(this, PROPERTIES[3], value);
    }
}
