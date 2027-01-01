package wtf.loam.mod.config.ui;

import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import wtf.loam.mod.config.Option;

/** Drop-down list of an option with a fixed set of values, with a filter field when the list is long. */
final class ChoicePopup {
    private final Option<?> option;
    private final Rect anchor;
    private final List<String> labels;
    private final int selectedIndex;
    private final List<Integer> labelColors;
    private final Function1<Integer, Unit> onSelect;
    private final TextFieldState filterField;
    private final boolean searchable;
    private float scroll;
    private float targetScroll;
    private List<Integer> visibleIndices;

    public ChoicePopup(Option<?> option, Rect anchor, List<String> labels, int selectedIndex, List<Integer> labelColors, Function1<Integer, Unit> onSelect) {
        this.option = option;
        this.anchor = anchor;
        this.labels = labels;
        this.selectedIndex = selectedIndex;
        this.labelColors = labelColors;
        this.onSelect = onSelect;
        this.filterField = new TextFieldState(64, TextFieldState::acceptAll);
        this.searchable = this.labels.size() > 12;
        this.visibleIndices = CollectionsKt.toList(CollectionsKt.getIndices(this.labels));
    }

    public final Option<?> getOption() {
        return this.option;
    }

    public final Rect getAnchor() {
        return this.anchor;
    }

    public final List<String> getLabels() {
        return this.labels;
    }

    public final int getSelectedIndex() {
        return this.selectedIndex;
    }

    public final List<Integer> getLabelColors() {
        return this.labelColors;
    }

    public final Function1<Integer, Unit> getOnSelect() {
        return this.onSelect;
    }

    public final TextFieldState getFilterField() {
        return this.filterField;
    }

    public final boolean isSearchable() {
        return this.searchable;
    }

    public final float getScroll() {
        return this.scroll;
    }

    public final void setScroll(float scroll) {
        this.scroll = scroll;
    }

    public final float getTargetScroll() {
        return this.targetScroll;
    }

    public final void setTargetScroll(float targetScroll) {
        this.targetScroll = targetScroll;
    }

    public final List<Integer> getVisibleIndices() {
        return this.visibleIndices;
    }

    public final void applyFilter() {
        String filter = StringsKt.trim(this.filterField.getText()).toString();
        Iterable<? extends Number> indices = CollectionsKt.getIndices(this.labels);
        ArrayList matches = new ArrayList();

        for (Number index : indices) {
            if (StringsKt.contains(this.labels.get(index.intValue()), filter, true)) {
                matches.add(index);
            }
        }

        this.visibleIndices = matches;
        this.scroll = 0.0F;
        this.targetScroll = 0.0F;
    }
}
