package wtf.loam.mod.config.ui;

import java.util.Arrays;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import wtf.loam.mod.config.HighlightRuleSpec;
import wtf.loam.mod.config.HighlightRulesOption;

/** Editor of the highlight rules: expression, color, state and order of each rule. */
final class HighlightRulesPopup {
    private final HighlightRulesOption option;
    private final Rect anchor;
    private final TextFieldState ruleField;
    private Integer editingIndex;
    private float scroll;
    private float targetScroll;
    private Integer colorPickerIndex;
    private Rect colorPickerAnchor;
    private final TextFieldState hexField;
    private boolean hexFieldFocused;
    private Integer draggedIndex;
    private float dragOffsetY;
    private int dropIndex;

    public HighlightRulesPopup(HighlightRulesOption option, Rect anchor) {
        this.option = option;
        this.anchor = anchor;
        this.ruleField = new TextFieldState(256, TextFieldState::acceptAll);
        this.colorPickerAnchor = new Rect(0.0F, 0.0F, 0.0F, 0.0F);
        this.hexField = new TextFieldState(
            6, character -> Character.isDigit(character) || 'a' <= character && character < 'g' || 'A' <= character && character < 'G'
        );
    }

    public final HighlightRulesOption getOption() {
        return this.option;
    }

    public final Rect getAnchor() {
        return this.anchor;
    }

    public final TextFieldState getRuleField() {
        return this.ruleField;
    }

    public final Integer getEditingIndex() {
        return this.editingIndex;
    }

    public final void resetEditingIndex(Integer index) {
        this.editingIndex = index;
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

    public final Integer getColorPickerIndex() {
        return this.colorPickerIndex;
    }

    public final void setColorPickerIndex(Integer index) {
        this.colorPickerIndex = index;
    }

    public final Rect getColorPickerAnchor() {
        return this.colorPickerAnchor;
    }

    public final void setColorPickerAnchor(Rect value) {
        this.colorPickerAnchor = value;
    }

    public final TextFieldState getHexField() {
        return this.hexField;
    }

    public final boolean isHexFieldFocused() {
        return this.hexFieldFocused;
    }

    public final void setHexFieldFocused(boolean focused) {
        this.hexFieldFocused = focused;
    }

    public final Integer getDraggedIndex() {
        return this.draggedIndex;
    }

    public final void setDraggedIndex(Integer index) {
        this.draggedIndex = index;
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

    public final List<HighlightRuleSpec> getRules() {
        return this.option.get();
    }

    private final void updateRule(int index, Function1<HighlightRuleSpec, HighlightRuleSpec> transform) {
        List<HighlightRuleSpec> rules = CollectionsKt.toMutableList(this.option.get());
        if (0 <= index && index < rules.size()) {
            rules.set(index, transform.invoke(rules.get(index)));
            this.option.set(rules);
        }
    }

    public final void setRuleEnabled(int index, boolean enabled) {
        this.updateRule(index, rule -> HighlightRuleSpec.copyWithDefaults(rule, null, 0, enabled, 3, null));
    }

    public final void setPickedColor(int color) {
        if (this.colorPickerIndex != null) {
            this.updateRule(this.colorPickerIndex, rule -> HighlightRuleSpec.copyWithDefaults(rule, null, color, false, 5, null));
        }
    }

    public final void applyRuleText() {
        if (this.editingIndex != null) {
            this.updateRule(this.editingIndex, rule -> HighlightRuleSpec.copyWithDefaults(rule, this.ruleField.getText(), 0, false, 6, null));
        }
    }

    public final void startEditing(int index) {
        this.editingIndex = index;
        HighlightRuleSpec rule = CollectionsKt.getOrNull(this.option.get(), index);
        String expression = rule != null ? rule.getRule() : null;
        this.ruleField.setText(expression == null ? "" : expression);
    }

    public final void resetEditingIndex() {
        this.editingIndex = null;
    }

    public final void addRule() {
        this.option.set(CollectionsKt.plus(this.option.get(), new HighlightRuleSpec("", 0xFF5555, true)));
    }

    public final void removeRule(int index) {
        if (this.editingIndex != null && this.editingIndex == index) {
            this.editingIndex = null;
        } else if (this.editingIndex != null && this.editingIndex > index) {
            this.editingIndex = this.editingIndex - 1;
        }

        if (this.colorPickerIndex != null && this.colorPickerIndex == index) {
            this.closeColorPicker();
        }

        List<HighlightRuleSpec> rules = CollectionsKt.toMutableList(this.option.get());
        if (0 <= index && index < rules.size()) {
            rules.remove(index);
            this.option.set(rules);
        }
    }

    public final void openColorPicker(int index, Rect anchor) {
        this.colorPickerIndex = index;
        this.colorPickerAnchor = anchor;
        this.hexFieldFocused = false;
        Object[] formatArgs = new Object[1];
        HighlightRuleSpec rule = CollectionsKt.getOrNull(this.option.get(), index);
        formatArgs[0] = (rule != null ? rule.getColor() : 0xFF5555) & 0xFFFFFF;
        this.hexField.setText(String.format("%06X", Arrays.copyOf(formatArgs, formatArgs.length)));
    }

    public final void closeColorPicker() {
        this.colorPickerIndex = null;
        this.hexFieldFocused = false;
    }

    public final void moveRule(int from, int to) {
        List<HighlightRuleSpec> rules = CollectionsKt.toMutableList(this.option.get());
        if (0 <= from && from < rules.size()) {
            HighlightRuleSpec rule = rules.remove(from);
            rules.add(RangesKt.coerceIn(to, 0, rules.size()), rule);
            this.option.set(rules);
        }
    }
}
