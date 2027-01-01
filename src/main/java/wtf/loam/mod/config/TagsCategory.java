package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;

/** Settings of the custom player tags. */
public final class TagsCategory extends Category {
    public static final TagsCategory INSTANCE = new TagsCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(TagsCategory.class, "customApis", "getCustomApis()Ljava/lang/String;", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(TagsCategory.class, "mdiIconRendering", "getMdiIconRendering()Z", 0))
    };
    private static final OptionGroup generalGroup = Category.groupWithDefaults(INSTANCE, "General", null, 2, null);
    private static final StringOption customApisOption = OptionGroup.textWithDefaults(
        generalGroup,
        "Custom Tag APIs",
        "Comma separated Cubelify-compatible tag API URLs. {{name}}, {{id}} and {{sources}} are filled in, otherwise added as query parameters",
        null,
        false,
        null,
        28,
        null
    );
    private static final ToggleOption mdiIconRenderingOption = OptionGroup.toggleWithDefaults(generalGroup, "Show MDI Icons", null, false, 6, null);

    private TagsCategory() {
        super("Tags", "Custom player tags in the overlay", "tag-multiple", "General");
    }

    public final String getCustomApis() {
        return customApisOption.getValue(this, PROPERTIES[0]);
    }

    public final void setCustomApis(String value) {
        customApisOption.setValue(this, PROPERTIES[0], value);
    }

    public final boolean getMdiIconRendering() {
        return mdiIconRenderingOption.getValue(this, PROPERTIES[1]);
    }

    public final void setMdiIconRendering(boolean value) {
        mdiIconRenderingOption.setValue(this, PROPERTIES[1], value);
    }
}
