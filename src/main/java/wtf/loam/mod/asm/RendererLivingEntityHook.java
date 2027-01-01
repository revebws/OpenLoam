package wtf.loam.mod.asm;

import kotlin.Unit;
import net.minecraft.entity.EntityLivingBase;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.EventBus;
import wtf.loam.mod.event.RenderLivingPostEvent;
import wtf.loam.mod.event.RenderLivingPreEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/**
 * Patches RendererLivingEntity.doRender: posts {@link RenderLivingPreEvent} and {@link RenderLivingPostEvent} around the drawing of
 * a living entity. The arguments are kept in static fields for the second event.
 */
public final class RendererLivingEntityHook extends ClassHook {
    public static final RendererLivingEntityHook.Companion companion = new RendererLivingEntityHook.Companion();
    private static EntityLivingBase entity;
    private static double x;
    private static double y;
    private static double z;
    private static float partialTicks;

    public RendererLivingEntityHook() {
        super("net/minecraft/client/renderer/entity/RendererLivingEntity");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // doRender(entity, x, y, z, entityYaw, partialTicks)
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_76986_a(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.aload(1);
            asm.fload(9);
            asm.dload(2);
            asm.dload(4);
            asm.dload(6);
            asm.invokeStatic(this.getCallbackOwner(), "onRender", "(Lnet/minecraft/entity/EntityLivingBase;FDDD)V");
            return Unit.INSTANCE;
        }));
        AsmDsl.hookReturn(methodNode.instructions, asm -> {
            asm.invokeStatic(this.getCallbackOwner(), "onRenderPost", "()V");
            return Unit.INSTANCE;
        });
    }

    public static final void onRender(EntityLivingBase entity, float partialTicks, double x, double y, double z) {
        companion.onRender(entity, partialTicks, x, y, z);
    }

    public static final void onRenderPost() {
        companion.onRenderPost();
    }

    public static final EntityLivingBase getEntity() {
        return entity;
    }

    public static final void setEntity(EntityLivingBase value) {
        entity = value;
    }

    public static final double getX() {
        return x;
    }

    public static final void setX(double value) {
        x = value;
    }

    public static final double getY() {
        return y;
    }

    public static final void setY(double value) {
        y = value;
    }

    public static final double getZ() {
        return z;
    }

    public static final void setZ(double value) {
        z = value;
    }

    public static final float getPartialTicks() {
        return partialTicks;
    }

    public static final void setPartialTicks(float value) {
        partialTicks = value;
    }

    public static final class Companion {
        Companion() {
        }

        public final EntityLivingBase getEntity() {
            return RendererLivingEntityHook.getEntity();
        }

        public final void setEntity(EntityLivingBase value) {
            RendererLivingEntityHook.setEntity(value);
        }

        public final double getX() {
            return RendererLivingEntityHook.getX();
        }

        public final void setX(double value) {
            RendererLivingEntityHook.setX(value);
        }

        public final double getY() {
            return RendererLivingEntityHook.getY();
        }

        public final void setY(double value) {
            RendererLivingEntityHook.setY(value);
        }

        public final double getZ() {
            return RendererLivingEntityHook.getZ();
        }

        public final void setZ(double value) {
            RendererLivingEntityHook.setZ(value);
        }

        public final float getPartialTicks() {
            return RendererLivingEntityHook.getPartialTicks();
        }

        public final void setPartialTicks(float value) {
            RendererLivingEntityHook.setPartialTicks(value);
        }

        public final void onRender(EntityLivingBase entity, float partialTicks, double x, double y, double z) {
            this.setEntity(entity);
            this.setX(x);
            this.setY(y);
            this.setZ(z);
            this.setPartialTicks(partialTicks);
            LoamMod.INSTANCE.getEventBus().post(new RenderLivingPreEvent(entity, this.getPartialTicks(), x, y, z));
        }

        public final void onRenderPost() {
            EventBus eventBus = LoamMod.INSTANCE.getEventBus();
            eventBus.post(new RenderLivingPostEvent(this.getEntity(), this.getPartialTicks(), this.getX(), this.getY(), this.getZ()));
            this.setEntity(null);
        }
    }
}
