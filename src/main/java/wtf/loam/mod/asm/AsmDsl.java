package wtf.loam.mod.asm;

import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.util.KotlinCompat;

/** Helpers used by the hooks to search bytecode and to insert instructions written with {@link CodeBuilder}. */
public final class AsmDsl {
    /** InsnList is not Iterable in the ASM version of the development client. */
    public static Iterable<AbstractInsnNode> each(InsnList instructions) {
        return () -> instructions.iterator();
    }

    public static final InsnList buildInsns(Function1<CodeBuilder, Unit> block) {
        RootCodeBuilder builder = new RootCodeBuilder();
        block.invoke(builder);
        return builder.getInsnList();
    }

    public static final void visitInsns(MethodVisitor visitor, Function1<CodeBuilder, Unit> block) {
        block.invoke(new ChildCodeBuilder(visitor));
    }

    /** Finds a method by its name directly followed by its descriptor, e.g. {@code run()V}. */
    public static final MethodNode findMethod(ClassNode classNode, String nameAndDesc) {
        MethodNode found = null;
        for (MethodNode methodNode : classNode.methods) {
            if (Intrinsics.areEqual(methodNode.name + methodNode.desc, nameAndDesc)) {
                found = methodNode;
                break;
            }
        }

        if (found == null) {
            throw new IllegalStateException(("failed to find method " + nameAndDesc + " in class " + classNode.name).toString());
        }

        return found;
    }

    /** Debugging aid: writes the class to the folder "loam-class-dumps" of the temporary directory. */
    public static final void dumpClass(ClassNode classNode) {
        try {
            ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_MAXS);
            classNode.accept(classWriter);
            String tempFolder = System.getProperty("java.io.tmpdir");
            String[] subfolders = new String[]{"loam-class-dumps"};
            Path dumpFolder = Paths.get(tempFolder, Arrays.copyOf(subfolders, subfolders.length));
            FileAttribute[] attributes = new FileAttribute[0];
            dumpFolder = Files.createDirectories(dumpFolder, Arrays.copyOf(attributes, attributes.length));
            Path classFile = dumpFolder.resolve(KotlinCompat.substringAfterLast(classNode.name, "/") + ".class");
            byte[] bytes = classWriter.toByteArray();
            OpenOption[] options = new OpenOption[0];
            Files.write(classFile, bytes, Arrays.copyOf(options, options.length));
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    /** Returns the first matching instruction among the {@code limit} instructions after this one, or null. */
    public static final AbstractInsnNode findNext(AbstractInsnNode start, int limit, Function1<AbstractInsnNode, Boolean> condition) {
        Iterator<AbstractInsnNode> following = SequencesKt.take(SequencesKt.generateSequence(start.getNext(), it -> it.getNext()), limit).iterator();

        while (following.hasNext()) {
            AbstractInsnNode insn = following.next();
            if (condition.invoke(insn)) {
                return insn;
            }
        }

        return null;
    }

    public static AbstractInsnNode findNextWithDefaults(
        AbstractInsnNode start, int limit, Function1<AbstractInsnNode, Boolean> condition, int defaultsMask, Object marker
    ) {
        if ((defaultsMask & 1) != 0) {
            limit = Integer.MAX_VALUE;
        }

        if ((defaultsMask & 2) != 0) {
            condition = it -> true;
        }

        return findNext(start, limit, condition);
    }

    /** Returns the closest matching instruction among the {@code limit} instructions before this one, or null. */
    public static final AbstractInsnNode findPrevious(AbstractInsnNode start, int limit, Function1<AbstractInsnNode, Boolean> condition) {
        Iterator<AbstractInsnNode> preceding = SequencesKt.take(SequencesKt.generateSequence(start.getPrevious(), it -> it.getPrevious()), limit)
            .iterator();

        while (preceding.hasNext()) {
            AbstractInsnNode insn = preceding.next();
            if (condition.invoke(insn)) {
                return insn;
            }
        }

        return null;
    }

    public static AbstractInsnNode findPreviousWithDefaults(
        AbstractInsnNode start, int limit, Function1<AbstractInsnNode, Boolean> condition, int defaultsMask, Object marker
    ) {
        if ((defaultsMask & 1) != 0) {
            limit = Integer.MAX_VALUE;
        }

        if ((defaultsMask & 2) != 0) {
            condition = it -> true;
        }

        return findPrevious(start, limit, condition);
    }

    /** Tests the target of a call, written {@code owner/Class.name(args)ret}. */
    public static final boolean isCallTo(MethodInsnNode insn, String call) {
        return Intrinsics.areEqual(insn.owner + '.' + insn.name + insn.desc, call);
    }

    public static final MethodInsnNode findNextCall(AbstractInsnNode start, String call, int limit) {
        Sequence<AbstractInsnNode> following = SequencesKt.take(SequencesKt.generateSequence(start.getNext(), NextInsn.INSTANCE), limit);
        Iterator<AbstractInsnNode> calls = SequencesKt.filter(following, IsCallAfterInsn.INSTANCE).iterator();

        while (calls.hasNext()) {
            MethodInsnNode insn = (MethodInsnNode)calls.next();
            if (Intrinsics.areEqual(insn.owner + '.' + insn.name + insn.desc, call)) {
                return insn;
            }
        }

        return null;
    }

    public static MethodInsnNode findNextCallWithDefaults(AbstractInsnNode start, String call, int limit, int defaultsMask, Object marker) {
        if ((defaultsMask & 2) != 0) {
            limit = Integer.MAX_VALUE;
        }

        return findNextCall(start, call, limit);
    }

    public static final MethodInsnNode findFirstCall(MethodNode methodNode, String call) {
        Sequence<AbstractInsnNode> all = SequencesKt.generateSequence(
            methodNode.instructions != null ? methodNode.instructions.getFirst() : null, it -> it.getNext()
        );
        Iterator<AbstractInsnNode> calls = SequencesKt.filter(all, IsCallInMethod.INSTANCE).iterator();

        while (calls.hasNext()) {
            MethodInsnNode insn = (MethodInsnNode)calls.next();
            if (Intrinsics.areEqual(insn.owner + '.' + insn.name + insn.desc, call)) {
                return insn;
            }
        }

        return null;
    }

    /** Pushes an int constant with the shortest instruction that can hold it. */
    public static final void pushInt(CodeBuilder asm, int value) {
        if (-1 <= value && value < 6) {
            asm.addInsn(new InsnNode(Opcodes.ICONST_0 + value));
        } else if (-128 <= value && value <= 127) {
            asm.bipush(value);
        } else if (-32768 <= value && value <= 32767) {
            asm.sipush(value);
        } else {
            asm.ldc(value);
        }
    }

    /** Inserts the code before every return instruction. */
    public static final void hookReturn(InsnList instructions, Function1<CodeBuilder, Unit> block) {
        int returnCount = 0;

        for (AbstractInsnNode insn : each(instructions)) {
            int opcode = insn.getOpcode();
            if (Opcodes.IRETURN <= opcode && opcode < Opcodes.RETURN + 1) {
                returnCount++;
                instructions.insertBefore(insn, buildInsns(block));
            }
        }

        if (returnCount <= 0) {
            throw new IllegalStateException("hookReturn found no return instruction".toString());
        }
    }

    /** Inserts the code before the last return instruction only. */
    public static final void hookLastReturn(InsnList instructions, Function1<CodeBuilder, Unit> block) {
        AbstractInsnNode insn;
        for (insn = instructions.getLast(); insn != null; insn = insn.getPrevious()) {
            int opcode = insn.getOpcode();
            if (Opcodes.IRETURN <= opcode && opcode < Opcodes.RETURN + 1) {
                break;
            }
        }

        if (insn == null) {
            throw new IllegalStateException("hookLastReturn found no return instruction".toString());
        }

        instructions.insertBefore(insn, buildInsns(block));
    }

    /**
     * Makes every (expanded) stack map frame of the method declare the arguments as live locals, so that inserted code can read
     * them anywhere. {@code argumentCount} limits how many locals are checked; null means the number of declared arguments.
     */
    public static final void ensureArgumentsInFrames(MethodNode methodNode, ClassNode classNode, Integer argumentCount) {
        boolean isStatic = (methodNode.access & Opcodes.ACC_STATIC) != 0;
        Type[] argumentTypes = Type.getArgumentTypes(methodNode.desc);
        ArrayList<Object> expectedLocals = new ArrayList<>();
        if (!isStatic) {
            expectedLocals.add(classNode.name);
        }

        for (Type type : argumentTypes) {
            switch (type.getSort()) {
                case Type.BOOLEAN:
                case Type.CHAR:
                case Type.BYTE:
                case Type.SHORT:
                case Type.INT:
                    expectedLocals.add(Opcodes.INTEGER);
                    break;
                case Type.FLOAT:
                    expectedLocals.add(Opcodes.FLOAT);
                    break;
                case Type.LONG:
                    expectedLocals.add(Opcodes.LONG);
                    break;
                case Type.DOUBLE:
                    expectedLocals.add(Opcodes.DOUBLE);
                    break;
                case Type.ARRAY:
                case Type.OBJECT:
                    expectedLocals.add(type.getInternalName());
                    break;
                default:
                    throw new IllegalStateException(("unexpected argument type: " + type).toString());
            }
        }

        int localCount = argumentCount != null ? argumentCount : argumentTypes.length;

        for (AbstractInsnNode insn : each(methodNode.instructions)) {
            if (insn instanceof FrameNode) {
                FrameNode frame = (FrameNode)insn;
                if (frame.type != Opcodes.F_NEW) {
                    throw new IllegalStateException("ensureArgumentsInFrames requires expanded frames to work".toString());
                }

                while (frame.local.size() < localCount) {
                    frame.local.add(expectedLocals.get(frame.local.size()));
                }

                for (int index = 0; index < localCount; index++) {
                    Object found = frame.local.get(index);
                    Object expected = expectedLocals.get(index);
                    if (Intrinsics.areEqual(found, Opcodes.TOP)) {
                        frame.local.set(index, expected);
                    } else if (!Intrinsics.areEqual(found, expected)) {
                        String method = classNode.name + '.' + methodNode.name + methodNode.desc;
                        throw new IllegalStateException(
                            ("Frame inconsistency detected in "
                                    + method
                                    + " at local "
                                    + index
                                    + ".\nExpected argument type: "
                                    + expected
                                    + "/Opcodes.TOP\nFound in frame: "
                                    + found
                                    + "\nThis likely indicates the local variable slot was reused for a different type.")
                                .toString()
                        );
                    }
                }
            }
        }
    }

    public static final Type[] getArgumentTypes(MethodNode methodNode) {
        return Type.getArgumentTypes(methodNode.desc);
    }

    public static final Type getReturnType(MethodNode methodNode) {
        return Type.getReturnType(methodNode.desc);
    }
}
