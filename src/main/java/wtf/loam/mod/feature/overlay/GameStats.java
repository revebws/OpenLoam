package wtf.loam.mod.feature.overlay;

import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;

/** Reads the stats of a game from the Hypixel JSON, with an optional suffix on every key. */
public final class GameStats {
    private final JsonObject stats;
    private final String suffix;

    public GameStats(JsonObject stats, String suffix) {
        this.stats = stats;
        this.suffix = suffix;
    }

    public final double getOrZero(String field) {
        Double value = this.getOrNull(field);
        return value != null ? value : 0.0;
    }

    public final Double getOrNull(String field) {
        if (this.stats == null) {
            return null;
        }

        JsonElement element = this.stats.get((Object)(field + this.suffix));
        JsonPrimitive primitive = element instanceof JsonPrimitive ? (JsonPrimitive)element : null;
        return primitive != null ? JsonElementKt.getDoubleOrNull(primitive) : null;
    }
}
