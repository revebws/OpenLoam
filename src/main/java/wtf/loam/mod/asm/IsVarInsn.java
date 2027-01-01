package wtf.loam.mod.asm;

import kotlin.jvm.functions.Function1;
import org.objectweb.asm.tree.VarInsnNode;

/** Keeps the instructions that read or write a local variable. */
public final class IsVarInsn implements Function1<Object, Boolean> {
    public static final IsVarInsn INSTANCE = new IsVarInsn();

    public final Boolean invoke(Object insn) {
        return insn instanceof VarInsnNode;
    }
}
