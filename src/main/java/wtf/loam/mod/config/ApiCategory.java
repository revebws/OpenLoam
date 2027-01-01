package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;

/** Settings of the Hypixel API access. */
public final class ApiCategory extends Category {
    public static final ApiCategory INSTANCE = new ApiCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(ApiCategory.class, "hypixelApiKey", "getHypixelApiKey()Ljava/lang/String;", 0))
    };
    private static final OptionGroup apiGroup = Category.groupWithDefaults(INSTANCE, "", null, 2, null);
    private static final StringOption hypixelApiKeyOption = OptionGroup.textWithDefaults(apiGroup, "Hypixel API Key", null, null, true, "Not set", 6, null);

    private ApiCategory() {
        super("API", "", "key-variant", "General");
    }

    public final String getHypixelApiKey() {
        return hypixelApiKeyOption.getValue(this, PROPERTIES[0]);
    }

    public final void setHypixelApiKey(String value) {
        hypixelApiKeyOption.setValue(this, PROPERTIES[0], value);
    }
}
