package wtf.loam.mod.asm;

import kotlin.Pair;
import kotlin.TuplesKt;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ModifyNametagEvent;

/** Callbacks of {@link NametagHook}: add the prefix and suffix given by a {@link ModifyNametagEvent} to the name of a player. */
public final class NametagDecorator {
    NametagDecorator() {
    }

    private final Pair<String, String> requestPrefixAndSuffix(EntityPlayer player) {
        ModifyNametagEvent event = new ModifyNametagEvent(player, "", "");
        LoamMod.INSTANCE.getEventBus().post(event);
        return TuplesKt.to(event.getPrefix(), event.getSuffix());
    }

    public final String getNameString(EntityLivingBase entity, String name) {
        if (!(entity instanceof EntityPlayer)) {
            return name;
        }

        Pair<String, String> prefixAndSuffix = this.requestPrefixAndSuffix((EntityPlayer)entity);
        String prefix = prefixAndSuffix.component1();
        String suffix = prefixAndSuffix.component2();
        return prefix + name + suffix;
    }

    public final IChatComponent getNameICC(EntityLivingBase entity, IChatComponent name) {
        if (!(entity instanceof EntityPlayer)) {
            return name;
        }

        Pair<String, String> prefixAndSuffix = this.requestPrefixAndSuffix((EntityPlayer)entity);
        String prefix = prefixAndSuffix.component1();
        return this.addPrefixAndSuffix(name, prefix, prefixAndSuffix.component2());
    }

    public final IChatComponent addPrefixAndSuffix(IChatComponent name, String prefix, String suffix) {
        if (prefix.length() > 0) {
            IChatComponent result = new ChatComponentText(prefix).appendSibling(name);
            if (suffix.length() > 0) {
                result.appendText(suffix);
            }

            return result;
        } else {
            return suffix.length() == 0 ? name : name.createCopy().appendText(suffix);
        }
    }
}
