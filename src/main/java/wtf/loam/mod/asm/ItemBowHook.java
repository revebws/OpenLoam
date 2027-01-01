package wtf.loam.mod.asm;

import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.BowReleaseEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches ItemBow.onPlayerStoppedUsing: posts a {@link BowReleaseEvent} when the player releases the bow. */
public final class ItemBowHook extends ClassHook {
    public static final ItemBowHook.Companion companion = new ItemBowHook.Companion();

    public ItemBowHook() {
        super("net/minecraft/item/ItemBow");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // onPlayerStoppedUsing
        MethodNode methodNode = AsmDsl.findMethod(
            cn, SrgNames.map("func_77615_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;I)V")
        );
        Iterable<AbstractInsnNode> insns = AsmDsl.each(methodNode.instructions);
        InsnList instructions = methodNode.instructions;
        AbstractInsnNode durationCall = null;

        for (AbstractInsnNode insn : insns) {
            // getMaxItemUseDuration
            if (insn instanceof MethodInsnNode
                && Intrinsics.areEqual(((MethodInsnNode)insn).owner, cn.name)
                && Intrinsics.areEqual(((MethodInsnNode)insn).name + ((MethodInsnNode)insn).desc, SrgNames.map("func_77626_a(Lnet/minecraft/item/ItemStack;)I"))) {
                durationCall = insn;
                break;
            }
        }

        instructions.insert(durationCall, AsmDsl.buildInsns(asm -> {
            asm.invokeStatic(Type.getInternalName(ItemBowHook.class), "onPlayerStoppedUsing", "()V");
            return Unit.INSTANCE;
        }));
    }

    public static final void onPlayerStoppedUsing() {
        companion.onPlayerStoppedUsing();
    }

    public static final class Companion {
        Companion() {
        }

        public final void onPlayerStoppedUsing() {
            LoamMod.INSTANCE.getEventBus().post(new BowReleaseEvent());
        }
    }
}
