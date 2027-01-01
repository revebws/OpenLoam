package wtf.loam.mod.asm;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;

/** A {@link CodeBuilder} that collects the instructions in a list. */
final class RootCodeBuilder extends CodeBuilder {
    private final InsnList insnList = new InsnList();

    public RootCodeBuilder() {
    }

    public final InsnList getInsnList() {
        return this.insnList;
    }

    @Override
    public void addInsn(AbstractInsnNode insn) {
        this.insnList.add(insn);
    }

    @Override
    public void addInsns(InsnList insns) {
        this.insnList.add(insns);
    }
}
