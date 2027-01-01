package wtf.loam.mod.asm;

import kotlin.Unit;
import net.minecraft.entity.item.EntityItem;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.RenderEntityItemEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches RenderEntityItem.doRender: posts a {@link RenderEntityItemEvent}; a cancelled item on the ground is not drawn. */
public final class RenderEntityItemHook extends ClassHook {
    public static final RenderEntityItemHook.Companion companion = new RenderEntityItemHook.Companion();

    public RenderEntityItemHook() {
        super("net/minecraft/client/renderer/entity/RenderEntityItem");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // doRender
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_76986_a(Lnet/minecraft/entity/item/EntityItem;DDDFF)V"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            LabelNode notCancelled = new LabelNode();
            asm.aload(1);
            asm.invokeStatic(Type.getInternalName(RenderEntityItemHook.class), "onRenderEntityItem", "(Lnet/minecraft/entity/item/EntityItem;)Z");
            asm.ifeq(notCancelled);
            asm.returnVoid();
            asm.addInsn(notCancelled);
            asm.frameSame();
            return Unit.INSTANCE;
        }));
    }

    public static final boolean onRenderEntityItem(EntityItem entity) {
        return companion.onRenderEntityItem(entity);
    }

    public static final class Companion {
        Companion() {
        }

        public final boolean onRenderEntityItem(EntityItem entity) {
            RenderEntityItemEvent event = new RenderEntityItemEvent(entity);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.isCancelled();
        }
    }
}
