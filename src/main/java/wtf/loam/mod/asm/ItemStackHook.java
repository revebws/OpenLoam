package wtf.loam.mod.asm;

import kotlin.Unit;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches ItemStack.onItemUseFinish: posts an {@link wtf.loam.mod.event.ItemUseFinishEvent} when a player has finished eating or drinking. */
public final class ItemStackHook extends ClassHook {
    public static final ItemStackCallbacks itemStackCallbacks = new ItemStackCallbacks();

    public ItemStackHook() {
        super("net/minecraft/item/ItemStack");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // onItemUseFinish
        MethodNode methodNode = AsmDsl.findMethod(
            cn, SrgNames.map("func_77950_b(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;")
        );

        for (AbstractInsnNode insn : AsmDsl.each(methodNode.instructions)) {
            if (insn.getOpcode() == ARETURN) {
                methodNode.instructions
                    .insertBefore(
                        insn,
                        AsmDsl.buildInsns(
                            asm -> {
                                asm.dup();
                                asm.aload(0);
                                asm.aload(2);
                                asm.invokeStatic(
                                    Type.getInternalName(ItemStackHook.class),
                                    "onItemUseFinish",
                                    "(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;)V"
                                );
                                return Unit.INSTANCE;
                            }
                        )
                    );
            }
        }
    }

    public static final void onItemUseFinish(ItemStack newItem, ItemStack oldItem, EntityPlayer player) {
        itemStackCallbacks.onItemUseFinish(newItem, oldItem, player);
    }
}
