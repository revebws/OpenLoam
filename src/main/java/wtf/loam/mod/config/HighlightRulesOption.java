package wtf.loam.mod.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonObjectBuilder;
import kotlinx.serialization.json.JsonPrimitive;
import wtf.loam.mod.feature.overlay.OverlayColumn;
import wtf.loam.mod.rule.NumericColumn;
import wtf.loam.mod.rule.ParseContext;
import wtf.loam.mod.rule.RuleVisitor;
import wtf.loam.mod.util.KotlinCompat;

/** A list of rules that highlight players in the overlay. */
public final class HighlightRulesOption extends Option<List<HighlightRuleSpec>> {
    private final Map<String, OverlayColumn> columns;
    private final List<String> variables;

    public HighlightRulesOption(String name, String description, Map<String, OverlayColumn> columns) {
        super(name, description, CollectionsKt.emptyList());
        this.columns = columns;
        Map<String, OverlayColumn> allColumns = this.columns;
        Map numericColumns = new LinkedHashMap();

        for (Entry entry : allColumns.entrySet()) {
            if (entry.getValue() instanceof NumericColumn) {
                numericColumns.put(entry.getKey(), entry.getValue());
            }
        }

        this.variables = CollectionsKt.sorted(numericColumns.keySet());
    }

    public final Map<String, OverlayColumn> getColumns() {
        return this.columns;
    }

    public JsonArray toJson() {
        Iterable<HighlightRuleSpec> rules = this.get();
        List<JsonElement> elements = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rules, 10));

        for (HighlightRuleSpec rule : rules) {
            JsonObjectBuilder builder = new JsonObjectBuilder();
            JsonElementBuildersKt.put(builder, "rule", rule.getRule());
            JsonElementBuildersKt.put(builder, "color", rule.getColor());
            JsonElementBuildersKt.put(builder, "enabled", rule.isEnabled());
            elements.add(builder.build());
        }

        return new JsonArray(elements);
    }

    public List<HighlightRuleSpec> fromJson(JsonElement json) {
        JsonArray array = json instanceof JsonArray ? (JsonArray)json : null;
        if (array == null) {
            return null;
        }

        List<HighlightRuleSpec> rules = new ArrayList<>();

        for (JsonElement element : array) {
            JsonObject object = element instanceof JsonObject ? (JsonObject)element : null;
            if (object == null) {
                continue;
            }

            JsonElement ruleElement = object.get((Object)"rule");
            JsonPrimitive rulePrimitive = ruleElement instanceof JsonPrimitive ? (JsonPrimitive)ruleElement : null;
            JsonPrimitive ruleString = rulePrimitive != null && rulePrimitive.isString() ? rulePrimitive : null;
            String rule = ruleString != null ? ruleString.getContent() : null;
            if (rule == null) {
                continue;
            }

            JsonElement colorElement = object.get((Object)"color");
            JsonPrimitive colorPrimitive = colorElement instanceof JsonPrimitive ? (JsonPrimitive)colorElement : null;
            Integer color = colorPrimitive != null ? JsonElementKt.getIntOrNull(colorPrimitive) : null;
            if (color == null) {
                continue;
            }

            int rgb = color;
            JsonElement enabledElement = object.get((Object)"enabled");
            JsonPrimitive enabledPrimitive = enabledElement instanceof JsonPrimitive ? (JsonPrimitive)enabledElement : null;
            Boolean enabled = enabledPrimitive != null ? JsonElementKt.getBooleanOrNull(enabledPrimitive) : null;
            rules.add(new HighlightRuleSpec(rule, rgb, enabled != null ? enabled : true));
        }

        return rules;
    }

    public final String getSummary() {
        int count = this.get().size();
        switch (count) {
            case 0:
                return "No rules";
            case 1:
                return "1 rule";
            default:
                return count + " rules";
        }
    }

    public final boolean isValid(String rule) {
        if (StringsKt.isBlank(rule)) {
            return false;
        }

        Object result;
        try {
            result = RuleVisitor.parseRule(rule, new ParseContext(this.columns));
        } catch (Throwable throwable) {
            result = ResultKt.createFailure(throwable);
        }

        return KotlinCompat.isSuccess(result);
    }

    public final List<String> getVariables() {
        return this.variables;
    }
}
