package wtf.loam.mod.config;

import java.util.List;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;
import wtf.loam.mod.util.SoundNames;

/** A Minecraft sound name, chosen from the known sounds. */
public final class SoundOption extends Option<String> {
    public SoundOption(String name, String description, String defaultValue) {
        super(name, description, defaultValue);
    }

    public final List<String> getSoundNames() {
        return SoundNames.INSTANCE.getSoundNames();
    }

    public String normalize(String value) {
        return StringsKt.isBlank(value) ? this.getDefaultValue() : value;
    }

    public JsonPrimitive toJson() {
        return JsonElementKt.JsonPrimitive(this.get());
    }

    public String fromJson(JsonElement json) {
        JsonPrimitive primitive = json instanceof JsonPrimitive ? (JsonPrimitive)json : null;
        return primitive != null && primitive.isString() ? primitive.getContent() : null;
    }
}
