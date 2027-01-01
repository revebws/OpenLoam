package wtf.loam.mod.asm;

import java.util.NoSuchElementException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.IChatComponent;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/**
 * Patches RendererLivingEntity.renderName so that features can add a prefix and a suffix to the name above players.
 * Each client draws names differently, so each one has its own patch.
 */
public final class NametagHook extends ClassHook {
    public static final NametagDecorator nametagDecorator = new NametagDecorator();
    private final String entityLivingBaseClass = "net/minecraft/entity/EntityLivingBase";
    // renderName
    private final String renderNameMethod = SrgNames.map("func_177067_a(Lnet/minecraft/entity/EntityLivingBase;DDD)V");
    // EntityLivingBase.getDisplayName
    private final String getDisplayNameCall = SrgNames.map("net/minecraft/entity/EntityLivingBase.func_145748_c_()Lnet/minecraft/util/IChatComponent;");

    public NametagHook() {
        super("net/minecraft/client/renderer/entity/RendererLivingEntity");
    }

    public final void hookBadlion(ClassNode cn) {
        MethodNode methodNode = AsmDsl.findMethod(cn, this.renderNameMethod);
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.aload(1);
            asm.invokeStatic(Type.getInternalName(NametagCallbacks.class), "onRenderNamePre", "(L" + this.entityLivingBaseClass + ";)V");
            return Unit.INSTANCE;
        }));
        AsmDsl.hookReturn(methodNode.instructions, asm -> {
            asm.invokeStatic(Type.getInternalName(NametagCallbacks.class), "onRenderNamePost", "()V");
            return Unit.INSTANCE;
        });
    }

    public final void hookLunar(ClassNode cn) {
        int patchedCalls = 0;

        for (MethodNode methodNode : cn.methods) {
            for (AbstractInsnNode insn : AsmDsl.each(methodNode.instructions)) {
                if (insn instanceof MethodInsnNode
                    && Intrinsics.areEqual(((MethodInsnNode)insn).name, "bridge$getDisplayNameComponent")) {
                    methodNode.instructions.insertBefore(insn, AsmDsl.buildInsns(asm -> {
                        asm.dup();
                        return Unit.INSTANCE;
                    }));
                    methodNode.instructions
                        .insert(
                            insn,
                            AsmDsl.buildInsns(
                                asm -> {
                                    asm.swap();
                                    asm.checkCast(this.entityLivingBaseClass);
                                    asm.swap();
                                    asm.invokeStatic(
                                        Type.getInternalName(LunarNametagCallbacks.class),
                                        "getNameKyori",
                                        "(L"
                                            + this.entityLivingBaseClass
                                            + ";Lcom/moonsworth/lunar/lib/adventure/text/Component;)Lcom/moonsworth/lunar/lib/adventure/text/Component;"
                                    );
                                    return Unit.INSTANCE;
                                }
                            )
                        );
                    patchedCalls++;
                }
            }
        }

        if (patchedCalls <= 0) {
            throw new IllegalStateException("failed to find bridge$getDisplayNameComponent".toString());
        }
    }

    public final void hookForge(ClassNode cn) {
        MethodNode methodNode = AsmDsl.findMethod(cn, this.renderNameMethod);
        Iterable<AbstractInsnNode> insns = AsmDsl.each(methodNode.instructions);
        InsnList instructions = methodNode.instructions;
        AbstractInsnNode displayNameCall = null;
        boolean found = false;

        for (AbstractInsnNode insn : insns) {
            if (insn instanceof MethodInsnNode && AsmDsl.isCallTo((MethodInsnNode)insn, this.getDisplayNameCall)) {
                if (found) {
                    throw new IllegalArgumentException("Collection contains more than one matching element.");
                }

                displayNameCall = insn;
                found = true;
            }
        }

        if (!found) {
            throw new NoSuchElementException("Collection contains no element matching the predicate.");
        }

        instructions.insert(
            displayNameCall,
            AsmDsl.buildInsns(
                asm -> {
                    asm.aload(1);
                    asm.swap();
                    asm.invokeStatic(
                        this.getCallbackOwner(),
                        "getNameICC",
                        "(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/util/IChatComponent;)Lnet/minecraft/util/IChatComponent;"
                    );
                    return Unit.INSTANCE;
                }
            )
        );
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        switch (client) {
            case Forge:
                this.hookForge(cn);
                break;
            case Lunar:
                this.hookLunar(cn);
                break;
            case Badlion:
                this.hookBadlion(cn);
                break;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }

    public static final String getNameString(EntityLivingBase entity, String name) {
        return nametagDecorator.getNameString(entity, name);
    }

    public static final IChatComponent getNameICC(EntityLivingBase entity, IChatComponent name) {
        return nametagDecorator.getNameICC(entity, name);
    }
}
