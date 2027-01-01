package wtf.loam.mod.forge.asm;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;

/** Bytecode of {@code if (VanillaHudHook.hookForceDisable()) return true;}. */
class VanillaHudInsnList extends InsnList {
    final VanillaHudHook vanillaHudHook;

    VanillaHudInsnList(VanillaHudHook vanillaHudHook) {
        this.vanillaHudHook = vanillaHudHook;
        LabelNode labelNode = new LabelNode();
        this.add(new MethodInsnNode(Opcodes.INVOKESTATIC, Type.getInternalName(VanillaHudHook.class), "hookForceDisable", "()Z", false));
        this.add(new JumpInsnNode(Opcodes.IFEQ, labelNode));
        this.add(new InsnNode(Opcodes.ICONST_1));
        this.add(new InsnNode(Opcodes.IRETURN));
        this.add(labelNode);
        this.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
    }
}
