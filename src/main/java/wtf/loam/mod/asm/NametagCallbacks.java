package wtf.loam.mod.asm;

import kotlin.Pair;
import kotlin.TuplesKt;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ModifyNametagEvent;
import wtf.loam.mod.util.UsedByHook;

/** Called by the patched Badlion client: prepares the modified name of a player before it is drawn. */
public final class NametagCallbacks {
    public static final NametagCallbacks INSTANCE = new NametagCallbacks();
    // the component and its formatted text; null when the name is not modified
    private static Pair<IChatComponent, String> modifiedName;

    private NametagCallbacks() {
    }

    public final Pair<IChatComponent, String> getModifiedName() {
        return modifiedName;
    }

    public final void setModifiedName(Pair<IChatComponent, String> value) {
        modifiedName = value;
    }

    @UsedByHook
    public static final void onRenderNamePre(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) {
            ModifyNametagEvent event = new ModifyNametagEvent((EntityPlayer)entity, "", "");
            LoamMod.INSTANCE.getEventBus().post(event);
            if (event.getPrefix().length() != 0 || event.getSuffix().length() != 0) {
                IChatComponent name = NametagHook.nametagDecorator
                    .addPrefixAndSuffix(entity.getDisplayName(), event.getPrefix(), event.getSuffix());
                modifiedName = TuplesKt.to(name, name.getFormattedText());
            }
        }
    }

    @UsedByHook
    public static final void onRenderNamePost() {
        modifiedName = null;
    }

    @UsedByHook
    public static final IChatComponent getModifiedComponent() {
        return modifiedName != null ? modifiedName.getFirst() : null;
    }

    @UsedByHook
    public static final String getModifiedString() {
        return modifiedName != null ? modifiedName.getSecond() : null;
    }
}
