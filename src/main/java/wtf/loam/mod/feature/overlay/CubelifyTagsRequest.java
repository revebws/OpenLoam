package wtf.loam.mod.feature.overlay;

import java.util.List;
import java.util.UUID;
import kotlin.jvm.functions.Function0;
import wtf.loam.mod.api.API;
import wtf.loam.mod.api.CubelifyTag;

/** Requests the tags of a player from a custom Cubelify API. */
final class CubelifyTagsRequest implements Function0<List<CubelifyTag>> {
    final String apiUrl;
    final String name;
    final UUID uuid;

    CubelifyTagsRequest(String apiUrl, String name, UUID uuid) {
        this.apiUrl = apiUrl;
        this.name = name;
        this.uuid = uuid;
    }

    public final List<CubelifyTag> invoke() {
        return API.INSTANCE.fetchCubelifyTags(this.apiUrl, this.name, this.uuid);
    }
}
