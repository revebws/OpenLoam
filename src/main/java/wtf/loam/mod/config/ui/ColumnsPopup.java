package wtf.loam.mod.config.ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import wtf.loam.mod.config.ColumnsOption;

/** Popup that chooses which columns are shown and in which order. */
final class ColumnsPopup {
    private final ColumnsOption option;
    private final Rect anchor;
    private String draggedColumn;
    private float dragOffsetY;
    private int dropIndex;

    public ColumnsPopup(ColumnsOption option, Rect anchor) {
        this.option = option;
        this.anchor = anchor;
    }

    public final ColumnsOption getOption() {
        return this.option;
    }

    public final Rect getAnchor() {
        return this.anchor;
    }

    public final String getDraggedColumn() {
        return this.draggedColumn;
    }

    public final void setDraggedColumn(String column) {
        this.draggedColumn = column;
    }

    public final float getDragOffsetY() {
        return this.dragOffsetY;
    }

    public final void setDragOffsetY(float offsetY) {
        this.dragOffsetY = offsetY;
    }

    public final int getDropIndex() {
        return this.dropIndex;
    }

    public final void setDropIndex(int index) {
        this.dropIndex = index;
    }

    public final List<String> getHiddenColumns() {
        List<String> choices = this.option.getChoices();
        List<String> hidden = new ArrayList<>();

        for (String column : choices) {
            if (!this.option.get().contains(column)) {
                hidden.add(column);
            }
        }

        final Function1 label = this.option.getLabel();
        return CollectionsKt.sortedWith(hidden, new Comparator<Object>() {
            @Override
            public final int compare(Object first, Object second) {
                return ComparisonsKt.compareValues((Comparable)label.invoke(first), (Comparable)label.invoke(second));
            }
        });
    }

    public final void toggleColumn(String column) {
        this.option
            .set(this.option.get().contains(column) ? CollectionsKt.minus(this.option.get(), column) : CollectionsKt.plus(this.option.get(), column));
    }

    public final void moveColumn(String column, int index) {
        List<String> columns = CollectionsKt.toMutableList(this.option.get());
        if (columns.remove(column)) {
            columns.add(RangesKt.coerceIn(index, 0, columns.size()), column);
            this.option.set(columns);
        }
    }
}
