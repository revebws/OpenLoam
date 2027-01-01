package wtf.loam.mod.config.ui;

import kotlin.jvm.internal.Intrinsics;
import wtf.loam.mod.config.Category;

/** Sidebar line that opens a category. */
public final class SidebarItem implements SidebarEntry {
    private final Category category;
    private final Rect rect;

    public SidebarItem(Category category, Rect rect) {
        this.category = category;
        this.rect = rect;
    }

    public final Category getCategory() {
        return this.category;
    }

    public final Rect getRect() {
        return this.rect;
    }

    public final Category component1() {
        return this.category;
    }

    public final Rect component2() {
        return this.rect;
    }

    public final SidebarItem copy(Category category, Rect rect) {
        return new SidebarItem(category, rect);
    }

    public static SidebarItem copyWithDefaults(SidebarItem sidebarItem, Category category, Rect rect, int mask, Object marker) {
        if ((mask & 1) != 0) {
            category = sidebarItem.category;
        }

        if ((mask & 2) != 0) {
            rect = sidebarItem.rect;
        }

        return sidebarItem.copy(category, rect);
    }

    @Override
    public String toString() {
        return "Item(category=" + this.category + ", rect=" + this.rect + ')';
    }

    @Override
    public int hashCode() {
        return this.category.hashCode() * 31 + this.rect.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof SidebarItem)) {
            return false;
        }

        SidebarItem sidebarItem = (SidebarItem)obj;
        return Intrinsics.areEqual(this.category, sidebarItem.category) && Intrinsics.areEqual(this.rect, sidebarItem.rect);
    }
}
