package wtf.loam.mod.asm;

import java.util.List;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.IntRange;
import net.minecraft.entity.player.EntityPlayer;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.WindowClickEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches PlayerControllerMP.windowClick: a {@link WindowClickEvent} can change the slot, button and mode of a click in a container. */
public final class PlayerControllerHook extends ClassHook {
    public static final PlayerControllerHook.Companion companion = new PlayerControllerHook.Companion();

    public PlayerControllerHook() {
        super("net/minecraft/client/multiplayer/PlayerControllerMP");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // windowClick(windowId, slotId, mouseButton, mode, player)
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_78753_a(IIIILnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.iload(2);
            asm.iload(3);
            asm.iload(4);
            asm.aload(5);
            asm.invokeStatic(Type.getInternalName(PlayerControllerHook.class), "onWindowClick", "(IIILnet/minecraft/entity/player/EntityPlayer;)Ljava/util/List;");

            // store the three ints of the list back into the arguments 2 to 4, then the player into the argument 5
            for (Pair<?, ?> indexAndVar : CollectionsKt.zip(new IntRange(0, 2), new IntRange(2, 4))) {
                int index = ((Number)indexAndVar.component1()).intValue();
                int var = ((Number)indexAndVar.component2()).intValue();
                asm.dup();
                AsmDsl.pushInt(asm, index);
                asm.invokeInterface("java/util/List", "get", "(I)Ljava/lang/Object;");
                asm.checkCast("java/lang/Integer");
                asm.invokeVirtual("java/lang/Integer", "intValue", "()I");
                asm.istore(var);
            }

            asm.iconst3();
            asm.invokeInterface("java/util/List", "get", "(I)Ljava/lang/Object;");
            asm.checkCast("net/minecraft/entity/player/EntityPlayer");
            asm.astore(5);
            return Unit.INSTANCE;
        }));
    }

    public static final List<Object> onWindowClick(int slotId, int mouseButton, int mode, EntityPlayer player) {
        return companion.onWindowClick(slotId, mouseButton, mode, player);
    }

    public static final class Companion {
        Companion() {
        }

        public final List<Object> onWindowClick(int slotId, int mouseButton, int mode, EntityPlayer player) {
            WindowClickEvent event = new WindowClickEvent(slotId, mouseButton, mode, player);
            LoamMod.INSTANCE.getEventBus().post(event);
            return CollectionsKt.listOf(event.getSlotId(), event.getMouseButton(), event.getClickMode(), event.getPlayer());
        }
    }
}
