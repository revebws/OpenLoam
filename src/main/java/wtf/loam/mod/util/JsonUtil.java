package wtf.loam.mod.util;

import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;

/** Extension functions of {@link JsonElement}. */
public final class JsonUtil {
    public static final String stringOrNull(JsonElement receiver) {
        return receiver instanceof JsonPrimitive && ((JsonPrimitive)receiver).isString() ? ((JsonPrimitive)receiver).getContent() : null;
    }

    public static final JsonElement getPath(JsonElement receiver, String... path) {
        JsonElement current = receiver;

        for (String key : path) {
            if (current == null || !(current instanceof JsonObject)) {
                return null;
            }

            JsonElement child = ((JsonObject)current).get((Object)key);
            if (child == null) {
                return null;
            }

            current = child;
        }

        return current;
    }
}
