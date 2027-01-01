package wtf.loam.mod.config;

import java.util.ArrayList;
import java.util.List;

/** A page of the config screen, made of groups of options. */
public abstract class Category {
    private final String name;
    private final String description;
    private final String icon;
    private final String section;
    private final String id;
    private final List<OptionGroup> groups;

    public Category(String name, String description, String icon, String section) {
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.section = section;
        this.id = OptionKeys.toId(this.name);
        this.groups = new ArrayList<>();
    }

    public final String getName() {
        return this.name;
    }

    public final String getDescription() {
        return this.description;
    }

    public final String getIcon() {
        return this.icon;
    }

    public final String getSection() {
        return this.section;
    }

    public final String getId() {
        return this.id;
    }

    public final List<OptionGroup> getGroups() {
        return this.groups;
    }

    protected final OptionGroup group(String name, String description) {
        OptionGroup group = new OptionGroup(name, description);
        this.groups.add(group);
        return group;
    }

    public static OptionGroup groupWithDefaults(Category category, String name, String description, int mask, Object marker) {
        if (marker != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: group");
        }

        if ((mask & 2) != 0) {
            description = "";
        }

        return category.group(name, description);
    }
}
