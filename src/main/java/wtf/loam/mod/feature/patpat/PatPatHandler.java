package wtf.loam.mod.feature.patpat;

import java.util.HashMap;
import java.util.UUID;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.PreSendPacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.util.Utils;

/** Pats the entity the player looks at while the pat key is held. */
public final class PatPatHandler {
    public static final PatPatHandler INSTANCE = new PatPatHandler();
    private static final HashMap<UUID, PatAnimation> animations = new HashMap<>();

    private PatPatHandler() {
    }

    public final PatAnimation getAnimation(EntityLivingBase entity) {
        return animations.get(entity.getUniqueID());
    }

    @Subscribe
    public final void onTick(TickEvent event) {
        Function1<PatAnimation, Boolean> tickAndCheckFinished = animation -> {
            animation.tick();
            return animation.isFinished();
        };
        animations.values().removeIf(animation -> tickAndCheckFinished.invoke(animation));
        if (LoamMod.INSTANCE.getKeybindings().getPatKey().isKeyDown()
            && Utils.getMinecraft().objectMouseOver != null
            && Utils.getMinecraft().objectMouseOver.typeOfHit == MovingObjectType.ENTITY) {
            Entity entity = Utils.getMinecraft().objectMouseOver.entityHit;
            if (entity instanceof EntityLivingBase && !animations.containsKey(entity.getUniqueID())) {
                animations.put(entity.getUniqueID(), new PatAnimation());
                // swing the arm without telling the server
                Function0<?> unregister = LoamMod.INSTANCE.getEventBus().subscribe(PreSendPacketEvent.class, 0, it -> {
                    it.setCancelled(true);
                    return Unit.INSTANCE;
                });
                Utils.getMinecraft().thePlayer.swingItem();
                unregister.invoke();
            }
        }
    }
}
