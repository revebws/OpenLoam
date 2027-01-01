package wtf.loam.mod.feature.overlay;

import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import wtf.loam.mod.api.CubelifyTag;

/** Adds the tags returned by a Cubelify API to the player data. */
final class CustomTagsCallback implements Function1<List<CubelifyTag>, Unit> {
    final PlayerData playerData;

    CustomTagsCallback(PlayerData playerData) {
        this.playerData = playerData;
    }

    public final Unit invoke(List<CubelifyTag> tags) {
        CollectionsKt.addAll(this.playerData.getCustomTags(), tags);
        return Unit.INSTANCE;
    }
}
