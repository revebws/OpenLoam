package wtf.loam.mod.feature.overlay;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import kotlin.jvm.functions.Function0;
import wtf.loam.mod.util.Utils;

/** Requests the skin properties of a player profile from the session server. */
final class ProfileTexturesRequest implements Function0<GameProfile> {
    final UUID uuid;
    final String name;

    ProfileTexturesRequest(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

    public final GameProfile invoke() {
        return Utils.getMinecraft().getSessionService().fillProfileProperties(new GameProfile(this.uuid, this.name), false);
    }
}
