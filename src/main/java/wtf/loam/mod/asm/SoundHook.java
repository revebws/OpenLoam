package wtf.loam.mod.asm;

import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundEventAccessorComposite;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.CategoryVolumeEvent;
import wtf.loam.mod.event.PlaySoundEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches SoundManager: posts a cancellable {@link PlaySoundEvent} in playSound and a {@link CategoryVolumeEvent} in getSoundCategoryVolume. */
public final class SoundHook extends ClassHook {
    public static final SoundHook.Companion companion = new SoundHook.Companion();

    public SoundHook() {
        super("net/minecraft/client/audio/SoundManager");
    }

    public final void hookPlaySound(ClassNode cn) {
        // playSound
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_148611_c(Lnet/minecraft/client/audio/ISound;)V"));
        LabelNode cancelled = new LabelNode();
        Iterable<AbstractInsnNode> insns = AsmDsl.each(methodNode.instructions);
        InsnList instructions = methodNode.instructions;
        AbstractInsnNode getSoundCall = null;

        for (AbstractInsnNode insn : insns) {
            // SoundHandler.getSound
            if (insn instanceof MethodInsnNode
                && Intrinsics.areEqual(((MethodInsnNode)insn).owner, "net/minecraft/client/audio/SoundHandler")
                && Intrinsics.areEqual(
                    ((MethodInsnNode)insn).name + ((MethodInsnNode)insn).desc,
                    SrgNames.map("func_147680_a(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/client/audio/SoundEventAccessorComposite;")
                )) {
                getSoundCall = insn;
                break;
            }
        }

        instructions.insert(
            getSoundCall,
            AsmDsl.buildInsns(
                asm -> {
                    asm.dup();
                    asm.aload(1);
                    asm.invokeStatic(
                        Type.getInternalName(SoundHook.class),
                        "onPlaySound",
                        "(Lnet/minecraft/client/audio/SoundEventAccessorComposite;Lnet/minecraft/client/audio/ISound;)Z"
                    );
                    asm.ifne(cancelled);
                    return Unit.INSTANCE;
                }
            )
        );
        methodNode.instructions.add(AsmDsl.buildInsns(asm -> {
            asm.addInsn(cancelled);
            asm.frameFull(new Object[]{cn.name}, new Object[]{"java/lang/Object"});
            asm.pop();
            asm.returnVoid();
            return Unit.INSTANCE;
        }));
    }

    public final void hookCategoryVolume(ClassNode cn) {
        // getSoundCategoryVolume
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_148595_a(Lnet/minecraft/client/audio/SoundCategory;)F"));

        for (AbstractInsnNode insn : AsmDsl.each(methodNode.instructions)) {
            if (insn.getOpcode() == FRETURN) {
                methodNode.instructions.insertBefore(insn, AsmDsl.buildInsns(asm -> {
                    asm.invokeStatic(Type.getInternalName(SoundHook.class), "onCategoryVolume", "(F)F");
                    return Unit.INSTANCE;
                }));
            }
        }
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        this.hookPlaySound(cn);
        this.hookCategoryVolume(cn);
    }

    public static final boolean onPlaySound(SoundEventAccessorComposite accessor, ISound sound) {
        return companion.onPlaySound(accessor, sound);
    }

    public static final float onCategoryVolume(float volume) {
        return companion.onCategoryVolume(volume);
    }

    public static final class Companion {
        Companion() {
        }

        public final boolean onPlaySound(SoundEventAccessorComposite accessor, ISound sound) {
            if (accessor == null) {
                return false;
            }

            PlaySoundEvent event = new PlaySoundEvent(sound, accessor);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.isCancelled();
        }

        public final float onCategoryVolume(float volume) {
            CategoryVolumeEvent event = new CategoryVolumeEvent(volume);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.getVolume();
        }
    }
}
