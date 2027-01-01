package wtf.loam.mod.config;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import kotlin.collections.CollectionsKt;

/** State of the config screen that is saved with the config: selected category and collapsed groups. */
public final class UiState {
    private String selectedCategory;
    private final LinkedHashSet<String> collapsedGroups = new LinkedHashSet<>();

    public final String getSelectedCategory() {
        return this.selectedCategory;
    }

    public final void setSelectedCategory(String categoryId) {
        this.selectedCategory = categoryId;
    }

    public final Set<String> getCollapsedGroups() {
        return this.collapsedGroups;
    }

    public final boolean isCollapsed(Category category, OptionGroup group) {
        return this.collapsedGroups.contains(this.getGroupKey(category, group));
    }

    public final void setCollapsed(Category category, OptionGroup group, boolean collapsed) {
        if (collapsed) {
            this.collapsedGroups.add(this.getGroupKey(category, group));
        } else {
            this.collapsedGroups.remove(this.getGroupKey(category, group));
        }
    }

    public final boolean isSectionCollapsed(String section) {
        return this.collapsedGroups.contains("section:" + section);
    }

    public final void setSectionCollapsed(String section, boolean collapsed) {
        if (collapsed) {
            this.collapsedGroups.add("section:" + section);
        } else {
            this.collapsedGroups.remove("section:" + section);
        }
    }

    public final void restore(String selectedCategory, Collection<String> collapsed) {
        this.selectedCategory = selectedCategory;
        this.collapsedGroups.clear();
        CollectionsKt.addAll(this.collapsedGroups, collapsed);
    }

    private final String getGroupKey(Category category, OptionGroup group) {
        return category.getId() + '/' + group.getId();
    }
}
