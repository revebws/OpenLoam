package wtf.loam.mod.asm;

import kotlin.jvm.functions.Function1;
import org.objectweb.asm.tree.AbstractInsnNode;

/** Steps to the next instruction. */
public final class NextInsn implements Function1<AbstractInsnNode, AbstractInsnNode> {
    public static final NextInsn INSTANCE = new NextInsn();

    public final AbstractInsnNode invoke(AbstractInsnNode it) {
        return it.getNext();
    }
}
