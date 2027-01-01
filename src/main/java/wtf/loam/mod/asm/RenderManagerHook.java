package wtf.loam.mod.asm;

import kotlin.Unit;
import net.minecraft.entity.Entity;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.RenderEntityEvent;
import wtf.loam.mod.event.RenderHitboxPostEvent;
import wtf.loam.mod.event.RenderHitboxPreEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches RenderManager: posts events around renderDebugBoundingBox (F3+B hitboxes) and before an entity is drawn by renderEntityStatic. */
public final class RenderManagerHook extends ClassHook {
    public static final RenderManagerHook.Companion companion = new RenderManagerHook.Companion();

    public RenderManagerHook() {
        super("net/minecraft/client/renderer/entity/RenderManager");
    }

    public final void hookRenderDebugBoundingBox(ClassNode cn) {
        // renderDebugBoundingBox
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_85094_b(Lnet/minecraft/entity/Entity;DDDFF)V"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.aload(1);
            asm.invokeStatic(Type.getInternalName(RenderManagerHook.class), "onRenderDebugBoundingBox", "(Lnet/minecraft/entity/Entity;)V");
            return Unit.INSTANCE;
        }));

        for (AbstractInsnNode insn : AsmDsl.each(methodNode.instructions)) {
            if (insn.getOpcode() == RETURN) {
                methodNode.instructions.insertBefore(insn, AsmDsl.buildInsns(asm -> {
                    asm.invokeStatic(Type.getInternalName(RenderManagerHook.class), "onRenderDebugBoundingBoxPost", "()V");
                    return Unit.INSTANCE;
                }));
            }
        }
    }

    public final void hookRenderEntityStatic(ClassNode cn) {
        // renderEntityStatic(entity, partialTicks, hideDebugBox)
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_147936_a(Lnet/minecraft/entity/Entity;FZ)Z"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            // Boolean hide = onRenderEntityStatic(...); if (hide == null) return false; hideDebugBox = hide;
            LabelNode notCancelled = new LabelNode();
            asm.aload(1);
            asm.fload(2);
            asm.iload(3);
            asm.invokeStatic(Type.getInternalName(RenderManagerHook.class), "onRenderEntityStatic", "(Lnet/minecraft/entity/Entity;FZ)Ljava/lang/Boolean;");
            asm.dup();
            asm.ifnonnull(notCancelled);
            asm.pop();
            asm.iconst0();
            asm.ireturn();
            asm.addInsn(notCancelled);
            asm.frameSame1("java/lang/Boolean");
            asm.invokeVirtual("java/lang/Boolean", "booleanValue", "()Z");
            asm.istore(3);
            return Unit.INSTANCE;
        }));
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        this.hookRenderDebugBoundingBox(cn);
        this.hookRenderEntityStatic(cn);
    }

    public static final Boolean onRenderEntityStatic(Entity entity, float partialTicks, boolean hideDebugBox) {
        return companion.onRenderEntityStatic(entity, partialTicks, hideDebugBox);
    }

    public static final void onRenderDebugBoundingBox(Entity entity) {
        companion.onRenderDebugBoundingBox(entity);
    }

    public static final void onRenderDebugBoundingBoxPost() {
        companion.onRenderDebugBoundingBoxPost();
    }

    public static final class Companion {
        Companion() {
        }

        public final Boolean onRenderEntityStatic(Entity entity, float partialTicks, boolean hideDebugBox) {
            RenderEntityEvent event = new RenderEntityEvent(entity, partialTicks, hideDebugBox);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.isCancelled() ? null : event.isHideDebugBox();
        }

        public final void onRenderDebugBoundingBox(Entity entity) {
            LoamMod.INSTANCE.getEventBus().post(new RenderHitboxPreEvent(entity));
        }

        public final void onRenderDebugBoundingBoxPost() {
            LoamMod.INSTANCE.getEventBus().post(new RenderHitboxPostEvent());
        }
    }
}
