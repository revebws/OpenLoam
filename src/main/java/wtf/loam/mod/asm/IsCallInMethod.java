package wtf.loam.mod.asm;

import kotlin.jvm.functions.Function1;
import org.objectweb.asm.tree.MethodInsnNode;

/** Keeps the method calls (used by AsmDsl.findFirstCall). */
public final class IsCallInMethod implements Function1<Object, Boolean> {
    public static final IsCallInMethod INSTANCE = new IsCallInMethod();

    public final Boolean invoke(Object insn) {
        return insn instanceof MethodInsnNode;
    }
}
