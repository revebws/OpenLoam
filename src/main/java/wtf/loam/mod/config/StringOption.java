package wtf.loam.mod.config;

import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;

/** A text option. Secret values are masked in the config screen. */
public final class StringOption extends Option<String> {
    private final boolean secret;
    private final String placeholder;

    public StringOption(String name, String description, String defaultValue, boolean secret, String placeholder) {
        super(name, description, defaultValue);
        this.secret = secret;
        this.placeholder = placeholder;
    }

    public final boolean isSecret() {
        return this.secret;
    }

    public final String getPlaceholder() {
        return this.placeholder;
    }

    public JsonPrimitive toJson() {
        return JsonElementKt.JsonPrimitive(this.get());
    }

    public String fromJson(JsonElement json) {
        JsonPrimitive primitive = json instanceof JsonPrimitive ? (JsonPrimitive)json : null;
        return primitive != null && primitive.isString() ? primitive.getContent() : null;
    }
}
