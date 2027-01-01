package wtf.loam.mod.asm;

import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;

/** A {@link CodeBuilder} that writes straight to a method visitor. */
final class ChildCodeBuilder extends CodeBuilder {
    private final MethodVisitor parent;

    public ChildCodeBuilder(MethodVisitor parent) {
        this.parent = parent;
    }

    @Override
    public void addInsn(AbstractInsnNode insn) {
        insn.accept(this.parent);
    }

    @Override
    public void addInsns(InsnList insns) {
        insns.accept(this.parent);
    }
}
