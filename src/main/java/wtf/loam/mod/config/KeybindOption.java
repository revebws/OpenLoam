package wtf.loam.mod.config;

import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;
import org.lwjgl.input.Keyboard;

/** A key binding, stored as an LWJGL key code. 0 means unbound. */
public final class KeybindOption extends Option<Integer> {
    public KeybindOption(String name, String description, int defaultValue) {
        super(name, description, defaultValue);
    }

    public final String getKeyName() {
        if (this.get() == 0) {
            return "None";
        }

        String keyName = Keyboard.getKeyName(this.get());
        return keyName != null && !StringsKt.isBlank(keyName) ? keyName : "Key " + this.get().intValue();
    }

    @Override
    public Integer normalize(Integer value) {
        return Math.max(value, 0);
    }

    public JsonPrimitive toJson() {
        return JsonElementKt.JsonPrimitive(this.get());
    }

    public Integer fromJson(JsonElement json) {
        JsonPrimitive primitive = json instanceof JsonPrimitive ? (JsonPrimitive)json : null;
        return primitive != null ? JsonElementKt.getIntOrNull(primitive) : null;
    }
}
