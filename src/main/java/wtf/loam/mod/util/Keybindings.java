package wtf.loam.mod.util;

import net.minecraft.client.settings.KeyBinding;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ConfigSavedEvent;
import wtf.loam.mod.event.Subscribe;

/** The hidden key bindings of the mod, whose keys come from the config. */
public final class Keybindings {
    private final KeyBinding nickKey = new KeyBinding("", 0, "key.categories.misc");
    private final KeyBinding patKey = new KeyBinding("", 0, "key.categories.misc");
    private final KeyBinding popupAcceptKey = new KeyBinding("", 0, "key.categories.misc");
    private final KeyBinding popupDenyKey = new KeyBinding("", 0, "key.categories.misc");

    public Keybindings() {
        this.updateKeyCodes();
    }

    public final KeyBinding getNickKey() {
        return this.nickKey;
    }

    public final KeyBinding getPatKey() {
        return this.patKey;
    }

    public final KeyBinding getPopupAcceptKey() {
        return this.popupAcceptKey;
    }

    public final KeyBinding getPopupDenyKey() {
        return this.popupDenyKey;
    }

    private final void updateKeyCodes() {
        this.nickKey.setKeyCode(LoamMod.INSTANCE.getConfig().getNickKeyCode());
        this.patKey.setKeyCode(LoamMod.INSTANCE.getConfig().getPatKeyCode());
        this.popupAcceptKey.setKeyCode(LoamMod.INSTANCE.getConfig().getPopupAcceptKeyCode());
        this.popupDenyKey.setKeyCode(LoamMod.INSTANCE.getConfig().getPopupDenyKeyCode());
        KeyBinding.resetKeyBindingArrayAndHash();
    }

    @Subscribe
    public final void onConfigSaved(ConfigSavedEvent e) {
        this.updateKeyCodes();
    }
}
