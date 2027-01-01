package wtf.loam.mod.config.ui;

import kotlin.jvm.internal.Intrinsics;

/** Sidebar line that folds or unfolds a section. */
public final class SidebarParent implements SidebarEntry {
    private final String label;
    private final Rect rect;

    public SidebarParent(String label, Rect rect) {
        this.label = label;
        this.rect = rect;
    }

    public final String getLabel() {
        return this.label;
    }

    public final Rect getRect() {
        return this.rect;
    }

    public final String component1() {
        return this.label;
    }

    public final Rect component2() {
        return this.rect;
    }

    public final SidebarParent copy(String label, Rect rect) {
        return new SidebarParent(label, rect);
    }

    public static SidebarParent copyWithDefaults(SidebarParent sidebarParent, String label, Rect rect, int mask, Object marker) {
        if ((mask & 1) != 0) {
            label = sidebarParent.label;
        }

        if ((mask & 2) != 0) {
            rect = sidebarParent.rect;
        }

        return sidebarParent.copy(label, rect);
    }

    @Override
    public String toString() {
        return "Parent(label=" + this.label + ", rect=" + this.rect + ')';
    }

    @Override
    public int hashCode() {
        return this.label.hashCode() * 31 + this.rect.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof SidebarParent)) {
            return false;
        }

        SidebarParent sidebarParent = (SidebarParent)obj;
        return Intrinsics.areEqual(this.label, sidebarParent.label) && Intrinsics.areEqual(this.rect, sidebarParent.rect);
    }
}
