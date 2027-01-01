package wtf.loam.mod.util;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.encoding.Base64;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonKt;
import wtf.loam.mod.Loam;

/** Finds the real owner of a skin from the signed textures of a profile. */
public final class SkinTextures {
    public static final SkinTextures INSTANCE = new SkinTextures();
    private static final Json json = JsonKt.Json(Json.Default, builder -> {
        builder.setIgnoreUnknownKeys(true);
        return Unit.INSTANCE;
    });

    private SkinTextures() {
    }

    public final Pair<Boolean, String> findSkinOwner(GameProfile profile) {
        Property property = CollectionsKt.singleOrNull(profile.getProperties().get("textures"));
        if (property == null) {
            return TuplesKt.to(false, null);
        }


        Object result;
        try {
            String decoded = StringsKt.decodeToString(KotlinCompat.decode(Base64.Default, property.getValue()));
            Json format = json;
            format.getSerializersModule();
            result = format.decodeFromString(TexturesPayload.Companion.serializer(), decoded);
        } catch (Throwable exception) {
            result = ResultKt.createFailure(exception);
        }

        Throwable throwable = KotlinCompat.exceptionOrNull(result);
        if (throwable == null) {
            TexturesPayload payload = (TexturesPayload)result;
            if (MineskinNames.getNames().contains(payload.getProfileName())) {
                return TuplesKt.to(true, null);
            }

            return !Intrinsics.areEqual(payload.getProfileName(), profile.getName())
                ? TuplesKt.to(true, payload.getProfileName())
                : TuplesKt.to(false, null);
        } else {
            Loam.getLogger().error("Failed to decode skin textures payload for " + profile, throwable);
            return TuplesKt.to(false, null);
        }
    }
}
