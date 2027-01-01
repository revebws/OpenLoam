package wtf.loam.mod.asm;

import kotlin.jvm.functions.Function1;
import org.objectweb.asm.tree.MethodInsnNode;

/** Keeps the method calls (used by AsmDsl.findNextCall). */
public final class IsCallAfterInsn implements Function1<Object, Boolean> {
    public static final IsCallAfterInsn INSTANCE = new IsCallAfterInsn();

    public final Boolean invoke(Object insn) {
        return insn instanceof MethodInsnNode;
    }
}
