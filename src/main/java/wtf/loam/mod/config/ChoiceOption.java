package wtf.loam.mod.config;

import java.util.List;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;

/** A choice of one value from a fixed list, optionally shown with a color. */
public final class ChoiceOption<T> extends Option<T> {
    private final List<T> choices;
    private final Function1<T, String> label;
    private final Function1<T, String> key;
    private final Function1<T, Integer> color;

    public ChoiceOption(
        String name, String description, T defaultValue, List<T> choices, Function1<T, String> label, Function1<T, String> key, Function1<T, Integer> color
    ) {
        super(name, description, defaultValue);
        this.choices = choices;
        this.label = label;
        this.key = key;
        this.color = color;
    }

    public final List<T> getChoices() {
        return this.choices;
    }

    public final Function1<T, String> getLabel() {
        return this.label;
    }

    public final Function1<T, Integer> getColor() {
        return this.color;
    }

    public final String getSelectedLabel() {
        return this.label.invoke(this.get());
    }

    @Override
    public T normalize(T value) {
        return this.choices.contains(value) ? value : this.getDefaultValue();
    }

    public JsonPrimitive toJson() {
        return JsonElementKt.JsonPrimitive(this.key.invoke(this.get()));
    }

    @Override
    public T fromJson(JsonElement json) {
        JsonPrimitive primitive = json instanceof JsonPrimitive ? (JsonPrimitive)json : null;
        String content = primitive != null && primitive.isString() ? primitive.getContent() : null;
        if (content == null) {
            return null;
        }

        for (T choice : this.choices) {
            if (Intrinsics.areEqual(this.key.invoke(choice), content)) {
                return choice;
            }
        }

        return null;
    }
}
