package wtf.loam.mod.config.ui;

import java.util.List;
import wtf.loam.mod.config.Category;
import wtf.loam.mod.config.OptionGroup;

/** A group of options and the areas it is drawn in. */
final class GroupLayout {
    private final Category category;
    private final OptionGroup group;
    private final Rect rect;
    private final Rect header;
    private final List<OptionRow> rows;
    private final String key;

    public GroupLayout(Category category, OptionGroup group, Rect rect, Rect header, List<OptionRow> rows) {
        this.category = category;
        this.group = group;
        this.rect = rect;
        this.header = header;
        this.rows = rows;
        this.key = this.category.getId() + '/' + this.group.getId();
    }

    public final Category getCategory() {
        return this.category;
    }

    public final OptionGroup getGroup() {
        return this.group;
    }

    public final Rect getRect() {
        return this.rect;
    }

    public final Rect getHeader() {
        return this.header;
    }

    public final List<OptionRow> getRows() {
        return this.rows;
    }

    public final String getKey() {
        return this.key;
    }
}
