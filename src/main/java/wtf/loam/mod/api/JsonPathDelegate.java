package wtf.loam.mod.api;

import kotlin.properties.ReadOnlyProperty;
import kotlin.reflect.KProperty;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;

/** Property delegate holding the integer found at a path of the player data, or a default value. */
public final class JsonPathDelegate implements ReadOnlyProperty<Object, Integer> {
    private final int value;

    JsonPathDelegate(HypixelData hypixelData, String path, int defaultValue) {
        JsonElement element = hypixelData.getByPath(path);
        JsonPrimitive primitive = element instanceof JsonPrimitive ? (JsonPrimitive)element : null;
        Integer number = primitive == null ? null : JsonElementKt.getIntOrNull(primitive);
        this.value = number == null ? defaultValue : number;
    }

    public final int getValue() {
        return this.value;
    }

    public Integer getValue(Object thisRef, KProperty<?> property) {
        return this.value;
    }
}
