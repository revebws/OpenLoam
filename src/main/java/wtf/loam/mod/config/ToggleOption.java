package wtf.loam.mod.config;

import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;

/** An on/off option. */
public final class ToggleOption extends Option<Boolean> {
    public ToggleOption(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }

    public JsonPrimitive toJson() {
        return JsonElementKt.JsonPrimitive(this.get());
    }

    public Boolean fromJson(JsonElement json) {
        JsonPrimitive primitive = json instanceof JsonPrimitive ? (JsonPrimitive)json : null;
        return primitive != null ? JsonElementKt.getBooleanOrNull(primitive) : null;
    }
}
