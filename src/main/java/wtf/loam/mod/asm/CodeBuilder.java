package wtf.loam.mod.asm;

import java.util.Arrays;
import kotlin.Unit;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LookupSwitchInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MultiANewArrayInsnNode;
import org.objectweb.asm.tree.TableSwitchInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

/**
 * Small DSL to write bytecode: each method appends the JVM instruction it is named after.
 * The names that are Java keywords are changed: {@code newObject}, {@code goTo}, {@code instanceOf}, {@code returnVoid}.
 */
public abstract class CodeBuilder {
    public abstract void addInsn(AbstractInsnNode abstractInsnNode);

    public abstract void addInsns(InsnList insnList);

    public final void getStatic(String owner, String name, String desc) {
        this.addInsn(new FieldInsnNode(Opcodes.GETSTATIC, owner, name, desc));
    }

    public final void putStatic(String owner, String name, String desc) {
        this.addInsn(new FieldInsnNode(Opcodes.PUTSTATIC, owner, name, desc));
    }

    public final void getField(String owner, String name, String desc) {
        this.addInsn(new FieldInsnNode(Opcodes.GETFIELD, owner, name, desc));
    }

    public final void putField(String owner, String name, String desc) {
        this.addInsn(new FieldInsnNode(Opcodes.PUTFIELD, owner, name, desc));
    }

    public final void iinc(int var, int increment) {
        this.addInsn(new IincInsnNode(var, increment));
    }

    public final Unit nop() {
        this.addInsn(new InsnNode(Opcodes.NOP));
        return Unit.INSTANCE;
    }

    public final Unit aconstNull() {
        this.addInsn(new InsnNode(Opcodes.ACONST_NULL));
        return Unit.INSTANCE;
    }

    public final Unit iconstM1() {
        this.addInsn(new InsnNode(Opcodes.ICONST_M1));
        return Unit.INSTANCE;
    }

    public final Unit iconst0() {
        this.addInsn(new InsnNode(Opcodes.ICONST_0));
        return Unit.INSTANCE;
    }

    public final Unit iconst1() {
        this.addInsn(new InsnNode(Opcodes.ICONST_1));
        return Unit.INSTANCE;
    }

    public final Unit iconst2() {
        this.addInsn(new InsnNode(Opcodes.ICONST_2));
        return Unit.INSTANCE;
    }

    public final Unit iconst3() {
        this.addInsn(new InsnNode(Opcodes.ICONST_3));
        return Unit.INSTANCE;
    }

    public final Unit iconst4() {
        this.addInsn(new InsnNode(Opcodes.ICONST_4));
        return Unit.INSTANCE;
    }

    public final Unit iconst5() {
        this.addInsn(new InsnNode(Opcodes.ICONST_5));
        return Unit.INSTANCE;
    }

    public final Unit lconst0() {
        this.addInsn(new InsnNode(Opcodes.LCONST_0));
        return Unit.INSTANCE;
    }

    public final Unit lconst1() {
        this.addInsn(new InsnNode(Opcodes.LCONST_1));
        return Unit.INSTANCE;
    }

    public final Unit fconst0() {
        this.addInsn(new InsnNode(Opcodes.FCONST_0));
        return Unit.INSTANCE;
    }

    public final Unit fconst1() {
        this.addInsn(new InsnNode(Opcodes.FCONST_1));
        return Unit.INSTANCE;
    }

    public final Unit fconst2() {
        this.addInsn(new InsnNode(Opcodes.FCONST_2));
        return Unit.INSTANCE;
    }

    public final Unit dconst0() {
        this.addInsn(new InsnNode(Opcodes.DCONST_0));
        return Unit.INSTANCE;
    }

    public final Unit dconst1() {
        this.addInsn(new InsnNode(Opcodes.DCONST_1));
        return Unit.INSTANCE;
    }

    public final Unit iaload() {
        this.addInsn(new InsnNode(Opcodes.IALOAD));
        return Unit.INSTANCE;
    }

    public final Unit laload() {
        this.addInsn(new InsnNode(Opcodes.LALOAD));
        return Unit.INSTANCE;
    }

    public final Unit faload() {
        this.addInsn(new InsnNode(Opcodes.FALOAD));
        return Unit.INSTANCE;
    }

    public final Unit daload() {
        this.addInsn(new InsnNode(Opcodes.DALOAD));
        return Unit.INSTANCE;
    }

    public final Unit aaload() {
        this.addInsn(new InsnNode(Opcodes.AALOAD));
        return Unit.INSTANCE;
    }

    public final Unit baload() {
        this.addInsn(new InsnNode(Opcodes.BALOAD));
        return Unit.INSTANCE;
    }

    public final Unit caload() {
        this.addInsn(new InsnNode(Opcodes.CALOAD));
        return Unit.INSTANCE;
    }

    public final Unit saload() {
        this.addInsn(new InsnNode(Opcodes.SALOAD));
        return Unit.INSTANCE;
    }

    public final Unit iastore() {
        this.addInsn(new InsnNode(Opcodes.IASTORE));
        return Unit.INSTANCE;
    }

    public final Unit lastore() {
        this.addInsn(new InsnNode(Opcodes.LASTORE));
        return Unit.INSTANCE;
    }

    public final Unit fastore() {
        this.addInsn(new InsnNode(Opcodes.FASTORE));
        return Unit.INSTANCE;
    }

    public final Unit dastore() {
        this.addInsn(new InsnNode(Opcodes.DASTORE));
        return Unit.INSTANCE;
    }

    public final Unit aastore() {
        this.addInsn(new InsnNode(Opcodes.AASTORE));
        return Unit.INSTANCE;
    }

    public final Unit bastore() {
        this.addInsn(new InsnNode(Opcodes.BASTORE));
        return Unit.INSTANCE;
    }

    public final Unit castore() {
        this.addInsn(new InsnNode(Opcodes.CASTORE));
        return Unit.INSTANCE;
    }

    public final Unit sastore() {
        this.addInsn(new InsnNode(Opcodes.SASTORE));
        return Unit.INSTANCE;
    }

    public final Unit pop() {
        this.addInsn(new InsnNode(Opcodes.POP));
        return Unit.INSTANCE;
    }

    public final Unit pop2() {
        this.addInsn(new InsnNode(Opcodes.POP2));
        return Unit.INSTANCE;
    }

    public final Unit dup() {
        this.addInsn(new InsnNode(Opcodes.DUP));
        return Unit.INSTANCE;
    }

    public final Unit dupX1() {
        this.addInsn(new InsnNode(Opcodes.DUP_X1));
        return Unit.INSTANCE;
    }

    public final Unit dupX2() {
        this.addInsn(new InsnNode(Opcodes.DUP_X2));
        return Unit.INSTANCE;
    }

    public final Unit dup2() {
        this.addInsn(new InsnNode(Opcodes.DUP2));
        return Unit.INSTANCE;
    }

    public final Unit dup2X1() {
        this.addInsn(new InsnNode(Opcodes.DUP2_X1));
        return Unit.INSTANCE;
    }

    public final Unit dup2X2() {
        this.addInsn(new InsnNode(Opcodes.DUP2_X2));
        return Unit.INSTANCE;
    }

    public final Unit swap() {
        this.addInsn(new InsnNode(Opcodes.SWAP));
        return Unit.INSTANCE;
    }

    public final Unit iadd() {
        this.addInsn(new InsnNode(Opcodes.IADD));
        return Unit.INSTANCE;
    }

    public final Unit ladd() {
        this.addInsn(new InsnNode(Opcodes.LADD));
        return Unit.INSTANCE;
    }

    public final Unit fadd() {
        this.addInsn(new InsnNode(Opcodes.FADD));
        return Unit.INSTANCE;
    }

    public final Unit dadd() {
        this.addInsn(new InsnNode(Opcodes.DADD));
        return Unit.INSTANCE;
    }

    public final Unit isub() {
        this.addInsn(new InsnNode(Opcodes.ISUB));
        return Unit.INSTANCE;
    }

    public final Unit lsub() {
        this.addInsn(new InsnNode(Opcodes.LSUB));
        return Unit.INSTANCE;
    }

    public final Unit fsub() {
        this.addInsn(new InsnNode(Opcodes.FSUB));
        return Unit.INSTANCE;
    }

    public final Unit dsub() {
        this.addInsn(new InsnNode(Opcodes.DSUB));
        return Unit.INSTANCE;
    }

    public final Unit imul() {
        this.addInsn(new InsnNode(Opcodes.IMUL));
        return Unit.INSTANCE;
    }

    public final Unit lmul() {
        this.addInsn(new InsnNode(Opcodes.LMUL));
        return Unit.INSTANCE;
    }

    public final Unit fmul() {
        this.addInsn(new InsnNode(Opcodes.FMUL));
        return Unit.INSTANCE;
    }

    public final Unit dmul() {
        this.addInsn(new InsnNode(Opcodes.DMUL));
        return Unit.INSTANCE;
    }

    public final Unit idiv() {
        this.addInsn(new InsnNode(Opcodes.IDIV));
        return Unit.INSTANCE;
    }

    public final Unit ldiv() {
        this.addInsn(new InsnNode(Opcodes.LDIV));
        return Unit.INSTANCE;
    }

    public final Unit fdiv() {
        this.addInsn(new InsnNode(Opcodes.FDIV));
        return Unit.INSTANCE;
    }

    public final Unit ddiv() {
        this.addInsn(new InsnNode(Opcodes.DDIV));
        return Unit.INSTANCE;
    }

    public final Unit irem() {
        this.addInsn(new InsnNode(Opcodes.IREM));
        return Unit.INSTANCE;
    }

    public final Unit lrem() {
        this.addInsn(new InsnNode(Opcodes.LREM));
        return Unit.INSTANCE;
    }

    public final Unit frem() {
        this.addInsn(new InsnNode(Opcodes.FREM));
        return Unit.INSTANCE;
    }

    public final Unit drem() {
        this.addInsn(new InsnNode(Opcodes.DREM));
        return Unit.INSTANCE;
    }

    public final Unit ineg() {
        this.addInsn(new InsnNode(Opcodes.INEG));
        return Unit.INSTANCE;
    }

    public final Unit lneg() {
        this.addInsn(new InsnNode(Opcodes.LNEG));
        return Unit.INSTANCE;
    }

    public final Unit fneg() {
        this.addInsn(new InsnNode(Opcodes.FNEG));
        return Unit.INSTANCE;
    }

    public final Unit dneg() {
        this.addInsn(new InsnNode(Opcodes.DNEG));
        return Unit.INSTANCE;
    }

    public final Unit ishl() {
        this.addInsn(new InsnNode(Opcodes.ISHL));
        return Unit.INSTANCE;
    }

    public final Unit lshl() {
        this.addInsn(new InsnNode(Opcodes.LSHL));
        return Unit.INSTANCE;
    }

    public final Unit ishr() {
        this.addInsn(new InsnNode(Opcodes.ISHR));
        return Unit.INSTANCE;
    }

    public final Unit lshr() {
        this.addInsn(new InsnNode(Opcodes.LSHR));
        return Unit.INSTANCE;
    }

    public final Unit iushr() {
        this.addInsn(new InsnNode(Opcodes.IUSHR));
        return Unit.INSTANCE;
    }

    public final Unit lushr() {
        this.addInsn(new InsnNode(Opcodes.LUSHR));
        return Unit.INSTANCE;
    }

    public final Unit iand() {
        this.addInsn(new InsnNode(Opcodes.IAND));
        return Unit.INSTANCE;
    }

    public final Unit land() {
        this.addInsn(new InsnNode(Opcodes.LAND));
        return Unit.INSTANCE;
    }

    public final Unit ior() {
        this.addInsn(new InsnNode(Opcodes.IOR));
        return Unit.INSTANCE;
    }

    public final Unit lor() {
        this.addInsn(new InsnNode(Opcodes.LOR));
        return Unit.INSTANCE;
    }

    public final Unit ixor() {
        this.addInsn(new InsnNode(Opcodes.IXOR));
        return Unit.INSTANCE;
    }

    public final Unit lxor() {
        this.addInsn(new InsnNode(Opcodes.LXOR));
        return Unit.INSTANCE;
    }

    public final Unit i2l() {
        this.addInsn(new InsnNode(Opcodes.I2L));
        return Unit.INSTANCE;
    }

    public final Unit i2f() {
        this.addInsn(new InsnNode(Opcodes.I2F));
        return Unit.INSTANCE;
    }

    public final Unit i2d() {
        this.addInsn(new InsnNode(Opcodes.I2D));
        return Unit.INSTANCE;
    }

    public final Unit l2i() {
        this.addInsn(new InsnNode(Opcodes.L2I));
        return Unit.INSTANCE;
    }

    public final Unit l2f() {
        this.addInsn(new InsnNode(Opcodes.L2F));
        return Unit.INSTANCE;
    }

    public final Unit l2d() {
        this.addInsn(new InsnNode(Opcodes.L2D));
        return Unit.INSTANCE;
    }

    public final Unit f2i() {
        this.addInsn(new InsnNode(Opcodes.F2I));
        return Unit.INSTANCE;
    }

    public final Unit f2l() {
        this.addInsn(new InsnNode(Opcodes.F2L));
        return Unit.INSTANCE;
    }

    public final Unit f2d() {
        this.addInsn(new InsnNode(Opcodes.F2D));
        return Unit.INSTANCE;
    }

    public final Unit d2i() {
        this.addInsn(new InsnNode(Opcodes.D2I));
        return Unit.INSTANCE;
    }

    public final Unit d2l() {
        this.addInsn(new InsnNode(Opcodes.D2L));
        return Unit.INSTANCE;
    }

    public final Unit d2f() {
        this.addInsn(new InsnNode(Opcodes.D2F));
        return Unit.INSTANCE;
    }

    public final Unit i2b() {
        this.addInsn(new InsnNode(Opcodes.I2B));
        return Unit.INSTANCE;
    }

    public final Unit i2c() {
        this.addInsn(new InsnNode(Opcodes.I2C));
        return Unit.INSTANCE;
    }

    public final Unit i2s() {
        this.addInsn(new InsnNode(Opcodes.I2S));
        return Unit.INSTANCE;
    }

    public final Unit lcmp() {
        this.addInsn(new InsnNode(Opcodes.LCMP));
        return Unit.INSTANCE;
    }

    public final Unit fcmpl() {
        this.addInsn(new InsnNode(Opcodes.FCMPL));
        return Unit.INSTANCE;
    }

    public final Unit fcmpg() {
        this.addInsn(new InsnNode(Opcodes.FCMPG));
        return Unit.INSTANCE;
    }

    public final Unit dcmpl() {
        this.addInsn(new InsnNode(Opcodes.DCMPL));
        return Unit.INSTANCE;
    }

    public final Unit dcmpg() {
        this.addInsn(new InsnNode(Opcodes.DCMPG));
        return Unit.INSTANCE;
    }

    public final Unit ireturn() {
        this.addInsn(new InsnNode(Opcodes.IRETURN));
        return Unit.INSTANCE;
    }

    public final Unit lreturn() {
        this.addInsn(new InsnNode(Opcodes.LRETURN));
        return Unit.INSTANCE;
    }

    public final Unit freturn() {
        this.addInsn(new InsnNode(Opcodes.FRETURN));
        return Unit.INSTANCE;
    }

    public final Unit dreturn() {
        this.addInsn(new InsnNode(Opcodes.DRETURN));
        return Unit.INSTANCE;
    }

    public final Unit areturn() {
        this.addInsn(new InsnNode(Opcodes.ARETURN));
        return Unit.INSTANCE;
    }

    public final Unit returnVoid() {
        this.addInsn(new InsnNode(Opcodes.RETURN));
        return Unit.INSTANCE;
    }

    public final Unit arrayLength() {
        this.addInsn(new InsnNode(Opcodes.ARRAYLENGTH));
        return Unit.INSTANCE;
    }

    public final Unit athrow() {
        this.addInsn(new InsnNode(Opcodes.ATHROW));
        return Unit.INSTANCE;
    }

    public final Unit monitorEnter() {
        this.addInsn(new InsnNode(Opcodes.MONITORENTER));
        return Unit.INSTANCE;
    }

    public final Unit monitorExit() {
        this.addInsn(new InsnNode(Opcodes.MONITOREXIT));
        return Unit.INSTANCE;
    }

    public final void bipush(int value) {
        this.addInsn(new IntInsnNode(Opcodes.BIPUSH, value));
    }

    public final void sipush(int value) {
        this.addInsn(new IntInsnNode(Opcodes.SIPUSH, value));
    }

    public final void newArray(int arrayType) {
        this.addInsn(new IntInsnNode(Opcodes.NEWARRAY, arrayType));
    }

    public final void ldc(Object cst) {
        this.addInsn(new LdcInsnNode(cst));
    }

    public final void ifeq(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IFEQ, label));
    }

    public final void ifne(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IFNE, label));
    }

    public final void iflt(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IFLT, label));
    }

    public final void ifge(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IFGE, label));
    }

    public final void ifgt(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IFGT, label));
    }

    public final void ifle(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IFLE, label));
    }

    public final void ifIcmpeq(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IF_ICMPEQ, label));
    }

    public final void ifIcmpne(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IF_ICMPNE, label));
    }

    public final void ifIcmplt(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IF_ICMPLT, label));
    }

    public final void ifIcmpge(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IF_ICMPGE, label));
    }

    public final void ifIcmpgt(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IF_ICMPGT, label));
    }

    public final void ifIcmple(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IF_ICMPLE, label));
    }

    public final void ifAcmpeq(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IF_ACMPEQ, label));
    }

    public final void ifAcmpne(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IF_ACMPNE, label));
    }

    public final void goTo(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.GOTO, label));
    }

    public final void ifnull(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IFNULL, label));
    }

    public final void ifnonnull(LabelNode label) {
        this.addInsn(new JumpInsnNode(Opcodes.IFNONNULL, label));
    }

    public final void invokeDynamic(String name, String desc, Handle bsm, Object... bsmArgs) {
        this.addInsn(new InvokeDynamicInsnNode(name, desc, bsm, Arrays.copyOf(bsmArgs, bsmArgs.length)));
    }

    public final void invokeVirtual(String owner, String name, String desc) {
        this.addInsn(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, owner, name, desc, false));
    }

    public final void invokeSpecial(String owner, String name, String desc) {
        this.addInsn(new MethodInsnNode(Opcodes.INVOKESPECIAL, owner, name, desc, false));
    }

    public final void invokeStatic(String owner, String name, String desc) {
        this.addInsn(new MethodInsnNode(Opcodes.INVOKESTATIC, owner, name, desc, false));
    }

    public final void invokeInterface(String owner, String name, String desc) {
        this.addInsn(new MethodInsnNode(Opcodes.INVOKEINTERFACE, owner, name, desc, true));
    }

    public final void lookupSwitch(LabelNode defaultLabel, int[] keys, LabelNode[] labels) {
        this.addInsn(new LookupSwitchInsnNode(defaultLabel, keys, labels));
    }

    public final void tableSwitch(int min, int max, LabelNode defaultLabel, LabelNode... labels) {
        this.addInsn(new TableSwitchInsnNode(min, max, defaultLabel, Arrays.copyOf(labels, labels.length)));
    }

    public final void multiANewArray(String desc, int dimensions) {
        this.addInsn(new MultiANewArrayInsnNode(desc, dimensions));
    }

    public final void newObject(String type) {
        this.addInsn(new TypeInsnNode(Opcodes.NEW, type));
    }

    public final void anewArray(String type) {
        this.addInsn(new TypeInsnNode(Opcodes.ANEWARRAY, type));
    }

    public final void checkCast(String type) {
        this.addInsn(new TypeInsnNode(Opcodes.CHECKCAST, type));
    }

    public final void instanceOf(String type) {
        this.addInsn(new TypeInsnNode(Opcodes.INSTANCEOF, type));
    }

    public final void iload(int var) {
        this.addInsn(new VarInsnNode(Opcodes.ILOAD, var));
    }

    public final void lload(int var) {
        this.addInsn(new VarInsnNode(Opcodes.LLOAD, var));
    }

    public final void fload(int var) {
        this.addInsn(new VarInsnNode(Opcodes.FLOAD, var));
    }

    public final void dload(int var) {
        this.addInsn(new VarInsnNode(Opcodes.DLOAD, var));
    }

    public final void aload(int var) {
        this.addInsn(new VarInsnNode(Opcodes.ALOAD, var));
    }

    public final void istore(int var) {
        this.addInsn(new VarInsnNode(Opcodes.ISTORE, var));
    }

    public final void lstore(int var) {
        this.addInsn(new VarInsnNode(Opcodes.LSTORE, var));
    }

    public final void fstore(int var) {
        this.addInsn(new VarInsnNode(Opcodes.FSTORE, var));
    }

    public final void dstore(int var) {
        this.addInsn(new VarInsnNode(Opcodes.DSTORE, var));
    }

    public final void astore(int var) {
        this.addInsn(new VarInsnNode(Opcodes.ASTORE, var));
    }

    public final void frameNew(Object[] local, Object[] stack) {
        this.addInsn(new FrameNode(Opcodes.F_NEW, local.length, local, stack.length, stack));
    }

    public final void frameFull(Object[] local, Object[] stack) {
        this.addInsn(new FrameNode(Opcodes.F_FULL, local.length, local, stack.length, stack));
    }

    public final void frameAppend(Object... locals) {
        this.addInsn(new FrameNode(Opcodes.F_APPEND, locals.length, locals, 0, null));
    }

    public final void frameChop(int count) {
        this.addInsn(new FrameNode(Opcodes.F_CHOP, count, null, 0, null));
    }

    public final void frameSame() {
        this.addInsn(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
    }

    public final void frameSame1(Object stack) {
        this.addInsn(new FrameNode(Opcodes.F_SAME1, 0, null, 1, new Object[]{stack}));
    }
}
