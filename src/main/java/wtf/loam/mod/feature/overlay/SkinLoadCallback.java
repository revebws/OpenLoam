package wtf.loam.mod.feature.overlay;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import wtf.loam.mod.util.Utils;

/** Loads the skin of a fetched profile and stores it in the player data. */
final class SkinLoadCallback implements Function1<GameProfile, Unit> {
    final PlayerData playerData;

    SkinLoadCallback(PlayerData playerData) {
        this.playerData = playerData;
    }

    public final Unit invoke(GameProfile gameProfile) {
        Utils.getMinecraft().getSkinManager().loadProfileTextures(gameProfile, (textureType, resourceLocation, minecraftProfileTexture) -> {
            if (textureType == Type.SKIN) {
                this.playerData.setSkin(resourceLocation);
            }
        }, false);
        return Unit.INSTANCE;
    }
}
