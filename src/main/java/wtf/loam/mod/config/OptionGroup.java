package wtf.loam.mod.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import wtf.loam.mod.feature.overlay.OverlayColumn;

/** A titled group of options within a category, with methods to add each kind of option. */
public final class OptionGroup {
    private final String name;
    private final String description;
    private final String id;
    private final List<Option<?>> options;
    private ToggleOption headerToggle;

    public OptionGroup(String name, String description) {
        this.name = name;
        this.description = description;
        this.id = OptionKeys.toId(this.name);
        this.options = new ArrayList<>();
    }

    public final String getName() {
        return this.name;
    }

    public final String getDescription() {
        return this.description;
    }

    public final String getId() {
        return this.id;
    }

    public final List<Option<?>> getOptions() {
        return this.options;
    }

    public final ToggleOption toggle(String name, String description, boolean defaultValue) {
        return this.register(new ToggleOption(name, description, defaultValue));
    }

    public static ToggleOption toggleWithDefaults(OptionGroup group, String name, String description, boolean defaultValue, int mask, Object marker) {
        if ((mask & 2) != 0) {
            description = "";
        }

        if ((mask & 4) != 0) {
            defaultValue = false;
        }

        return group.toggle(name, description, defaultValue);
    }

    public final ToggleOption getHeaderToggle() {
        return this.headerToggle;
    }

    public final ToggleOption headerToggle(String name, String description, boolean defaultValue) {
        ToggleOption toggle = this.register(new ToggleOption(name, description, defaultValue));
        this.headerToggle = toggle;
        return toggle;
    }

    public static ToggleOption headerToggleWithDefaults(OptionGroup group, String name, String description, boolean defaultValue, int mask, Object marker) {
        if ((mask & 2) != 0) {
            description = "";
        }

        if ((mask & 4) != 0) {
            defaultValue = false;
        }

        return group.headerToggle(name, description, defaultValue);
    }

    public final SliderOption slider(String name, String description, int defaultValue, IntRange range, int step) {
        return this.register(new SliderOption(name, description, defaultValue, range, step));
    }

    public static SliderOption sliderWithDefaults(
        OptionGroup group, String name, String description, int defaultValue, IntRange range, int step, int mask, Object marker
    ) {
        if ((mask & 2) != 0) {
            description = "";
        }

        if ((mask & 16) != 0) {
            step = 1;
        }

        return group.slider(name, description, defaultValue, range, step);
    }

    public final StringOption text(String name, String description, String defaultValue, boolean secret, String placeholder) {
        return this.register(new StringOption(name, description, defaultValue, secret, placeholder));
    }

    public static StringOption textWithDefaults(
        OptionGroup group, String name, String description, String defaultValue, boolean secret, String placeholder, int mask, Object marker
    ) {
        if ((mask & 2) != 0) {
            description = "";
        }

        if ((mask & 4) != 0) {
            defaultValue = "";
        }

        if ((mask & 8) != 0) {
            secret = false;
        }

        if ((mask & 16) != 0) {
            placeholder = "";
        }

        return group.text(name, description, defaultValue, secret, placeholder);
    }

    public final <T> ChoiceOption<T> choice(
        String name, String description, T defaultValue, List<T> choices, Function1<T, String> label, Function1<T, String> key, Function1<T, Integer> color
    ) {
        return this.register(new ChoiceOption<>(name, description, defaultValue, choices, label, key, color));
    }

    public static <T> ChoiceOption<T> choiceWithDefaults(
        OptionGroup group,
        String name,
        String description,
        T defaultValue,
        List<T> choices,
        Function1<T, String> label,
        Function1<T, String> key,
        Function1<T, Integer> color,
        int mask,
        Object marker
    ) {
        if ((mask & 2) != 0) {
            description = "";
        }

        if ((mask & 16) != 0) {
            label = it -> String.valueOf(it);
        }

        if ((mask & 32) != 0) {
            key = label;
        }

        if ((mask & 64) != 0) {
            color = null;
        }

        return group.choice(name, description, defaultValue, choices, label, key, color);
    }

    public final SoundOption sound(String name, String description, String defaultValue) {
        return this.register(new SoundOption(name, description, defaultValue));
    }

    public static SoundOption soundWithDefaults(OptionGroup group, String name, String description, String defaultValue, int mask, Object marker) {
        if ((mask & 2) != 0) {
            description = "";
        }

        return group.sound(name, description, defaultValue);
    }

    public final ColumnsOption columns(
        String name, String description, List<String> defaultValue, List<String> choices, ColumnsPreview preview, Function1<String, String> label
    ) {
        return this.register(new ColumnsOption(name, description, defaultValue, choices, preview, label));
    }

    public static ColumnsOption columnsWithDefaults(
        OptionGroup group, String name, String description, List<String> defaultValue, List<String> choices, ColumnsPreview preview, Function1<String, String> label, int mask, Object marker
    ) {
        if ((mask & 2) != 0) {
            description = "";
        }

        if ((mask & 16) != 0) {
            preview = null;
        }

        if ((mask & 32) != 0) {
            label = it -> it;
        }

        return group.columns(name, description, defaultValue, choices, preview, label);
    }

    public final KeybindOption keybind(String name, String description, int defaultValue) {
        return this.register(new KeybindOption(name, description, defaultValue));
    }

    public static KeybindOption keybindWithDefaults(OptionGroup group, String name, String description, int defaultValue, int mask, Object marker) {
        if ((mask & 2) != 0) {
            description = "";
        }

        if ((mask & 4) != 0) {
            defaultValue = 0;
        }

        return group.keybind(name, description, defaultValue);
    }

    public final HighlightRulesOption highlightRules(String name, String description, Map<String, OverlayColumn> columns) {
        return this.register(new HighlightRulesOption(name, description, columns));
    }

    public static HighlightRulesOption highlightRulesWithDefaults(OptionGroup group, String name, String description, Map<String, OverlayColumn> columns, int mask, Object marker) {
        if ((mask & 2) != 0) {
            description = "";
        }

        return group.highlightRules(name, description, columns);
    }

    private final <O extends Option<?>> O register(O option) {
        this.options.add(option);
        return option;
    }
}
