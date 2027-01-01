package wtf.loam.mod.asm;

import java.util.NoSuchElementException;
import kotlin.Unit;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.util.EnumParticleTypes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.SpawnParticleEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches EffectRenderer.spawnEffectParticle: posts a {@link SpawnParticleEvent} for each new particle, which is dropped when cancelled. */
public final class EffectRendererHook extends ClassHook {
    public static final EffectRendererHook.Companion companion = new EffectRendererHook.Companion();

    public EffectRendererHook() {
        super("net/minecraft/client/particle/EffectRenderer");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // spawnEffectParticle
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_178927_a(IDDDDDD[I)Lnet/minecraft/client/particle/EntityFX;"));
        LabelNode cancelled = new LabelNode();
        Iterable<AbstractInsnNode> insns = AsmDsl.each(methodNode.instructions);
        InsnList instructions = methodNode.instructions;

        for (AbstractInsnNode insn : insns) {
            // IParticleFactory.getEntityFX
            if (insn instanceof MethodInsnNode
                && AsmDsl.isCallTo(
                    (MethodInsnNode)insn,
                    SrgNames.map("net/minecraft/client/particle/IParticleFactory.func_178902_a(ILnet/minecraft/world/World;DDDDDD[I)Lnet/minecraft/client/particle/EntityFX;")
                )) {
                instructions.insert(insn, AsmDsl.buildInsns(asm -> {
                    asm.dup();
                    asm.iload(1);
                    asm.invokeStatic(Type.getInternalName(EffectRendererHook.class), "onSpawnParticle", "(Lnet/minecraft/client/particle/EntityFX;I)Z");
                    asm.ifne(cancelled);
                    return Unit.INSTANCE;
                }));
                methodNode.instructions.add(AsmDsl.buildInsns(asm -> {
                    asm.addInsn(cancelled);
                    // the particle is still on the stack: return it without adding it to the renderer
                    asm.frameFull(new Object[]{cn.name}, new Object[]{"net/minecraft/client/particle/EntityFX"});
                    asm.areturn();
                    return Unit.INSTANCE;
                }));
                return;
            }
        }

        throw new NoSuchElementException("Collection contains no element matching the predicate.");
    }

    public static final boolean onSpawnParticle(EntityFX particle, int particleId) {
        return companion.onSpawnParticle(particle, particleId);
    }

    public static final class Companion {
        Companion() {
        }

        public final boolean onSpawnParticle(EntityFX particle, int particleId) {
            if (particle == null) {
                return false;
            }

            SpawnParticleEvent event = new SpawnParticleEvent(particle, EnumParticleTypes.getParticleFromId(particleId));
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.isCancelled();
        }
    }
}
