package wtf.loam.mod.util;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import kotlin.text.StringsKt;

/** Fills the {@code {{key}}} placeholders of a template. */
public final class TemplateRenderer {
    public static final TemplateRenderer INSTANCE = new TemplateRenderer();

    private TemplateRenderer() {
    }

    /** Replaces each {@code {{key}}} with its value; unknown keys are left as they are. */
    public final RenderResult render(String template, Map<String, Object> values) {
        int length = template.length();
        StringBuilder result = new StringBuilder(length + 32);
        Set<String> usedKeys = new LinkedHashSet<>();
        int position = 0;

        while (position < length) {
            int start = StringsKt.indexOf(template, "{{", position, false);
            if (start == -1) {
                result.append(template, position, length);
                break;
            }

            result.append(template, position, start);
            int end = StringsKt.indexOf(template, "}}", start + 2, false);
            if (end == -1) {
                result.append(template, start, length);
                break;
            }

            String key = StringsKt.trim(template.substring(start + 2, end)).toString();
            Object value = values.get(key);
            if (value != null) {
                result.append(value);
                usedKeys.add(key);
            } else {
                result.append(template, start, end + 2);
            }

            position = end + 2;
        }

        return new RenderResult(result.toString(), usedKeys);
    }
}
