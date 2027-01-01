package wtf.loam.mod.asm;

import kotlin.jvm.functions.Function1;
import org.objectweb.asm.tree.AbstractInsnNode;

/** Steps to the previous instruction. */
public final class PreviousInsn implements Function1<AbstractInsnNode, AbstractInsnNode> {
    public static final PreviousInsn INSTANCE = new PreviousInsn();

    public final AbstractInsnNode invoke(AbstractInsnNode it) {
        return it.getPrevious();
    }
}
