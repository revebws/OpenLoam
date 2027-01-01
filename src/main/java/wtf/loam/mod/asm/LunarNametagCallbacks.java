package wtf.loam.mod.asm;

import com.moonsworth.lunar.lib.adventure.text.Component;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ModifyNametagEvent;
import wtf.loam.mod.util.UsedByHook;

/** Called by the patched Lunar client to add a prefix and a suffix to the name above players. */
public final class LunarNametagCallbacks {
    public static final LunarNametagCallbacks INSTANCE = new LunarNametagCallbacks();

    private LunarNametagCallbacks() {
    }

    @UsedByHook
    public static final Component getNameKyori(EntityLivingBase entity, Component name) {
        if (!(entity instanceof EntityPlayer)) {
            return name;
        }

        ModifyNametagEvent event = new ModifyNametagEvent((EntityPlayer)entity, "", "");
        LoamMod.INSTANCE.getEventBus().post(event);
        Component result = name;
        if (event.getPrefix().length() > 0) {
            result = Component.text(event.getPrefix()).append(name);
        }

        if (event.getSuffix().length() > 0) {
            result = result.append(Component.text(event.getSuffix()));
        }

        return result;
    }
}
