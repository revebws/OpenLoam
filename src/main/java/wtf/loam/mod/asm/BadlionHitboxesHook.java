package wtf.loam.mod.asm;

import java.util.NoSuchElementException;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.entity.Entity;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.platform.PlatformType;

/** Patches the Hitboxes mod of the Badlion client: {@code getHitboxColorForEntity} returns the colour chosen by Loam when there is one. */
public final class BadlionHitboxesHook extends ClassHook {
    public static final BadlionHitboxesHook.Companion companion = new BadlionHitboxesHook.Companion();

    public BadlionHitboxesHook() {
        super(PlatformType.Badlion, "net/badlion/client/mods/render/Hitboxes");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        MethodNode target = null;
        boolean found = false;

        for (MethodNode methodNode : cn.methods) {
            if (Intrinsics.areEqual(methodNode.name, "getHitboxColorForEntity")) {
                if (found) {
                    throw new IllegalArgumentException("Collection contains more than one matching element.");
                }

                target = methodNode;
                found = true;
            }
        }

        if (!found) {
            throw new NoSuchElementException("Collection contains no element matching the predicate.");
        }

        String colorClass = Type.getReturnType(target.desc).getInternalName();
        target.instructions.insert(AsmDsl.buildInsns(asm -> {
            // Integer color = onGetHitboxColor(entity); if (color != null) return new <colorClass>(color);
            asm.aload(0);
            asm.invokeStatic(Type.getInternalName(BadlionHitboxesHook.class), "onGetHitboxColor", "(Lnet/minecraft/entity/Entity;)Ljava/lang/Integer;");
            asm.dup();
            LabelNode noColor = new LabelNode();
            asm.ifnull(noColor);
            asm.newObject(colorClass);
            asm.dupX1();
            asm.swap();
            asm.invokeVirtual("java/lang/Integer", "intValue", "()I");
            asm.invokeSpecial(colorClass, "<init>", "(I)V");
            asm.areturn();
            asm.addInsn(noColor);
            asm.frameSame1("java/lang/Integer");
            asm.pop();
            return Unit.INSTANCE;
        }));
    }

    public static final Integer onGetHitboxColor(Entity entity) {
        return companion.onGetHitboxColor(entity);
    }

    public static final class Companion {
        Companion() {
        }

        public final Integer onGetHitboxColor(Entity entity) {
            return !LoamMod.INSTANCE.isInitialized() ? null : LoamMod.INSTANCE.getHitboxColorizer().getHitboxColor(entity);
        }
    }
}
