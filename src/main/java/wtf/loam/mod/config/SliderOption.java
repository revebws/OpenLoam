package wtf.loam.mod.config;

import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonPrimitive;

/** An integer within a range, snapped to a step. */
public final class SliderOption extends Option<Integer> {
    private final IntRange range;
    private final int step;

    public SliderOption(String name, String description, int defaultValue, IntRange range, int step) {
        super(name, description, defaultValue);
        this.range = range;
        this.step = step;
    }

    public final IntRange getRange() {
        return this.range;
    }

    public final int getStep() {
        return this.step;
    }

    @Override
    public Integer normalize(Integer value) {
        // round to the nearest step, counted from the start of the range
        int steps = (RangesKt.coerceIn(value, this.range) - this.range.getFirst() + this.step / 2) / this.step;
        return RangesKt.coerceIn(this.range.getFirst() + steps * this.step, this.range);
    }

    public JsonPrimitive toJson() {
        return JsonElementKt.JsonPrimitive(this.get());
    }

    public Integer fromJson(JsonElement json) {
        JsonPrimitive primitive = json instanceof JsonPrimitive ? (JsonPrimitive)json : null;
        return primitive != null ? JsonElementKt.getIntOrNull(primitive) : null;
    }
}
