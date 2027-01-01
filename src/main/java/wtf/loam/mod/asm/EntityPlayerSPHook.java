package wtf.loam.mod.asm;

import kotlin.Unit;
import net.minecraft.client.entity.EntityPlayerSP;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.DropItemEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches EntityPlayerSP.dropOneItem: posts a {@link DropItemEvent}; when it is cancelled nothing is dropped. */
public final class EntityPlayerSPHook extends ClassHook {
    public static final EntityPlayerSPHook.Companion companion = new EntityPlayerSPHook.Companion();

    public EntityPlayerSPHook() {
        super("net/minecraft/client/entity/EntityPlayerSP");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // dropOneItem
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_71040_bB(Z)Lnet/minecraft/entity/item/EntityItem;"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.aload(0);
            asm.iload(1);
            asm.invokeStatic(Type.getInternalName(EntityPlayerSPHook.class), "onDropItem", "(Lnet/minecraft/client/entity/EntityPlayerSP;Z)Z");
            LabelNode notCancelled = new LabelNode();
            asm.ifeq(notCancelled);
            asm.aconstNull();
            asm.areturn();
            asm.addInsn(notCancelled);
            asm.frameSame();
            return Unit.INSTANCE;
        }));
    }

    public static final boolean onDropItem(EntityPlayerSP player, boolean dropAll) {
        return companion.onDropItem(player, dropAll);
    }

    public static final class Companion {
        Companion() {
        }

        public final boolean onDropItem(EntityPlayerSP player, boolean dropAll) {
            DropItemEvent event = new DropItemEvent(player, dropAll);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.isCancelled();
        }
    }
}
