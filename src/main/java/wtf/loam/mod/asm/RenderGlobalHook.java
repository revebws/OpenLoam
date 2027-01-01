package wtf.loam.mod.asm;

import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.ranges.IntRange;
import net.minecraft.util.AxisAlignedBB;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.DrawBoundingBoxEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches RenderGlobal.drawOutlinedBoundingBox: a {@link DrawBoundingBoxEvent} can change the box and its colour, or cancel the drawing. */
public final class RenderGlobalHook extends ClassHook {
    public static final RenderGlobalHook.Companion companion = new RenderGlobalHook.Companion();

    public RenderGlobalHook() {
        super("net/minecraft/client/renderer/RenderGlobal");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // drawOutlinedBoundingBox(box, red, green, blue, alpha)
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_181563_a(Lnet/minecraft/util/AxisAlignedBB;IIII)V"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.aload(0);
            IntIterator colorVars = (IntIterator)new IntRange(1, 4).iterator();

            while (colorVars.hasNext()) {
                asm.iload(colorVars.nextInt());
            }

            asm.invokeStatic(Type.getInternalName(RenderGlobalHook.class), "getEvent", "(Lnet/minecraft/util/AxisAlignedBB;IIII)Ljava/util/List;");
            asm.dup();
            LabelNode notCancelled = new LabelNode();
            asm.ifnonnull(notCancelled);
            asm.pop();
            asm.returnVoid();
            asm.addInsn(notCancelled);
            asm.frameSame1("java/util/List");
            // store the values of the list back into the arguments
            asm.dup();
            asm.iconst0();
            asm.invokeInterface("java/util/List", "get", "(I)Ljava/lang/Object;");
            asm.checkCast("net/minecraft/util/AxisAlignedBB");
            asm.astore(0);
            IntIterator indices = (IntIterator)new IntRange(1, 4).iterator();

            while (indices.hasNext()) {
                int index = indices.nextInt();
                asm.dup();
                AsmDsl.pushInt(asm, index);
                asm.invokeInterface("java/util/List", "get", "(I)Ljava/lang/Object;");
                asm.checkCast("java/lang/Integer");
                asm.invokeVirtual("java/lang/Integer", "intValue", "()I");
                asm.istore(index);
            }

            asm.pop();
            return Unit.INSTANCE;
        }));
    }

    public static final List<Object> getEvent(AxisAlignedBB box, int red, int green, int blue, int alpha) {
        return companion.getEvent(box, red, green, blue, alpha);
    }

    public static final class Companion {
        Companion() {
        }

        public final List<Object> getEvent(AxisAlignedBB box, int red, int green, int blue, int alpha) {
            DrawBoundingBoxEvent event = new DrawBoundingBoxEvent(box, red, green, blue, alpha);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.isCancelled()
                ? null
                : CollectionsKt.listOf(
                    event.getBox(),
                    event.getRed(),
                    event.getGreen(),
                    event.getBlue(),
                    event.getAlpha()
                );
        }
    }
}
