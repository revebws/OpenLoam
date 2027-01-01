package wtf.loam.mod.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.properties.ReadWriteProperty;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonElement;

/** A single setting with a default value, change listeners and conversion from and to JSON. */
public abstract class Option<T> implements ReadWriteProperty<Object, T> {
    private final String name;
    private final String description;
    private final T defaultValue;
    private final String id;
    private T value;
    private List<String> tags;
    private Function0<Boolean> visibility;
    private Function0<Boolean> availability;
    private final List<Function1<T, Unit>> listeners;

    Option(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.id = OptionKeys.toId(this.name);
        this.value = this.defaultValue;
        this.tags = CollectionsKt.emptyList();
        this.visibility = () -> true;
        this.availability = () -> true;
        this.listeners = new ArrayList<>();
    }

    public final String getName() {
        return this.name;
    }

    public final String getDescription() {
        return this.description;
    }

    public final T getDefaultValue() {
        return this.defaultValue;
    }

    public final String getId() {
        return this.id;
    }

    public final T get() {
        return this.value;
    }

    public final void set(T newValue) {
        T normalized = this.normalize(newValue);
        if (!Intrinsics.areEqual(normalized, this.value)) {
            this.value = normalized;

            for (Function1<T, Unit> listener : this.listeners) {
                listener.invoke(normalized);
            }
        }
    }

    public final List<String> getTags() {
        return this.tags;
    }

    public final boolean isVisible() {
        return this.visibility.invoke();
    }

    public final boolean isEnabled() {
        return this.availability.invoke();
    }

    public final boolean isModified() {
        return !Intrinsics.areEqual(this.value, this.defaultValue);
    }

    public final Option<T> visibleWhen(Function0<Boolean> condition) {
        this.visibility = condition;
        return this;
    }

    public final Option<T> enabledWhen(Function0<Boolean> condition) {
        this.availability = condition;
        return this;
    }

    public final Option<T> onChange(Function1<T, Unit> listener) {
        this.listeners.add(listener);
        return this;
    }

    public final Option<T> withTags(String... tags) {
        this.tags = ArraysKt.toList(tags);
        return this;
    }

    public final void reset() {
        this.set(this.defaultValue);
    }

    public final boolean matches(String query) {
        if (StringsKt.isBlank(query) || StringsKt.contains(this.name, query, true)) {
            return true;
        }

        List<String> tags = this.tags;
        if (tags instanceof Collection && tags.isEmpty()) {
            return false;
        }

        for (String tag : tags) {
            if (StringsKt.contains(tag, query, true)) {
                return true;
            }
        }

        return false;
    }

    public T normalize(T value) {
        return value;
    }

    public abstract JsonElement toJson();

    public abstract T fromJson(JsonElement json);

    @Override
    public T getValue(Object thisRef, KProperty<?> property) {
        return this.value;
    }

    @Override
    public void setValue(Object thisRef, KProperty<?> property, T newValue) {
        this.set(newValue);
    }
}
