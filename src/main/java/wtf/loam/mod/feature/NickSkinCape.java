package wtf.loam.mod.feature;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.HashMap;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.ResourceLocation;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.GetLocationCapeEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.util.Utils;

/** Lets the user keep seeing the cape of his account while he wears the skin of a nick. */
public final class NickSkinCape {
    public static final NickSkinCape INSTANCE = new NickSkinCape();
    private static final HashMap<UUID, AtomicReference<ResourceLocation>> capes = new HashMap<>();

    private NickSkinCape() {
    }

    public final HashMap<UUID, AtomicReference<ResourceLocation>> getCapes() {
        return capes;
    }

    @Subscribe
    public final void onGetLocationCape(GetLocationCapeEvent event) {
        if (event.getLoc() == null) {
            UUID id = event.getInfo().getGameProfile().getId();
            EntityPlayerSP player = Utils.getMinecraft().thePlayer;
            if (Intrinsics.areEqual(id, player != null ? player.getUniqueID() : null) && LoamMod.INSTANCE.getConfig().isShowCapeOnNickSkin()) {
                event.setLoc(this.getOwnCape());
            }
        }
    }

    public final ResourceLocation getOwnCape() {
        GameProfile gameProfile = Utils.getMinecraft().getSession().getProfile();
        if (gameProfile.getId() == null) {
            return null;
        }

        Function1<UUID, AtomicReference<ResourceLocation>> loadCape = id -> {
            AtomicReference<ResourceLocation> cape = new AtomicReference<>(null);
            Utils.getMinecraft().getSkinManager().loadProfileTextures(gameProfile, (textureType, location, texture) -> {
                if (textureType == Type.CAPE) {
                    cape.set(location);
                }
            }, true);
            return cape;
        };
        return capes.computeIfAbsent(gameProfile.getId(), id -> loadCape.invoke(id)).get();
    }
}
