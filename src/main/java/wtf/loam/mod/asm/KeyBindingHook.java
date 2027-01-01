package wtf.loam.mod.asm;

import kotlin.Unit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.KeyPressEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches KeyBinding.isPressed: posts a {@link KeyPressEvent} each time the game polls the "toggle perspective" key. */
public final class KeyBindingHook extends ClassHook {
    public static final KeyBindingHook.Companion companion = new KeyBindingHook.Companion();

    public KeyBindingHook() {
        super("net/minecraft/client/settings/KeyBinding");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // isPressed
        AsmDsl.findMethod(cn, SrgNames.map("func_151468_f()Z")).instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.aload(0);
            asm.invokeStatic(Type.getInternalName(KeyBindingHook.class), "onIsPressed", "(L" + cn.name + ";)V");
            return Unit.INSTANCE;
        }));
    }

    public static final void onIsPressed(KeyBinding key) {
        companion.onIsPressed(key);
    }

    public static final class Companion {
        Companion() {
        }

        public final void onIsPressed(KeyBinding key) {
            if (key == Minecraft.getMinecraft().gameSettings.keyBindTogglePerspective) {
                LoamMod.INSTANCE.getEventBus().post(new KeyPressEvent());
            }
        }
    }
}
