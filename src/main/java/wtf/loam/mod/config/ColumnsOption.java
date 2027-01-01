package wtf.loam.mod.config;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;

/** An ordered selection of overlay columns, stored as a list of column ids. */
public final class ColumnsOption extends Option<List<String>> {
    private final List<String> choices;
    private final ColumnsPreview preview;
    private final Function1<String, String> label;

    public ColumnsOption(
        String name, String description, List<String> defaultValue, List<String> choices, ColumnsPreview preview, Function1<String, String> label
    ) {
        super(name, description, defaultValue);
        this.choices = choices;
        this.preview = preview;
        this.label = label;
    }

    public final List<String> getChoices() {
        return this.choices;
    }

    public final ColumnsPreview getPreview() {
        return this.preview;
    }

    public final Function1<String, String> getLabel() {
        return this.label;
    }

    public List<String> normalize(List<String> value) {
        List<String> known = new ArrayList<>();

        for (String choice : value) {
            if (this.choices.contains(choice)) {
                known.add(choice);
            }
        }

        return CollectionsKt.distinct(known);
    }

    public JsonArray toJson() {
        Iterable<String> selected = this.get();
        List<JsonElement> elements = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(selected, 10));

        for (String choice : selected) {
            elements.add(JsonElementKt.JsonPrimitive(choice));
        }

        return new JsonArray(elements);
    }

    public List<String> fromJson(JsonElement json) {
        JsonArray array = json instanceof JsonArray ? (JsonArray)json : null;
        if (array == null) {
            return null;
        }

        List<String> selected = new ArrayList<>();

        for (JsonElement element : array) {
            JsonPrimitive primitive = element instanceof JsonPrimitive ? (JsonPrimitive)element : null;
            JsonPrimitive string = primitive != null && primitive.isString() ? primitive : null;
            String content = string != null ? string.getContent() : null;
            if (content != null) {
                selected.add(content);
            }
        }

        return selected;
    }

    public final String getSummary() {
        String labels = CollectionsKt.joinToString(this.get(), ", ", "", "", -1, "...", it -> this.label.invoke(it));
        return labels.length() == 0 ? "None" : labels;
    }
}
