package wtf.loam.mod.forge.asm;

import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.asm.AsmDsl;
import wtf.loam.mod.asm.ClassHook;
import wtf.loam.mod.platform.PlatformType;

/** Turns off VanillaHUD's compact tab while Loam draws the tab list. */
public class VanillaHudHook extends ClassHook {
    public VanillaHudHook() {
        super("org/polyfrost/vanillahud/VanillaHUD");
    }

    @Override
    public void transform(ClassNode classNode, PlatformType platformType) {
        MethodNode methodNode = AsmDsl.findMethod(classNode, "isForceDisableCompactTab()Z");
        methodNode.instructions.insert(new VanillaHudInsnList(this));
    }

    public static boolean hookForceDisable() {
        return LoamMod.INSTANCE.isInitialized() && LoamMod.INSTANCE.getPlayerRegistry().shouldRenderOverlay();
    }
}
