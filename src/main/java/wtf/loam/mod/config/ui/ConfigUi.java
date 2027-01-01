package wtf.loam.mod.config.ui;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.lwjgl.input.Keyboard;
import wtf.loam.mod.config.Category;
import wtf.loam.mod.config.ChoiceOption;
import wtf.loam.mod.config.ColumnsOption;
import wtf.loam.mod.config.ColumnsPreview;
import wtf.loam.mod.config.ConfigSpec;
import wtf.loam.mod.config.HighlightRuleSpec;
import wtf.loam.mod.config.HighlightRulesOption;
import wtf.loam.mod.config.KeybindOption;
import wtf.loam.mod.config.Option;
import wtf.loam.mod.config.OptionGroup;
import wtf.loam.mod.config.SliderOption;
import wtf.loam.mod.config.SoundOption;
import wtf.loam.mod.config.StringOption;
import wtf.loam.mod.config.ToggleOption;
import wtf.loam.mod.util.BuildInfoLoader;
import wtf.loam.mod.util.SoundNames;
import wtf.loam.mod.util.Utils;

/** The configuration screen: sidebar of categories, search, option rows and their popups. Draws in pixels scaled from a 1080p layout. */
public final class ConfigUi {
    private static final ConfigUi.Companion companion = new ConfigUi.Companion();
    private final ConfigSpec spec;
    private final Function0<Unit> onClose;
    private final UiRenderer renderer;
    private final Animator animations;
    private final TextFieldState searchField;
    private final TextFieldState optionField;
    private final TextFieldState sliderField;
    private boolean searchFocused;
    private StringOption editedText;
    private String originalText;
    private SliderOption editedSlider;
    private KeybindOption listeningKeybind;
    private ChoicePopup choicePopup;
    private ColumnsPopup columnsPopup;
    private HighlightRulesPopup rulesPopup;
    private DragState dragState;
    private final Set<StringOption> revealedOptions;
    private float opacity;
    private float scroll;
    private float targetScroll;
    private float sidebarScroll;
    private float targetSidebarScroll;
    private float mouseX;
    private float mouseY;
    private List<GroupLayout> groupLayouts;
    private float contentHeight;
    private String tooltip;
    public static final float MAX_WINDOW_WIDTH = 1040.0F;
    public static final float MAX_WINDOW_HEIGHT = 680.0F;
    public static final float WINDOW_RADIUS = 16.0F;
    public static final float SIDEBAR_WIDTH = 236.0F;
    public static final float PADDING = 24.0F;
    public static final float HEADER_HEIGHT = 96.0F;
    public static final float SCROLLBAR_GUTTER = 14.0F;
    public static final float SIDEBAR_ITEM_HEIGHT = 38.0F;
    public static final float SIDEBAR_TOP = 130.0F;
    public static final float GROUP_HEADER_HEIGHT = 48.0F;
    public static final float ROW_HEIGHT = 62.0F;
    public static final float COMPACT_ROW_HEIGHT = 48.0F;
    public static final float GROUP_GAP = 14.0F;
    public static final float SLIDER_WIDTH = 180.0F;
    public static final float SLIDER_VALUE_WIDTH = 46.0F;
    public static final float CHOICE_HEIGHT = 32.0F;
    public static final String MASK_CHARACTER = "•";
    public static final int MAX_VISIBLE_CHOICES = 9;
    public static final float CHOICE_FILTER_HEIGHT = 32.0F;
    public static final float FILTERED_CHOICE_MIN_WIDTH = 300.0F;
    public static final int CHOICE_FILTER_THRESHOLD = 12;
    public static final float COLUMNS_POPUP_MIN_WIDTH = 280.0F;
    public static final float COLUMN_ROW_HEIGHT = 30.0F;
    public static final float COLUMNS_HEADER_HEIGHT = 26.0F;
    public static final float PREVIEW_TOP = 28.0F;
    public static final float PREVIEW_SCALE = 1.5F;
    public static final float SCROLL_STEP = 72.0F;
    public static final float TOOLTIP_MAX_WIDTH = 340.0F;
    public static final float FADE_IN_SPEED = 14.0F;
    public static final float FIELD_TEXT_SIZE = 14.0F;
    public static final float MIN_LUMINANCE = 110.0F;
    public static final float RULES_POPUP_WIDTH = 460.0F;
    public static final float RULE_HEIGHT = 40.0F;
    public static final int MAX_VISIBLE_RULES = 6;
    public static final float EMPTY_RULES_HEIGHT = 48.0F;
    public static final float ADD_RULE_HEIGHT = 36.0F;
    public static final float RULES_HINT_HEIGHT = 18.0F;
    public static final int PRESET_COLORS_PER_ROW = 6;
    public static final float PRESET_COLOR_SIZE = 30.0F;
    public static final float PRESET_COLOR_GAP = 6.0F;
    public static final float HEX_FIELD_HEIGHT = 32.0F;
    public static final int DEFAULT_RULE_COLOR = 0xFF5555;
    private static final int[] PRESET_COLORS = new int[]{
        0xFF5555, 0xFB923C, 0xFBBF24, 0x4ADE80, 0x2DD4BF, 0x38BDF8, 0x818CF8, 0xC084FC, 0xF472B6, 0xFFFFFF, 0xA3A3A3, 0x525252
    };

    public ConfigUi(ConfigSpec spec, Function0<Unit> onClose) {
        this.spec = spec;
        this.onClose = onClose;
        this.renderer = new UiRenderer();
        this.animations = new Animator();
        this.searchField = new TextFieldState(64, TextFieldState::acceptAll);
        this.optionField = new TextFieldState(256, TextFieldState::acceptAll);
        this.sliderField = new TextFieldState(8, character -> Character.isDigit(character));
        this.originalText = "";
        this.revealedOptions = new LinkedHashSet<>();
        this.groupLayouts = CollectionsKt.emptyList();
    }

    private final float getScale() {
        return RangesKt.coerceAtLeast(Utils.getMinecraft().displayHeight / 1080.0F, 0.6F);
    }

    private final float getScreenWidth() {
        return Utils.getMinecraft().displayWidth / this.getScale();
    }

    private final float getPreviewScale() {
        return RangesKt.coerceAtLeast(MathKt.roundToInt(PREVIEW_SCALE * this.getScale()), 1);
    }

    private final float getScreenHeight() {
        return Utils.getMinecraft().displayHeight / this.getScale();
    }

    private final Rect getWindowRect() {
        return new Rect((this.getScreenWidth() - this.getWindowWidth()) / 2.0F, (this.getScreenHeight() - this.getWindowHeight()) / 2.0F, this.getWindowWidth(), this.getWindowHeight());
    }

    private final float getWindowWidth() {
        return Math.min(MAX_WINDOW_WIDTH, this.getScreenWidth() * 0.94F);
    }

    private final float getWindowHeight() {
        return Math.min(MAX_WINDOW_HEIGHT, this.getScreenHeight() * 0.92F);
    }

    private final Rect getContentRect() {
        Rect window = this.getWindowRect();
        float x = window.getX() + SIDEBAR_WIDTH + PADDING;
        float y = window.getY() + HEADER_HEIGHT;
        return new Rect(x, y, window.getRight() - PADDING - SCROLLBAR_GUTTER - x, window.getBottom() - PADDING - y);
    }

    private final boolean isSearching() {
        return !StringsKt.isBlank(this.searchField.getText());
    }

    private final boolean isPopupOpen() {
        return this.choicePopup != null || this.columnsPopup != null || this.rulesPopup != null;
    }

    private final Category getSelectedCategory() {
        Category selected = null;

        for (Category category : this.spec.getCategories()) {
            if (Intrinsics.areEqual(category.getId(), this.spec.getUiState().getSelectedCategory())) {
                selected = category;
                break;
            }
        }

        return selected == null ? CollectionsKt.first(this.spec.getCategories()) : selected;
    }

    public final void draw(int pixelX, int pixelY) {
        this.mouseX = pixelX / this.getScale();
        this.mouseY = pixelY / this.getScale();
        this.animations.beginFrame();
        this.tooltip = null;
        this.opacity = this.animations.approach(this.opacity, 1.0F, FADE_IN_SPEED);
        this.groupLayouts = this.layoutGroups();
        this.clampScroll();
        this.scroll = this.animations.approachPixels(this.scroll, this.targetScroll, 18.0F);
        this.groupLayouts = this.layoutGroups();
        this.targetSidebarScroll = RangesKt.coerceIn(this.targetSidebarScroll, 0.0F, this.getMaxSidebarScroll());
        this.sidebarScroll = RangesKt.coerceIn(this.animations.approachPixels(this.sidebarScroll, this.targetSidebarScroll, 18.0F), 0.0F, this.getMaxSidebarScroll());
        this.renderer.begin(this.getScale());

        try {
            this.renderer.setAlpha(this.opacity);
            UiRenderer.drawRectWithDefaults(this.renderer, new Rect(0.0F, 0.0F, this.getScreenWidth(), this.getScreenHeight()), 0.0F, UiColors.BACKDROP, 0, 8, null);
            this.renderer.drawShadow(this.getWindowRect(), WINDOW_RADIUS, UiColors.SHADOW, 40.0F, 12.0F);
            this.renderer.drawRect(this.getWindowRect(), WINDOW_RADIUS, UiColors.WINDOW_BACKGROUND, UiColors.WINDOW_BORDER);
            this.drawSidebar();
            this.drawHeader();
            this.drawContent();
            this.drawScrollbar();
            this.drawChoicePopup();
            this.drawColumnsPopup();
            this.drawRulesPopup();
            this.drawTooltip();
        } finally {
            this.renderer.end();
        }
    }

    public final void mouseClicked(int pixelX, int pixelY) {
        float x = pixelX / this.getScale();
        float y = pixelY / this.getScale();
        if (this.choicePopup != null) {
            this.clickChoicePopup(this.choicePopup, x, y);
            return;
        }

        if (this.columnsPopup != null) {
            this.clickColumnsPopup(this.columnsPopup, x, y);
            return;
        }

        if (this.rulesPopup != null) {
            this.clickRulesPopup(this.rulesPopup, x, y);
            return;
        }

        if (this.getCloseRect().contains(x, y)) {
            this.onClose.invoke();
            return;
        }

        if (this.getSearchRect().contains(x, y)) {
            this.stopEditing(true);
            this.searchFocused = true;
            this.searchField
                .moveCursor(
                    getCursorIndexWithDefaults(this, this.searchField.getText(), this.getSearchTextRect(), x, 14.0F, UiFonts.INSTANCE.getRegular(), 0.0F, 32, null),
                    false
                );
            this.dragState = SearchTextDrag.INSTANCE;
            return;
        }

        this.searchFocused = false;

        for (SidebarEntry entry : this.layoutSidebar()) {
            if (entry instanceof SidebarParent) {
                SidebarParent parent = (SidebarParent)entry;
                if (parent.getRect().contains(x, y)) {
                    this.stopEditing(true);
                    this.spec.getUiState().setSectionCollapsed(parent.getLabel(), !this.spec.getUiState().isSectionCollapsed(parent.getLabel()));
                    return;
                }
            } else {
                if (!(entry instanceof SidebarItem)) {
                    throw new NoWhenBranchMatchedException();
                }

                SidebarItem item = (SidebarItem)entry;
                if (item.getRect().contains(x, y)) {
                    this.stopEditing(true);
                    this.spec.getUiState().setSelectedCategory(item.getCategory().getId());
                    this.searchField.setText("");
                    this.scroll = 0.0F;
                    this.targetScroll = 0.0F;
                    return;
                }
            }
        }

        Rect scrollbarThumb = this.getScrollbarThumb();
        if (scrollbarThumb != null && this.getScrollbarHitbox().contains(x, y)) {
            this.stopEditing(true);
            if (!scrollbarThumb.contains(x, y)) {
                // clicked on the track: centre the thumb on the mouse
                this.scrollThumbTo(y - scrollbarThumb.getHeight() / 2.0F);
            }

            Rect movedThumb = this.getScrollbarThumb();
            this.dragState = new ScrollbarDrag(y - (movedThumb != null ? movedThumb.getY() : y));
            return;
        }

        if (!this.getContentRect().contains(x, y)) {
            this.stopEditing(true);
            return;
        }

        for (GroupLayout groupLayout : this.groupLayouts) {
            ToggleOption masterSwitch = groupLayout.getGroup().getHeaderToggle();
            if (!this.isSearching() && masterSwitch != null && groupLayout.getHeader().contains(x, y)) {
                this.stopEditing(true);
                masterSwitch.set(!masterSwitch.get());
                return;
            }

            if (!this.isSearching()
                && masterSwitch == null
                && !StringsKt.isBlank(groupLayout.getGroup().getName())
                && groupLayout.getHeader().contains(x, y)) {
                this.stopEditing(true);
                this.spec
                    .getUiState()
                    .setCollapsed(
                        groupLayout.getCategory(),
                        groupLayout.getGroup(),
                        !this.spec.getUiState().isCollapsed(groupLayout.getCategory(), groupLayout.getGroup())
                    );
                return;
            }

            OptionRow clickedRow = null;

            for (OptionRow row : groupLayout.getRows()) {
                if (row.getRect().contains(x, y)) {
                    clickedRow = row;
                    break;
                }
            }

            if (clickedRow != null) {
                this.clickRow(clickedRow, x, y);
                return;
            }
        }

        this.stopEditing(true);
    }

    public final void mouseDragged(int pixelX, int pixelY) {
        float x = pixelX / this.getScale();
        float y = pixelY / this.getScale();
        if (this.columnsPopup != null) {
            ColumnsPopup columnsPopup = this.columnsPopup;
            if (columnsPopup.getDraggedColumn() != null) {
                this.dragColumn(columnsPopup, y);
                return;
            }
        }

        if (this.rulesPopup != null) {
            HighlightRulesPopup rulesPopup = this.rulesPopup;
            if (rulesPopup.getDraggedIndex() != null) {
                this.dragRule(rulesPopup, y);
                return;
            }
        }

        DragState dragState = this.dragState;
        if (dragState instanceof SliderDrag) {
            this.setSliderFromMouse(((SliderDrag)dragState).getOption(), ((SliderDrag)dragState).getTrack(), x);
        } else if (dragState instanceof ScrollbarDrag) {
            this.scrollThumbTo(y - ((ScrollbarDrag)dragState).getGrabOffsetY());
        } else if (dragState instanceof TextSelectionDrag) {
            this.optionField
                .moveCursor(
                    this.getCursorIndex(
                        this.getEditedText(((TextSelectionDrag)dragState).getOption()),
                        ((TextSelectionDrag)dragState).getTextArea(),
                        x,
                        14.0F,
                        UiFonts.INSTANCE.getRegular(),
                        this.getFieldTextOffset(((TextSelectionDrag)dragState).getOption())
                    ),
                    true
                );
        } else if (Intrinsics.areEqual(dragState, SearchTextDrag.INSTANCE)) {
            this.searchField
                .moveCursor(
                    getCursorIndexWithDefaults(this, this.searchField.getText(), this.getSearchTextRect(), x, 14.0F, UiFonts.INSTANCE.getRegular(), 0.0F, 32, null),
                    true
                );
        } else if (dragState != null) {
            throw new NoWhenBranchMatchedException();
        }
    }

    public final void mouseReleased() {
        this.dragState = null;
        if (this.columnsPopup != null) {
            this.dropColumn(this.columnsPopup);
        }

        if (this.rulesPopup != null) {
            this.dropRule(this.rulesPopup);
        }
    }

    public final void mouseScrolled(int wheelDelta) {
        if (wheelDelta != 0 && this.columnsPopup == null) {
            HighlightRulesPopup rulesPopup = this.rulesPopup;
            if (rulesPopup == null) {
                ChoicePopup choicePopup = this.choicePopup;
                if (choicePopup != null) {
                    Rect listRect = this.getChoiceListRect(choicePopup, this.getChoicePopupRect(choicePopup));
                    choicePopup.setTargetScroll(
                        RangesKt.coerceIn(choicePopup.getTargetScroll() - MathKt.getSign(wheelDelta) * CHOICE_HEIGHT * 3.0F, 0.0F, this.getMaxChoiceScroll(choicePopup, listRect))
                    );
                } else if (this.mouseX < this.getWindowRect().getX() + SIDEBAR_WIDTH) {
                    this.targetSidebarScroll = RangesKt.coerceIn(this.targetSidebarScroll - MathKt.getSign(wheelDelta) * SCROLL_STEP, 0.0F, this.getMaxSidebarScroll());
                } else {
                    this.targetScroll = this.targetScroll - MathKt.getSign(wheelDelta) * SCROLL_STEP;
                    this.clampScroll();
                }
            } else if (rulesPopup.getColorPickerIndex() == null) {
                rulesPopup.setTargetScroll(
                    RangesKt.coerceAtLeast(rulesPopup.getTargetScroll() - MathKt.getSign(wheelDelta) * RULE_HEIGHT * 2.0F, 0.0F)
                );
            }
        }
    }

    public final boolean keyTyped(char typedChar, int keyCode, boolean shiftDown, boolean ctrlDown) {
        if (this.listeningKeybind != null) {
            int boundKey;
            switch (keyCode) {
                case Keyboard.KEY_ESCAPE:
                case Keyboard.KEY_BACK:
                    boundKey = Keyboard.KEY_NONE;
                    break;
                default:
                    boundKey = keyCode;
            }

            this.listeningKeybind.set(boundKey);
            this.listeningKeybind = null;
            return true;
        }

        HighlightRulesPopup rulesPopup = this.rulesPopup;
        if (rulesPopup != null) {
            if (rulesPopup.getColorPickerIndex() != null && rulesPopup.isHexFieldFocused()) {
                switch (rulesPopup.getHexField().handleKey(typedChar, keyCode, shiftDown, ctrlDown)) {
                    case Changed:
                        Integer color = this.parseHexColor(rulesPopup.getHexField().getText());
                        if (color != null) {
                            rulesPopup.setPickedColor(color);
                        }
                        break;
                    case Commit:
                    case Cancel:
                        rulesPopup.setHexFieldFocused(false);
                        break;
                    case Used:
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            } else if (rulesPopup.getColorPickerIndex() != null) {
                if (keyCode == Keyboard.KEY_ESCAPE) {
                    rulesPopup.closeColorPicker();
                }
            } else if (rulesPopup.getEditingIndex() != null) {
                switch (rulesPopup.getRuleField().handleKey(typedChar, keyCode, shiftDown, ctrlDown)) {
                    case Changed:
                        rulesPopup.applyRuleText();
                        break;
                    case Commit:
                    case Cancel:
                        rulesPopup.resetEditingIndex();
                        break;
                    case Used:
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
            } else if (keyCode == Keyboard.KEY_ESCAPE) {
                this.rulesPopup = null;
            }

            return true;
        }

        if (this.columnsPopup != null) {
            switch (keyCode) {
                case Keyboard.KEY_ESCAPE:
                case Keyboard.KEY_RETURN:
                    this.columnsPopup = null;
                    // fall through
                default:
                    return true;
            }
        }

        ChoicePopup choicePopup = this.choicePopup;
        if (choicePopup != null) {
            if (keyCode == Keyboard.KEY_ESCAPE) {
                this.choicePopup = null;
            } else if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
                Integer firstMatch = CollectionsKt.firstOrNull(choicePopup.getVisibleIndices());
                if (firstMatch != null) {
                    this.selectChoice(choicePopup, firstMatch);
                }
            } else if (choicePopup.isSearchable()
                && choicePopup.getFilterField().handleKey(typedChar, keyCode, shiftDown, ctrlDown) == TextFieldResult.Changed) {
                choicePopup.applyFilter();
            }

            return true;
        }

        StringOption stringOption = this.editedText;
        if (stringOption != null) {
            switch (this.optionField.handleKey(typedChar, keyCode, shiftDown, ctrlDown)) {
                case Changed:
                    stringOption.set(this.optionField.getText());
                    break;
                case Commit:
                    this.stopEditing(true);
                    break;
                case Cancel:
                    this.stopEditing(false);
                    break;
                case Used:
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }

            return true;
        }

        if (this.editedSlider != null) {
            switch (this.sliderField.handleKey(typedChar, keyCode, shiftDown, ctrlDown)) {
                case Changed:
                case Used:
                    break;
                case Commit:
                    this.stopSliderEdit(true);
                    break;
                case Cancel:
                    this.stopSliderEdit(false);
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }

            return true;
        }

        if (this.searchFocused) {
            switch (this.searchField.handleKey(typedChar, keyCode, shiftDown, ctrlDown)) {
                case Changed:
                    this.targetScroll = 0.0F;
                    break;
                case Commit:
                    this.searchFocused = false;
                    break;
                case Cancel:
                    if (this.searchField.getText().length() == 0) {
                        this.searchFocused = false;
                    } else {
                        this.searchField.setText("");
                    }
                    break;
                case Used:
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }

            return true;
        }

        if (keyCode == Keyboard.KEY_ESCAPE) {
            this.onClose.invoke();
            return true;
        }

        // any other printable character starts a search
        if (typedChar >= ' ' && typedChar != 127 && !ctrlDown) {
            this.searchFocused = true;
            this.searchField.handleKey(typedChar, keyCode, shiftDown, ctrlDown);
            this.targetScroll = 0.0F;
            return true;
        }

        return false;
    }

    public final void onClosed() {
        this.stopEditing(true);
    }

    private final void clickRow(OptionRow optionRow, float x, float y) {
        Option option = optionRow.getOption();
        if (!(option instanceof StringOption) || !Intrinsics.areEqual(this.editedText, option)) {
            this.stopEditing(true);
        }

        if (option.isModified() && this.getResetRect(optionRow).contains(x, y)) {
            option.reset();
        } else if (option.isEnabled()) {
            Rect controlRect = this.getControlRect(optionRow);
            if (option instanceof ToggleOption) {
                ((ToggleOption)option).set(!((ToggleOption)option).get());
            } else if (option instanceof SliderOption) {
                if (this.getSliderValueRect(controlRect).contains(x, y)) {
                    this.startSliderEdit((SliderOption)option);
                } else if (this.getSliderHitbox(controlRect).contains(x, y)) {
                    Rect track = this.getSliderTrack(controlRect);
                    this.setSliderFromMouse((SliderOption)option, track, x);
                    this.dragState = new SliderDrag((SliderOption)option, track);
                }
            } else if (option instanceof StringOption) {
                if (((StringOption)option).isSecret() && this.getEyeRect(controlRect).contains(x, y)) {
                    if (!this.revealedOptions.remove(option)) {
                        this.revealedOptions.add((StringOption)option);
                    }

                    return;
                }

                if (!controlRect.contains(x, y)) {
                    return;
                }

                if (!Intrinsics.areEqual(this.editedText, option)) {
                    this.editedText = (StringOption)option;
                    this.originalText = ((StringOption)option).get();
                    this.optionField.setText(((StringOption)option).get());
                }

                Rect textRect = this.getFieldTextRect(controlRect, (StringOption)option);
                this.optionField
                    .moveCursor(
                        this.getCursorIndex(
                            this.getEditedText((StringOption)option),
                            textRect,
                            x,
                            14.0F,
                            UiFonts.INSTANCE.getRegular(),
                            this.getFieldTextOffset((StringOption)option)
                        ),
                        false
                    );
                this.dragState = new TextSelectionDrag((StringOption)option, textRect);
            } else if (option instanceof ChoiceOption) {
                if (controlRect.contains(x, y)) {
                    this.openChoicePopup(
                        new ChoicePopup(
                            option,
                            controlRect,
                            this.getChoiceLabels((ChoiceOption)option),
                            this.getSelectedIndex((ChoiceOption<?>)option),
                            this.getChoiceColors((ChoiceOption)option),
                            index -> {
                                this.setChoice((ChoiceOption)option, index);
                                return Unit.INSTANCE;
                            }
                        )
                    );
                }
            } else if (option instanceof SoundOption) {
                if (controlRect.contains(x, y)) {
                    List<String> sounds = ((SoundOption)option).getSoundNames();
                    this.openChoicePopup(new ChoicePopup(option, controlRect, sounds, sounds.indexOf(option.get()), null, index -> {
                        option.set(sounds.get(index));
                        SoundNames.INSTANCE.play(sounds.get(index));
                        return Unit.INSTANCE;
                    }));
                }
            } else if (option instanceof ColumnsOption) {
                if (controlRect.contains(x, y)) {
                    this.columnsPopup = new ColumnsPopup((ColumnsOption)option, controlRect);
                }
            } else if (option instanceof HighlightRulesOption) {
                if (controlRect.contains(x, y)) {
                    this.rulesPopup = new HighlightRulesPopup((HighlightRulesOption)option, controlRect);
                }
            } else {
                if (!(option instanceof KeybindOption)) {
                    throw new NoWhenBranchMatchedException();
                }

                if (((KeybindOption)option).get() != 0 && this.getKeybindClearRect(controlRect).contains(x, y)) {
                    option.set(0);
                } else if (controlRect.contains(x, y)) {
                    this.listeningKeybind = (KeybindOption)option;
                }
            }
        }
    }

    private final void stopEditing(boolean commit) {
        this.stopSliderEdit(commit);
        if (this.editedText != null) {
            if (!commit) {
                this.editedText.set(this.originalText);
            }

            this.editedText = null;
            if (this.dragState instanceof TextSelectionDrag) {
                this.dragState = null;
            }
        }
    }

    private final void startSliderEdit(SliderOption sliderOption) {
        this.editedSlider = sliderOption;
        this.sliderField.setText(String.valueOf(sliderOption.get().intValue()));
    }

    private final void stopSliderEdit(boolean commit) {
        if (this.editedSlider != null) {
            SliderOption sliderOption = this.editedSlider;
            this.editedSlider = null;
            if (commit) {
                Integer typedValue = StringsKt.toIntOrNull(this.sliderField.getText());
                if (typedValue != null) {
                    sliderOption.set(typedValue);
                }
            }
        }
    }

    private final void drawSidebar() {
        Rect window = this.getWindowRect();
        this.renderer.pushClip(new Rect(window.getX(), window.getY(), SIDEBAR_WIDTH, window.getHeight()));
        UiRenderer.drawRectWithDefaults(this.renderer, window, WINDOW_RADIUS, UiColors.SIDEBAR_BACKGROUND, 0, 8, null);
        this.renderer.popClip();
        this.renderer.drawText(
            "Loam",
            window.getX() + PADDING,
            window.getY() + 26.0F,
            22.0F,
            UiColors.TEXT_PRIMARY,
            UiFonts.INSTANCE.getSemiBold()
        );
        String version = 'v' + BuildInfoLoader.getBuildInfo().getVersion();
        float versionX = window.getX() + PADDING + this.renderer.getTextWidth("Loam", 22.0F, UiFonts.INSTANCE.getSemiBold()) + 8.0F;
        float versionY = window.getY()
            + 26.0F
            + this.renderer.getLineHeight(22.0F, UiFonts.INSTANCE.getSemiBold()) / 2.0F
            - this.renderer.getLineHeight(12.0F, UiFonts.INSTANCE.getMedium()) / 2.0F;
        this.renderer.drawText(version, versionX, versionY, 12.0F, UiColors.TEXT_FAINT, UiFonts.INSTANCE.getMedium());
        Rect searchRect = this.getSearchRect();
        float searchHover = Animator.animateToggleWithDefaults(this.animations, "search-hover", searchRect.contains(this.mouseX, this.mouseY), 0.0F, 4, null);
        this.renderer.drawRect(
            searchRect,
            8.0F,
            UiColors.FIELD_BACKGROUND,
            this.searchFocused ? UiColors.FIELD_BORDER_FOCUSED : ColorMath.mix(UiColors.FIELD_BORDER, UiColors.FIELD_BORDER_HOVER, searchHover)
        );
        this.renderer.drawIcon(
            "magnify",
            new Rect(searchRect.getX() + 10.0F, searchRect.getCenterY() - 8.0F, 16.0F, 16.0F),
            this.searchFocused ? UiColors.TEXT_SECONDARY : UiColors.TEXT_FAINT
        );
        this.drawTextInput(this.searchField, this.searchField.getText(), this.getSearchTextRect(), 14.0F, this.searchFocused, "Search settings", 0.0F);
        this.renderer.pushClip(new Rect(window.getX(), window.getY() + SIDEBAR_TOP - 6.0F, SIDEBAR_WIDTH, window.getHeight() - SIDEBAR_TOP));

        for (SidebarEntry entry : this.layoutSidebar()) {
            if (entry instanceof SidebarParent) {
                SidebarParent parent = (SidebarParent)entry;
                boolean collapsed = this.spec.getUiState().isSectionCollapsed(parent.getLabel());
                Rect entryRect = parent.getRect();
                float hover = Animator.animateToggleWithDefaults(
                    this.animations,
                    TuplesKt.to("section-hover", parent.getLabel()),
                    entryRect.contains(this.mouseX, this.mouseY) && !this.isPopupOpen(),
                    0.0F,
                    4,
                    null
                );
                UiRenderer.drawRectWithDefaults(this.renderer, entryRect, 8.0F, ColorMath.mix(0, UiColors.ROW_HOVER, hover), 0, 8, null);
                this.renderer
                    .drawIcon(
                        "gamepad-variant",
                        new Rect(entryRect.getX() + 12.0F, entryRect.getCenterY() - 9.0F, 18.0F, 18.0F),
                        ColorMath.mix(UiColors.TEXT_FAINT, UiColors.TEXT_MUTED, hover)
                    );
                this.renderer
                    .drawText(
                        parent.getLabel(),
                        entryRect.getX() + 40.0F,
                        entryRect.getCenterY() - this.renderer.getLineHeight(15.0F, UiFonts.INSTANCE.getMedium()) / 2.0F,
                        15.0F,
                        ColorMath.mix(UiColors.TEXT_MUTED, UiColors.TEXT_PRIMARY, hover * 0.6F),
                        UiFonts.INSTANCE.getMedium()
                    );
                String chevron = collapsed ? "chevron-right" : "chevron-down";
                this.renderer
                    .drawIcon(
                        chevron,
                        new Rect(entryRect.getRight() - 26.0F, entryRect.getCenterY() - 8.0F, 16.0F, 16.0F),
                        UiColors.TEXT_FAINT
                    );
            } else {
                if (!(entry instanceof SidebarItem)) {
                    throw new NoWhenBranchMatchedException();
                }

                SidebarItem item = (SidebarItem)entry;
                Category category = item.getCategory();
                Rect entryRect = item.getRect();
                boolean selected = !this.isSearching() && Intrinsics.areEqual(category, this.getSelectedCategory());
                float hover = Animator.animateToggleWithDefaults(
                    this.animations,
                    TuplesKt.to("category-hover", category.getId()),
                    entryRect.contains(this.mouseX, this.mouseY) && !this.isPopupOpen(),
                    0.0F,
                    4,
                    null
                );
                float selection = Animator.animateToggleWithDefaults(this.animations, TuplesKt.to("category-selected", category.getId()), selected, 0.0F, 4, null);
                UiRenderer.drawRectWithDefaults(
                    this.renderer, entryRect, 8.0F, ColorMath.mix(ColorMath.mix(0, UiColors.ROW_HOVER, hover), UiColors.ITEM_HIGHLIGHT, selection), 0, 8, null
                );
                this.renderer
                    .drawIcon(
                        category.getIcon(),
                        new Rect(entryRect.getX() + 12.0F, entryRect.getCenterY() - 9.0F, 18.0F, 18.0F),
                        ColorMath.mix(UiColors.TEXT_FAINT, UiColors.ACCENT, selection)
                    );
                int textColor = ColorMath.mix(UiColors.TEXT_MUTED, UiColors.TEXT_PRIMARY, Math.max(selection, hover * 0.6F));
                this.renderer
                    .drawText(
                        category.getName(),
                        entryRect.getX() + 40.0F,
                        entryRect.getCenterY() - this.renderer.getLineHeight(15.0F, UiFonts.INSTANCE.getMedium()) / 2.0F,
                        15.0F,
                        textColor,
                        UiFonts.INSTANCE.getMedium()
                    );
            }
        }

        this.renderer.popClip();
    }

    private final void drawHeader() {
        Rect window = this.getWindowRect();
        float x = this.getContentRect().getX();
        this.renderer.drawText(
            this.isSearching() ? "Search" : this.getSelectedCategory().getName(),
            x,
            window.getY() + 24.0F,
            24.0F,
            UiColors.TEXT_PRIMARY,
            UiFonts.INSTANCE.getSemiBold()
        );
        if (this.isSearching()) {
            UiRenderer.drawTextWithDefaults(
                this.renderer,
                "Results for \"" + StringsKt.trim(this.searchField.getText()).toString() + '"',
                x,
                window.getY() + 56.0F,
                14.0F,
                UiColors.TEXT_MUTED,
                null,
                32,
                null
            );
        }

        Rect closeRect = this.getCloseRect();
        float closeHover = Animator.animateToggleWithDefaults(
            this.animations, "close-hover", closeRect.contains(this.mouseX, this.mouseY) && !this.isPopupOpen(), 0.0F, 4, null
        );
        this.renderer.drawIcon("close", closeRect.inset(7.0F), ColorMath.mix(UiColors.DANGER, UiColors.DANGER_HOVER, closeHover));
    }

    private final void drawContent() {
        this.renderer.pushClip(this.getContentRect());
        if (this.groupLayouts.isEmpty()) {
            this.renderer.drawCenteredText(
                this.isSearching() ? "No settings match your search" : "Nothing here yet",
                new Rect(this.getContentRect().getX(), this.getContentRect().getY(), this.getContentRect().getWidth(), 120.0F),
                15.0F,
                UiColors.TEXT_FAINT,
                UiFonts.INSTANCE.getMedium()
            );
        }

        for (GroupLayout groupLayout : this.groupLayouts) {
            if (!(groupLayout.getRect().getBottom() < this.getContentRect().getY()) && !(groupLayout.getRect().getY() > this.getContentRect().getBottom())) {
                this.drawGroup(groupLayout);
            }
        }

        this.renderer.popClip();
    }

    private final void drawGroup(GroupLayout groupLayout) {
        UiRenderer.drawRectWithDefaults(this.renderer, groupLayout.getRect(), 12.0F, UiColors.GROUP_BACKGROUND, 0, 8, null);
        if (this.isSearching() || !StringsKt.isBlank(groupLayout.getGroup().getName())) {
            Rect header = groupLayout.getHeader();
            ToggleOption masterSwitch = this.isSearching() ? null : groupLayout.getGroup().getHeaderToggle();
            boolean collapsed = !this.isSearching() && this.spec.getUiState().isCollapsed(groupLayout.getCategory(), groupLayout.getGroup());
            float hover = Animator.animateToggleWithDefaults(
                this.animations,
                TuplesKt.to("group-hover", groupLayout.getKey()),
                !this.isSearching()
                    && header.contains(this.mouseX, this.mouseY)
                    && this.getContentRect().contains(this.mouseX, this.mouseY)
                    && !this.isPopupOpen(),
                0.0F,
                4,
                null
            );
            String title = this.isSearching()
                ? groupLayout.getCategory().getName() + " / " + groupLayout.getGroup().getName()
                : groupLayout.getGroup().getName();

            float titleX = header.getX() + 18.0F;
            if (!this.isSearching() && masterSwitch == null) {
                this.renderer
                    .drawIcon(
                        collapsed ? "chevron-right" : "chevron-down",
                        new Rect(header.getX() + 14.0F, header.getCenterY() - 9.0F, 18.0F, 18.0F),
                        ColorMath.mix(UiColors.TEXT_FAINT, UiColors.TEXT_SECONDARY, hover)
                    );
                titleX = header.getX() + 40.0F;
            }

            if (masterSwitch != null) {
                this.drawSwitch(masterSwitch, new Rect(header.getRight() - 24.0F - 40.0F, header.getCenterY() - 11.0F, 40.0F, 22.0F), 1.0F);
            }

            float titleY = header.getCenterY() - this.renderer.getLineHeight(16.0F, UiFonts.INSTANCE.getSemiBold()) / 2.0F;
            this.renderer
                .drawText(
                    title,
                    titleX,
                    titleY,
                    16.0F,
                    ColorMath.mix(UiColors.TEXT_SECONDARY, UiColors.TEXT_PRIMARY, hover),
                    UiFonts.INSTANCE.getSemiBold()
                );
            if (groupLayout.getGroup().getDescription().length() > 0) {
                float descriptionX = titleX + this.renderer.getTextWidth(title, 16.0F, UiFonts.INSTANCE.getSemiBold()) + 12.0F;
                UiRenderer.drawTextWithDefaults(
                    this.renderer,
                    groupLayout.getGroup().getDescription(),
                    descriptionX,
                    header.getCenterY() - UiRenderer.getLineHeightWithDefaults(this.renderer, 13.0F, null, 2, null) / 2.0F,
                    13.0F,
                    UiColors.TEXT_FAINT,
                    null,
                    32,
                    null
                );
            }
        }

        for (OptionRow optionRow : groupLayout.getRows()) {
            if (!(optionRow.getRect().getBottom() < this.getContentRect().getY()) && !(optionRow.getRect().getY() > this.getContentRect().getBottom())) {
                this.drawRow(optionRow);
            }
        }
    }

    private final void drawRow(OptionRow optionRow) {
        Option option = optionRow.getOption();
        Rect rowRect = optionRow.getRect();
        boolean enabled = option.isEnabled();
        float alpha = enabled ? 1.0F : 0.4F;
        boolean hovered = this.getContentRect().contains(this.mouseX, this.mouseY) && rowRect.contains(this.mouseX, this.mouseY) && !this.isPopupOpen();
        float hover = Animator.animateToggleWithDefaults(this.animations, TuplesKt.to("row-hover", option), hovered && enabled, 0.0F, 4, null);
        if (hover > 0.01F) {
            UiRenderer.drawRectWithDefaults(
                this.renderer,
                new Rect(rowRect.getX() + 6.0F, rowRect.getY() + 4.0F, rowRect.getWidth() - 12.0F, rowRect.getHeight() - 8.0F),
                8.0F,
                ColorMath.multiplyAlpha(UiColors.ROW_HOVER, hover),
                0,
                8,
                null
            );
        }

        Rect controlRect = this.getControlRect(optionRow);
        Rect resetRect = this.getResetRect(optionRow);
        float textRight = (option.isModified() ? resetRect.getX() : controlRect.getX()) - 16.0F;
        float textWidth = textRight - (rowRect.getX() + 18.0F);
        float titleHeight = this.renderer.getLineHeight(15.0F, UiFonts.INSTANCE.getMedium());
        if (option.getDescription().length() == 0) {
            this.renderer
                .drawText(
                    this.ellipsize(option.getName(), textWidth, 15.0F, UiFonts.INSTANCE.getMedium()),
                    rowRect.getX() + 18.0F,
                    rowRect.getCenterY() - titleHeight / 2.0F,
                    15.0F,
                    ColorMath.multiplyAlpha(UiColors.TEXT_PRIMARY, alpha),
                    UiFonts.INSTANCE.getMedium()
                );
        } else {
            float descriptionHeight = UiRenderer.getLineHeightWithDefaults(this.renderer, 13.0F, null, 2, null);
            float titleY = rowRect.getCenterY() - (titleHeight + 3.0F + descriptionHeight) / 2.0F;
            this.renderer
                .drawText(
                    this.ellipsize(option.getName(), textWidth, 15.0F, UiFonts.INSTANCE.getMedium()),
                    rowRect.getX() + 18.0F,
                    titleY,
                    15.0F,
                    ColorMath.multiplyAlpha(UiColors.TEXT_PRIMARY, alpha),
                    UiFonts.INSTANCE.getMedium()
                );
            String description = this.ellipsize(option.getDescription(), textWidth, 13.0F, UiFonts.INSTANCE.getRegular());
            UiRenderer.drawTextWithDefaults(
                this.renderer, description, rowRect.getX() + 18.0F, titleY + titleHeight + 3.0F, 13.0F, ColorMath.multiplyAlpha(UiColors.TEXT_MUTED, alpha), null, 32, null
            );
            if (!Intrinsics.areEqual(description, option.getDescription()) && hovered && this.mouseX < textRight) {
                this.tooltip = option.getDescription();
            }
        }

        if (option.isModified()) {
            float resetHover = Animator.animateToggleWithDefaults(
                this.animations,
                TuplesKt.to("reset-hover", option),
                resetRect.contains(this.mouseX, this.mouseY) && hovered,
                0.0F,
                4,
                null
            );
            UiRenderer.drawRectWithDefaults(this.renderer, resetRect, 6.0F, ColorMath.mix(0, UiColors.ITEM_HIGHLIGHT, resetHover), 0, 8, null);
            this.renderer.drawIcon(
                "restore",
                resetRect.inset(6.0F),
                ColorMath.mix(UiColors.TEXT_FAINT, UiColors.TEXT_PRIMARY, resetHover)
            );
            if (resetHover > 0.5F) {
                this.tooltip = "Reset to default";
            }
        }

        if (option instanceof ToggleOption) {
            this.drawSwitch((ToggleOption)option, controlRect, alpha);
        } else if (option instanceof SliderOption) {
            this.drawSlider((SliderOption)option, controlRect, alpha);
        } else if (option instanceof StringOption) {
            this.drawTextField((StringOption)option, controlRect, alpha);
        } else if (option instanceof ChoiceOption) {
            this.drawDropdown(option, ((ChoiceOption)option).getSelectedLabel(), controlRect, alpha, this.getSelectedColor((ChoiceOption)option));
        } else if (option instanceof SoundOption) {
            drawDropdownWithDefaults(this, option, ((SoundOption)option).get(), controlRect, alpha, null, 16, null);
        } else if (option instanceof ColumnsOption) {
            drawDropdownWithDefaults(this, option, ((ColumnsOption)option).getSummary(), controlRect, alpha, null, 16, null);
        } else if (option instanceof HighlightRulesOption) {
            drawDropdownWithDefaults(this, option, ((HighlightRulesOption)option).getSummary(), controlRect, alpha, null, 16, null);
        } else {
            if (!(option instanceof KeybindOption)) {
                throw new NoWhenBranchMatchedException();
            }

            this.drawKeybind((KeybindOption)option, controlRect, alpha);
        }
    }

    private final void drawSwitch(ToggleOption option, Rect rect, float alpha) {
        float progress = this.animations.animateToggle(TuplesKt.to("switch", option), option.get(), 18.0F);
        UiRenderer.drawRectWithDefaults(
            this.renderer, rect, rect.getHeight() / 2.0F, ColorMath.multiplyAlpha(ColorMath.mix(UiColors.SWITCH_OFF, UiColors.ACCENT_FILL, progress), alpha), 0, 8, null
        );
        float knobSize = rect.getHeight() - 6.0F;
        UiRenderer.drawRectWithDefaults(
            this.renderer,
            new Rect(rect.getX() + 3.0F + (rect.getWidth() - knobSize - 6.0F) * progress, rect.getY() + 3.0F, knobSize, knobSize),
            knobSize / 2.0F,
            ColorMath.multiplyAlpha(UiColors.KNOB, alpha),
            0,
            8,
            null
        );
    }

    private final void drawSlider(SliderOption sliderOption, Rect rect, float alpha) {
        Rect track = this.getSliderTrack(rect);
        float fraction = this.animations.animate(TuplesKt.to("slider", sliderOption), this.getSliderFraction(sliderOption), 24.0F);
        Pair<String, SliderOption> hoverKey = TuplesKt.to("slider-hover", sliderOption);
        boolean active = this.getSliderHitbox(rect).contains(this.mouseX, this.mouseY);
        if (!active) {
            SliderDrag sliderDrag = this.dragState instanceof SliderDrag ? (SliderDrag)this.dragState : null;
            active = Intrinsics.areEqual(sliderDrag != null ? sliderDrag.getOption() : null, sliderOption);
        }

        float hover = Animator.animateToggleWithDefaults(this.animations, hoverKey, active, 0.0F, 4, null);
        UiRenderer.drawRectWithDefaults(this.renderer, track, 2.0F, ColorMath.multiplyAlpha(UiColors.TRACK, alpha), 0, 8, null);
        UiRenderer.drawRectWithDefaults(
            this.renderer,
            new Rect(track.getX(), track.getY(), track.getWidth() * fraction, track.getHeight()),
            2.0F,
            ColorMath.multiplyAlpha(UiColors.ACCENT_FILL, alpha),
            0,
            8,
            null
        );
        float knobSize = 14.0F + hover * 2.0F;
        this.renderer
            .drawShadow(
                new Rect(track.getX() + track.getWidth() * fraction - knobSize / 2.0F, track.getCenterY() - knobSize / 2.0F, knobSize, knobSize),
                knobSize / 2.0F,
                ColorMath.multiplyAlpha(0x66000000, alpha),
                4.0F,
                1.0F
            );
        UiRenderer.drawRectWithDefaults(
            this.renderer,
            new Rect(track.getX() + track.getWidth() * fraction - knobSize / 2.0F, track.getCenterY() - knobSize / 2.0F, knobSize, knobSize),
            knobSize / 2.0F,
            ColorMath.multiplyAlpha(UiColors.KNOB, alpha),
            0,
            8,
            null
        );
        this.drawSliderValue(sliderOption, this.getSliderValueRect(rect), alpha);
    }

    private final void drawSliderValue(SliderOption sliderOption, Rect rect, float alpha) {
        boolean editing = Intrinsics.areEqual(this.editedSlider, sliderOption);
        float hover = Animator.animateToggleWithDefaults(
            this.animations,
            TuplesKt.to("slider-value", sliderOption),
            rect.contains(this.mouseX, this.mouseY),
            0.0F,
            4,
            null
        );
        int borderColor = editing ? UiColors.FIELD_BORDER_FOCUSED : ColorMath.mix(UiColors.FIELD_BORDER, UiColors.FIELD_BORDER_HOVER, hover);
        this.renderer.drawRect(rect, 6.0F, ColorMath.multiplyAlpha(UiColors.FIELD_BACKGROUND, alpha), ColorMath.multiplyAlpha(borderColor, alpha));
        if (editing) {
            float textOffset = (UiRenderer.getTextWidthWithDefaults(this.renderer, this.sliderField.getText(), 14.0F, null, 4, null) - rect.getWidth()) / 2.0F;
            this.drawTextInput(this.sliderField, this.sliderField.getText(), rect, 14.0F, true, "", textOffset);
        } else {
            UiRenderer.drawCenteredTextWithDefaults(
                this.renderer, String.valueOf(sliderOption.get().intValue()), rect, 14.0F, ColorMath.multiplyAlpha(UiColors.TEXT_SECONDARY, alpha), null, 16, null
            );
        }
    }

    private final void drawTextField(StringOption stringOption, Rect rect, float alpha) {
        boolean editing = Intrinsics.areEqual(this.editedText, stringOption);
        float hover = Animator.animateToggleWithDefaults(
            this.animations,
            TuplesKt.to("field-hover", stringOption),
            rect.contains(this.mouseX, this.mouseY) && stringOption.isEnabled(),
            0.0F,
            4,
            null
        );
        int borderColor = editing ? UiColors.FIELD_BORDER_FOCUSED : ColorMath.mix(UiColors.FIELD_BORDER, UiColors.FIELD_BORDER_HOVER, hover);
        this.renderer.drawRect(rect, 8.0F, ColorMath.multiplyAlpha(UiColors.FIELD_BACKGROUND, alpha), ColorMath.multiplyAlpha(borderColor, alpha));
        if (stringOption.isSecret()) {
            Rect eyeRect = this.getEyeRect(rect);
            float eyeHover = Animator.animateToggleWithDefaults(
                this.animations,
                TuplesKt.to("eye-hover", stringOption),
                eyeRect.contains(this.mouseX, this.mouseY),
                0.0F,
                4,
                null
            );
            this.renderer
                .drawIcon(
                    this.revealedOptions.contains(stringOption) ? "eye-off-outline" : "eye-outline",
                    eyeRect.inset(7.0F),
                    ColorMath.multiplyAlpha(ColorMath.mix(UiColors.TEXT_FAINT, UiColors.TEXT_PRIMARY, eyeHover), alpha)
                );
        }

        Rect textRect = this.getFieldTextRect(rect, stringOption);
        if (editing) {
            this.drawTextInput(
                this.optionField,
                this.getEditedText(stringOption),
                textRect,
                14.0F,
                true,
                stringOption.getPlaceholder(),
                this.getFieldTextOffset(stringOption)
            );
        } else {
            String visibleText = this.ellipsize(this.maskText(stringOption, stringOption.get()), textRect.getWidth(), 14.0F, UiFonts.INSTANCE.getRegular());
            boolean empty = stringOption.get().length() == 0;
            float textY = textRect.getCenterY() - UiRenderer.getLineHeightWithDefaults(this.renderer, 14.0F, null, 2, null) / 2.0F;
            UiRenderer.drawTextWithDefaults(
                this.renderer,
                empty ? stringOption.getPlaceholder() : visibleText,
                textRect.getX(),
                textY,
                14.0F,
                ColorMath.multiplyAlpha(empty ? UiColors.TEXT_FAINT : UiColors.TEXT_PRIMARY, alpha),
                null,
                32,
                null
            );
        }
    }

    private final void drawDropdown(Option<?> option, String value, Rect rect, float alpha, Integer color) {
        boolean open = Intrinsics.areEqual(this.choicePopup != null ? this.choicePopup.getOption() : null, option)
            || Intrinsics.areEqual(this.columnsPopup != null ? this.columnsPopup.getOption() : null, option);

        float hover = Animator.animateToggleWithDefaults(
            this.animations,
            TuplesKt.to("dropdown-hover", option),
            rect.contains(this.mouseX, this.mouseY) && option.isEnabled() && !this.isPopupOpen(),
            0.0F,
            4,
            null
        );
        int borderColor = open ? UiColors.FIELD_BORDER_FOCUSED : ColorMath.mix(UiColors.FIELD_BORDER, UiColors.FIELD_BORDER_HOVER, hover);
        this.renderer.drawRect(rect, 8.0F, ColorMath.multiplyAlpha(UiColors.FIELD_BACKGROUND, alpha), ColorMath.multiplyAlpha(borderColor, alpha));
        String visibleText = this.ellipsize(value, rect.getWidth() - 46.0F, 14.0F, UiFonts.INSTANCE.getMedium());
        int textColor = color != null ? this.ensureReadable(color) : UiColors.TEXT_PRIMARY;
        this.renderer
            .drawText(
                visibleText,
                rect.getX() + 12.0F,
                rect.getCenterY() - this.renderer.getLineHeight(14.0F, UiFonts.INSTANCE.getMedium()) / 2.0F,
                14.0F,
                ColorMath.multiplyAlpha(textColor, alpha),
                UiFonts.INSTANCE.getMedium()
            );
        this.renderer
            .drawIcon(
                "chevron-down",
                new Rect(rect.getRight() - 28.0F, rect.getCenterY() - 9.0F, 18.0F, 18.0F),
                ColorMath.multiplyAlpha(UiColors.TEXT_MUTED, alpha)
            );
    }

    static void drawDropdownWithDefaults(ConfigUi configUi, Option option, String value, Rect rect, float alpha, Integer color, int defaultsMask, Object marker) {
        if ((defaultsMask & 16) != 0) {
            color = null;
        }

        configUi.drawDropdown(option, value, rect, alpha, color);
    }

    private final void drawKeybind(KeybindOption keybindOption, Rect rect, float alpha) {
        boolean listening = Intrinsics.areEqual(this.listeningKeybind, keybindOption);
        float hover = Animator.animateToggleWithDefaults(
            this.animations,
            TuplesKt.to("keybind-hover", keybindOption),
            rect.contains(this.mouseX, this.mouseY) && keybindOption.isEnabled(),
            0.0F,
            4,
            null
        );
        int borderColor = listening ? UiColors.FIELD_BORDER_FOCUSED : ColorMath.mix(UiColors.FIELD_BORDER, UiColors.FIELD_BORDER_HOVER, hover);
        this.renderer.drawRect(rect, 8.0F, ColorMath.multiplyAlpha(UiColors.FIELD_BACKGROUND, alpha), ColorMath.multiplyAlpha(borderColor, alpha));
        boolean bound = keybindOption.get() != 0;
        String label = listening ? "Press a key" : keybindOption.getKeyName();
        String visibleLabel = bound && !listening
            ? this.ellipsize(label, rect.getWidth() - 60.0F, 14.0F, UiFonts.INSTANCE.getMedium())
            : label;

        this.renderer.drawCenteredText(
            visibleLabel,
            rect,
            14.0F,
            ColorMath.multiplyAlpha(listening ? UiColors.TEXT_MUTED : bound ? UiColors.TEXT_PRIMARY : UiColors.TEXT_FAINT, alpha),
            UiFonts.INSTANCE.getMedium()
        );
        if (bound && !listening) {
            Rect clearRect = this.getKeybindClearRect(rect);
            float clearHover = Animator.animateToggleWithDefaults(
                this.animations,
                TuplesKt.to("keybind-clear", keybindOption),
                clearRect.contains(this.mouseX, this.mouseY),
                0.0F,
                4,
                null
            );
            this.renderer
                .drawIcon(
                    "close-circle",
                    clearRect.inset(4.0F),
                    ColorMath.multiplyAlpha(ColorMath.mix(UiColors.DANGER, UiColors.DANGER_HOVER, clearHover), alpha)
                );
        }
    }

    private final void drawTextInput(TextFieldState textFieldState, String text, Rect rect, float textSize, boolean focused, String placeholder, float scrollOffset) {
        float textHeight = UiRenderer.getLineHeightWithDefaults(this.renderer, textSize, null, 2, null);
        float textY = rect.getCenterY() - textHeight / 2.0F;
        this.renderer.pushClip(rect);
        if (text.length() == 0 && placeholder.length() > 0) {
            UiRenderer.drawTextWithDefaults(this.renderer, placeholder, rect.getX(), textY, textSize, UiColors.TEXT_FAINT, null, 32, null);
        }

        if (focused && textFieldState.hasSelection()) {
            float selectionLeft = rect.getX()
                - scrollOffset
                + UiRenderer.getTextWidthWithDefaults(this.renderer, text.substring(0, textFieldState.getSelectionStart()), textSize, null, 4, null);
            float selectionRight = rect.getX()
                - scrollOffset
                + UiRenderer.getTextWidthWithDefaults(this.renderer, text.substring(0, textFieldState.getSelectionEnd()), textSize, null, 4, null);
            UiRenderer.drawRectWithDefaults(
                this.renderer,
                new Rect(selectionLeft, textY, selectionRight - selectionLeft, textHeight),
                0.0F,
                UiColors.TEXT_SELECTION,
                0,
                8,
                null
            );
        }

        UiRenderer.drawTextWithDefaults(this.renderer, text, rect.getX() - scrollOffset, textY, textSize, UiColors.TEXT_PRIMARY, null, 32, null);
        // blinking caret
        if (focused && System.currentTimeMillis() / 530 % 2 == 0L) {
            float caretX = rect.getX()
                - scrollOffset
                + UiRenderer.getTextWidthWithDefaults(this.renderer, text.substring(0, textFieldState.getCursor()), textSize, null, 4, null);
            UiRenderer.drawRectWithDefaults(this.renderer, new Rect(caretX, textY + 1.0F, 1.5F, textHeight - 2.0F), 0.0F, UiColors.TEXT_PRIMARY, 0, 8, null);
        }

        this.renderer.popClip();
    }

    private final void drawScrollbar() {
        Rect thumb = this.getScrollbarThumb();
        if (thumb != null) {
            float hover = Animator.animateToggleWithDefaults(
                this.animations,
                "scrollbar-hover",
                this.dragState instanceof ScrollbarDrag || this.getScrollbarHitbox().contains(this.mouseX, this.mouseY),
                0.0F,
                4,
                null
            );
            UiRenderer.drawRectWithDefaults(
                this.renderer,
                thumb,
                thumb.getWidth() / 2.0F,
                ColorMath.mix(UiColors.TRACK, 0x4DFFFFFF, hover),
                0,
                8,
                null
            );
        }
    }

    private final void drawChoicePopup() {
        if (this.choicePopup != null) {
            ChoicePopup choicePopup = this.choicePopup;
            Rect popupRect = this.getChoicePopupRect(choicePopup);
            choicePopup.setScroll(this.animations.approachPixels(choicePopup.getScroll(), choicePopup.getTargetScroll(), 22.0F));
            this.renderer.drawShadow(popupRect, 10.0F, UiColors.SHADOW, 24.0F, 8.0F);
            this.renderer.drawRect(popupRect, 10.0F, UiColors.POPUP_BACKGROUND, UiColors.POPUP_BORDER);
            if (choicePopup.isSearchable()) {
                Rect filterRect = this.getChoiceFilterRect(popupRect);
                this.renderer.drawRect(filterRect, 7.0F, UiColors.FIELD_BACKGROUND, UiColors.FIELD_BORDER);
                this.renderer.drawIcon(
                    "magnify",
                    new Rect(filterRect.getX() + 8.0F, filterRect.getCenterY() - 8.0F, 16.0F, 16.0F),
                    UiColors.TEXT_FAINT
                );
                this.drawTextInput(
                    choicePopup.getFilterField(),
                    choicePopup.getFilterField().getText(),
                    this.getChoiceFilterTextRect(filterRect),
                    14.0F,
                    true,
                    "Filter",
                    0.0F
                );
            }

            Rect listRect = this.getChoiceListRect(choicePopup, popupRect);
            this.renderer.pushClip(listRect);
            if (choicePopup.getVisibleIndices().isEmpty()) {
                this.renderer
                    .drawCenteredText(
                        "No matches", new Rect(listRect.getX(), listRect.getY(), listRect.getWidth(), CHOICE_HEIGHT), 14.0F, UiColors.TEXT_FAINT, UiFonts.INSTANCE.getMedium()
                    );
            }

            int nextIndex = 0;

            for (Object filteredChoice : choicePopup.getVisibleIndices()) {
                int index = nextIndex++;
                if (index < 0) {
                    CollectionsKt.throwIndexOverflow();
                }

                int choice = ((Number)filteredChoice).intValue();
                Rect choiceRect = this.getChoiceRect(choicePopup, listRect, index);
                if (!(choiceRect.getBottom() < listRect.getY()) && !(choiceRect.getY() > listRect.getBottom())) {
                    boolean selected = choice == choicePopup.getSelectedIndex();
                    float hover = this.animations
                        .animateToggle(
                            TuplesKt.to(choicePopup.getOption(), choice),
                            choiceRect.contains(this.mouseX, this.mouseY) && listRect.contains(this.mouseX, this.mouseY),
                            40.0F
                        );
                    UiRenderer.drawRectWithDefaults(this.renderer, choiceRect, 7.0F, ColorMath.mix(0, UiColors.ITEM_HIGHLIGHT, hover), 0, 8, null);
                    List<Integer> colors = choicePopup.getLabelColors();
                    Integer choiceColor = colors != null ? CollectionsKt.getOrNull(colors, choice) : null;
                    int textColor = choiceColor != null ? this.ensureReadable(choiceColor) : selected ? UiColors.TEXT_PRIMARY : UiColors.TEXT_SECONDARY;
                    String label = this.ellipsize(
                        choicePopup.getLabels().get(choice), choiceRect.getWidth() - 44.0F, 14.0F, UiFonts.INSTANCE.getMedium()
                    );
                    this.renderer
                        .drawText(
                            label,
                            choiceRect.getX() + 10.0F,
                            choiceRect.getCenterY() - this.renderer.getLineHeight(14.0F, UiFonts.INSTANCE.getMedium()) / 2.0F,
                            14.0F,
                            textColor,
                            UiFonts.INSTANCE.getMedium()
                        );
                    if (selected) {
                        this.renderer.drawIcon(
                            "check",
                            new Rect(choiceRect.getRight() - 26.0F, choiceRect.getCenterY() - 8.0F, 16.0F, 16.0F),
                            UiColors.ACCENT
                        );
                    }
                }
            }

            this.renderer.popClip();
            float maxScroll = this.getMaxChoiceScroll(choicePopup, listRect);
            if (maxScroll > 0.0F) {
                float thumbHeight = RangesKt.coerceAtLeast(listRect.getHeight() * listRect.getHeight() / (choicePopup.getVisibleIndices().size() * CHOICE_HEIGHT), 24.0F);
                float thumbY = listRect.getY() + (listRect.getHeight() - thumbHeight) * (choicePopup.getScroll() / maxScroll);
                UiRenderer.drawRectWithDefaults(
                    this.renderer,
                    new Rect(popupRect.getRight() - 6.0F, thumbY, 3.0F, thumbHeight),
                    1.5F,
                    0x33FFFFFF,
                    0,
                    8,
                    null
                );
            }
        }
    }

    private final void drawColumnsPopup() {
        if (this.columnsPopup != null) {
            ColumnsPopup columnsPopup = this.columnsPopup;
            ColumnsPopupLayout layout = this.layoutColumnsPopup(columnsPopup);
            this.renderer.drawShadow(layout.getBounds(), 12.0F, UiColors.SHADOW, 28.0F, 10.0F);
            this.renderer.drawRect(layout.getBounds(), 12.0F, UiColors.POPUP_BACKGROUND, UiColors.POPUP_BORDER);
            Rect previewRect = layout.getPreview();
            if (previewRect != null) {
                this.drawColumnsPreview(columnsPopup, previewRect);
            }

            this.drawSectionHeader("Shown", columnsPopup.getOption().get().size(), layout.getShownHeader());
            this.drawSectionHeader("Hidden", columnsPopup.getHiddenColumns().size(), layout.getHiddenHeader());
            List<String> shownKeys = columnsPopup.getOption().get();
            List<String> restingKeys = new ArrayList<>();

            for (String shownKey : shownKeys) {
                if (!Intrinsics.areEqual(shownKey, columnsPopup.getDraggedColumn())) {
                    restingKeys.add(shownKey);
                }
            }

            int nextShown = 0;

            for (String key : restingKeys) {
                int index = nextShown++;
                if (index < 0) {
                    CollectionsKt.throwIndexOverflow();
                }

                // leaves a gap where the dragged column would be dropped
                int slot = columnsPopup.getDraggedColumn() != null && index >= columnsPopup.getDropIndex() ? index + 1 : index;
                float rowY = this.animations.animate(TuplesKt.to("list-y", key), layout.getShownRowsY() + slot * COLUMN_ROW_HEIGHT, 22.0F);
                this.drawColumnRow(
                    columnsPopup,
                    key,
                    new Rect(layout.getBounds().getX() + 8.0F, rowY, layout.getBounds().getWidth() - 16.0F, COLUMN_ROW_HEIGHT),
                    slot + 1,
                    false
                );
            }

            int nextHidden = 0;

            for (String hiddenKey : columnsPopup.getHiddenColumns()) {
                int index = nextHidden++;
                if (index < 0) {
                    CollectionsKt.throwIndexOverflow();
                }

                this.drawColumnRow(
                    columnsPopup,
                    hiddenKey,
                    new Rect(
                        layout.getBounds().getX() + 8.0F,
                        layout.getHiddenRowsY() + index * COLUMN_ROW_HEIGHT,
                        layout.getBounds().getWidth() - 16.0F,
                        COLUMN_ROW_HEIGHT
                    ),
                    null,
                    false
                );
            }

            String draggedKey = columnsPopup.getDraggedColumn();
            if (draggedKey != null) {
                float dropY = layout.getShownRowsY() + columnsPopup.getDropIndex() * COLUMN_ROW_HEIGHT;
                UiRenderer.drawRectWithDefaults(
                    this.renderer,
                    new Rect(layout.getBounds().getX() + 14.0F, dropY - 1.0F, layout.getBounds().getWidth() - 28.0F, 2.0F),
                    1.0F,
                    UiColors.ACCENT,
                    0,
                    8,
                    null
                );
                Rect draggedRect = new Rect(
                    layout.getBounds().getX() + 8.0F, this.mouseY - columnsPopup.getDragOffsetY(), layout.getBounds().getWidth() - 16.0F, COLUMN_ROW_HEIGHT
                );
                this.drawColumnRow(columnsPopup, draggedKey, draggedRect, columnsPopup.getDropIndex() + 1, true);
            }
        }
    }

    private final void drawColumnsPreview(ColumnsPopup columnsPopup, Rect rect) {
        ColumnsPreview preview = columnsPopup.getOption().getPreview();
        if (preview != null) {
            this.renderer.drawRect(rect, 8.0F, UiColors.FIELD_BACKGROUND, UiColors.FIELD_BORDER);
            this.renderer.drawText(
                "Preview",
                rect.getX() + 12.0F,
                rect.getY() + 8.0F,
                11.0F,
                UiColors.TEXT_FAINT,
                UiFonts.INSTANCE.getSemiBold()
            );
            int previewWidth = preview.getSize(columnsPopup.getOption().get()).getFirst();
            float pixelScale = this.getPreviewScale() / this.renderer.getScale();
            float previewX = rect.getX() + (rect.getWidth() - previewWidth * pixelScale) / 2.0F;
            this.renderer.pushClip(rect.inset(1.0F));
            this.renderer.drawScaled(previewX, rect.getY() + PREVIEW_TOP, this.getPreviewScale(), () -> {
                preview.render(columnsPopup.getOption().get());
                return Unit.INSTANCE;
            });
            this.renderer.popClip();
            if (columnsPopup.getOption().get().isEmpty()) {
                UiRenderer.drawTextWithDefaults(
                    this.renderer,
                    "No columns shown",
                    rect.getX() + 12.0F,
                    rect.getY() + PREVIEW_TOP,
                    13.0F,
                    UiColors.TEXT_FAINT,
                    null,
                    32,
                    null
                );
            }
        }
    }

    private final void drawSectionHeader(String title, int count, Rect rect) {
        if (!(rect.getHeight() <= 0.0F)) {
            this.renderer
                .drawText(
                    title.toUpperCase(Locale.ROOT),
                    rect.getX() + 12.0F,
                    rect.getCenterY() - this.renderer.getLineHeight(11.0F, UiFonts.INSTANCE.getSemiBold()) / 2.0F,
                    11.0F,
                    UiColors.TEXT_FAINT,
                    UiFonts.INSTANCE.getSemiBold()
                );
            String countText = String.valueOf(count);
            this.renderer
                .drawText(
                    countText,
                    rect.getRight() - 12.0F - this.renderer.getTextWidth(countText, 11.0F, UiFonts.INSTANCE.getSemiBold()),
                    rect.getCenterY() - this.renderer.getLineHeight(11.0F, UiFonts.INSTANCE.getSemiBold()) / 2.0F,
                    11.0F,
                    UiColors.TEXT_FAINT,
                    UiFonts.INSTANCE.getSemiBold()
                );
        }
    }

    private final void drawColumnRow(ColumnsPopup columnsPopup, String key, Rect rect, Integer position, boolean dragged) {
        boolean shown = position != null;
        float hover = Animator.animateToggleWithDefaults(
            this.animations,
            TuplesKt.to(columnsPopup.getOption(), key),
            dragged || columnsPopup.getDraggedColumn() == null && rect.contains(this.mouseX, this.mouseY),
            0.0F,
            4,
            null
        );
        if (dragged) {
            this.renderer.drawShadow(rect, 8.0F, UiColors.SHADOW, 14.0F, 4.0F);
            this.renderer.drawRect(rect, 8.0F, UiColors.POPUP_BACKGROUND, UiColors.FIELD_BORDER_FOCUSED);
        } else {
            UiRenderer.drawRectWithDefaults(this.renderer, rect, 8.0F, ColorMath.mix(0, UiColors.ITEM_HIGHLIGHT, hover), 0, 8, null);
        }

        if (shown) {
            String positionText = String.valueOf(position.intValue());
            this.renderer
                .drawText(
                    positionText,
                    rect.getX() + 22.0F - this.renderer.getTextWidth(positionText, 12.0F, UiFonts.INSTANCE.getMedium()),
                    rect.getCenterY() - this.renderer.getLineHeight(12.0F, UiFonts.INSTANCE.getMedium()) / 2.0F,
                    12.0F,
                    UiColors.TEXT_FAINT,
                    UiFonts.INSTANCE.getMedium()
                );
            boolean handleActive = dragged || columnsPopup.getDraggedColumn() == null && this.getColumnHandleRect(rect).contains(this.mouseX, this.mouseY);
            this.renderer.drawIcon(
                "drag",
                new Rect(this.getColumnHandleRect(rect).getX() + 3.0F, rect.getCenterY() - 8.0F, 16.0F, 16.0F),
                handleActive ? UiColors.TEXT_SECONDARY : UiColors.TEXT_FAINT
            );
        }

        Rect checkbox = this.getColumnCheckboxRect(rect);
        if (shown) {
            UiRenderer.drawRectWithDefaults(this.renderer, checkbox, 5.0F, UiColors.ACCENT_FILL, 0, 8, null);
            this.renderer.drawIcon("check-bold", checkbox.inset(3.0F), UiColors.KNOB);
        } else {
            this.renderer.drawRect(checkbox, 5.0F, UiColors.FIELD_BACKGROUND, ColorMath.mix(UiColors.FIELD_BORDER_HOVER, UiColors.FIELD_BORDER_FOCUSED, hover));
        }

        String label = this.ellipsize(
            columnsPopup.getOption().getLabel().invoke(key), rect.getRight() - checkbox.getRight() - 20.0F, 14.0F, UiFonts.INSTANCE.getMedium()
        );
        this.renderer
            .drawText(
                label,
                checkbox.getRight() + 12.0F,
                rect.getCenterY() - this.renderer.getLineHeight(14.0F, UiFonts.INSTANCE.getMedium()) / 2.0F,
                14.0F,
                shown ? UiColors.TEXT_PRIMARY : UiColors.TEXT_MUTED,
                UiFonts.INSTANCE.getMedium()
            );
    }

    private final void drawRulesPopup() {
        if (this.rulesPopup != null) {
            HighlightRulesPopup rulesPopup = this.rulesPopup;
            HighlightRulesLayout layout = this.layoutRulesPopup(rulesPopup);
            rulesPopup.setScroll(
                this.animations
                    .approachPixels(
                        rulesPopup.getScroll(), RangesKt.coerceIn(rulesPopup.getTargetScroll(), 0.0F, this.getMaxRulesScroll(rulesPopup, layout)), 22.0F
                    )
            );
            this.renderer.drawShadow(layout.getBounds(), 12.0F, UiColors.SHADOW, 28.0F, 10.0F);
            this.renderer.drawRect(layout.getBounds(), 12.0F, UiColors.POPUP_BACKGROUND, UiColors.POPUP_BORDER);
            if (rulesPopup.getRules().isEmpty()) {
                this.renderer.drawCenteredText("No rules yet", layout.getListArea(), 14.0F, UiColors.TEXT_FAINT, UiFonts.INSTANCE.getMedium());
            } else {
                this.renderer.pushClip(layout.getListArea());
                IntIterator indices = (IntIterator)CollectionsKt.getIndices(rulesPopup.getRules()).iterator();

                while (indices.hasNext()) {
                    int index = indices.nextInt();
                    Integer hiddenIndex = rulesPopup.getDraggedIndex();
                    if (hiddenIndex == null || index != hiddenIndex) {
                        Rect ruleRect = this.getRuleRect(layout, rulesPopup, index);
                        if (!(ruleRect.getBottom() < layout.getListArea().getY()) && !(ruleRect.getY() > layout.getListArea().getBottom())) {
                            this.drawRule(rulesPopup, index, ruleRect);
                        }
                    }
                }

                this.renderer.popClip();
                float maxScroll = this.getMaxRulesScroll(rulesPopup, layout);
                if (maxScroll > 0.0F) {
                    float thumbHeight = RangesKt.coerceAtLeast(
                        layout.getListArea().getHeight() * layout.getListArea().getHeight() / (rulesPopup.getRules().size() * RULE_HEIGHT), 24.0F
                    );
                    float thumbY = layout.getListArea().getY()
                        + (layout.getListArea().getHeight() - thumbHeight) * (rulesPopup.getScroll() / maxScroll);
                    UiRenderer.drawRectWithDefaults(
                        this.renderer, new Rect(layout.getBounds().getRight() - 6.0F, thumbY, 3.0F, thumbHeight), 1.5F, 0x33FFFFFF, 0, 8, null
                    );
                }
            }

            Rect addButton = layout.getAddButton();
            float addHover = Animator.animateToggleWithDefaults(
                this.animations,
                TuplesKt.to("rule-add", rulesPopup),
                addButton.contains(this.mouseX, this.mouseY) && rulesPopup.getColorPickerIndex() == null,
                0.0F,
                4,
                null
            );
            this.renderer
                .drawRect(
                    addButton,
                    8.0F,
                    ColorMath.mix(UiColors.FIELD_BACKGROUND, UiColors.ITEM_HIGHLIGHT, addHover),
                    ColorMath.mix(UiColors.FIELD_BORDER, UiColors.FIELD_BORDER_HOVER, addHover)
                );
            float labelWidth = this.renderer.getTextWidth("Add rule", 14.0F, UiFonts.INSTANCE.getMedium());
            float iconX = addButton.getX() + (addButton.getWidth() - 16.0F - 6.0F - labelWidth) / 2.0F;
            int addColor = ColorMath.mix(UiColors.TEXT_MUTED, UiColors.TEXT_PRIMARY, addHover);
            this.renderer.drawIcon("plus", new Rect(iconX, addButton.getCenterY() - 8.0F, 16.0F, 16.0F), addColor);
            this.renderer
                .drawText(
                    "Add rule",
                    iconX + 22.0F,
                    addButton.getCenterY() - this.renderer.getLineHeight(14.0F, UiFonts.INSTANCE.getMedium()) / 2.0F,
                    14.0F,
                    addColor,
                    UiFonts.INSTANCE.getMedium()
                );
            String variables = this.ellipsize(
                "vars: " + CollectionsKt.joinToString(rulesPopup.getOption().getVariables(), "  ", "", "", -1, "...", null),
                layout.getHint().getWidth(),
                11.0F,
                UiFonts.INSTANCE.getRegular()
            );
            UiRenderer.drawTextWithDefaults(
                this.renderer,
                variables,
                layout.getHint().getX(),
                layout.getHint().getCenterY() - UiRenderer.getLineHeightWithDefaults(this.renderer, 11.0F, null, 2, null) / 2.0F,
                11.0F,
                UiColors.TEXT_FAINT,
                null,
                32,
                null
            );
            Integer draggedIndex = rulesPopup.getDraggedIndex();
            if (draggedIndex != null) {
                float dropY = layout.getListArea().getY() + rulesPopup.getDropIndex() * RULE_HEIGHT - rulesPopup.getScroll();
                UiRenderer.drawRectWithDefaults(
                    this.renderer,
                    new Rect(layout.getListArea().getX() + 4.0F, dropY - 1.0F, layout.getListArea().getWidth() - 8.0F, 2.0F),
                    1.0F,
                    UiColors.ACCENT,
                    0,
                    8,
                    null
                );
                Rect draggedRect = new Rect(
                    layout.getListArea().getX(), this.mouseY - rulesPopup.getDragOffsetY(), layout.getListArea().getWidth(), RULE_HEIGHT
                );
                this.renderer.drawShadow(draggedRect, 8.0F, UiColors.SHADOW, 14.0F, 4.0F);
                this.renderer.drawRect(draggedRect, 8.0F, UiColors.POPUP_BACKGROUND, UiColors.FIELD_BORDER_FOCUSED);
                this.drawRule(rulesPopup, draggedIndex, draggedRect);
            }

            if (rulesPopup.getColorPickerIndex() != null) {
                this.drawColorPicker(rulesPopup);
            }
        }
    }

    private final void drawRule(HighlightRulesPopup rulesPopup, int index, Rect rect) {
        HighlightRuleSpec rule = rulesPopup.getRules().get(index);
        boolean interactive = rulesPopup.getColorPickerIndex() == null;
        float hover = Animator.animateToggleWithDefaults(
            this.animations,
            TuplesKt.to("rule-row", TuplesKt.to(rulesPopup, index)),
            rect.contains(this.mouseX, this.mouseY) && interactive && rulesPopup.getDraggedIndex() == null,
            0.0F,
            4,
            null
        );
        if (hover > 0.01F) {
            UiRenderer.drawRectWithDefaults(this.renderer, rect.inset(2.0F), 8.0F, ColorMath.multiplyAlpha(UiColors.ROW_HOVER, hover), 0, 8, null);
        }

        Rect handleRect = this.getRuleHandleRect(rect);
        boolean handleActive = handleRect.contains(this.mouseX, this.mouseY) && interactive;
        if (!handleActive) {
            Integer draggedIndex = rulesPopup.getDraggedIndex();
            handleActive = draggedIndex != null && draggedIndex == index;
        }

        this.renderer.drawIcon("drag", handleRect, handleActive ? UiColors.TEXT_SECONDARY : UiColors.TEXT_FAINT);
        Rect checkbox = this.getRuleCheckboxRect(rect);
        if (rule.isEnabled()) {
            UiRenderer.drawRectWithDefaults(this.renderer, checkbox, 5.0F, UiColors.ACCENT_FILL, 0, 8, null);
            this.renderer.drawIcon("check-bold", checkbox.inset(3.0F), UiColors.KNOB);
        } else {
            this.renderer.drawRect(checkbox, 5.0F, UiColors.FIELD_BACKGROUND, UiColors.FIELD_BORDER_HOVER);
        }

        Rect swatchRect = this.getRuleSwatchRect(rect);
        float swatchHover = Animator.animateToggleWithDefaults(
            this.animations,
            TuplesKt.to("rule-swatch", TuplesKt.to(rulesPopup, index)),
            swatchRect.contains(this.mouseX, this.mouseY) && interactive,
            0.0F,
            4,
            null
        );
        this.renderer
            .drawRect(swatchRect, 6.0F, this.toOpaque(rule.getColor()), ColorMath.mix(UiColors.FIELD_BORDER, UiColors.FIELD_BORDER_FOCUSED, swatchHover));
        Rect deleteRect = this.getRuleDeleteRect(rect);
        float deleteHover = Animator.animateToggleWithDefaults(
            this.animations,
            TuplesKt.to("rule-delete", TuplesKt.to(rulesPopup, index)),
            deleteRect.contains(this.mouseX, this.mouseY) && interactive,
            0.0F,
            4,
            null
        );
        this.renderer.drawIcon("delete", deleteRect.inset(6.0F), ColorMath.mix(UiColors.TEXT_FAINT, UiColors.DANGER, deleteHover));
        Rect textRect = this.getRuleTextRect(rect);
        Integer editedIndex = rulesPopup.getEditingIndex();
        if (editedIndex != null && editedIndex == index) {
            this.drawTextInput(
                rulesPopup.getRuleField(),
                rulesPopup.getRuleField().getText(),
                textRect,
                14.0F,
                true,
                "e.g. stars > 500",
                this.getRuleTextOffset(rulesPopup, textRect)
            );
        } else {
            String expression = rule.getRule();
            boolean invalid = !StringsKt.isBlank(expression) && !rulesPopup.getOption().isValid(expression);
            int textColor = StringsKt.isBlank(expression) ? UiColors.TEXT_FAINT : invalid ? UiColors.DANGER : UiColors.TEXT_PRIMARY;
            String visibleText = StringsKt.isBlank(expression)
                ? "Click to add an expression"
                : this.ellipsize(expression, textRect.getWidth(), 14.0F, UiFonts.INSTANCE.getRegular());

            UiRenderer.drawTextWithDefaults(
                this.renderer,
                visibleText,
                textRect.getX(),
                textRect.getCenterY() - UiRenderer.getLineHeightWithDefaults(this.renderer, 14.0F, null, 2, null) / 2.0F,
                14.0F,
                textColor,
                null,
                32,
                null
            );
            if (invalid && rect.contains(this.mouseX, this.mouseY) && this.mouseX < swatchRect.getX() && interactive) {
                this.tooltip = "This expression could not be parsed";
            }
        }
    }

    private final void drawColorPicker(HighlightRulesPopup rulesPopup) {
        ColorPickerLayout layout = this.layoutColorPicker(rulesPopup);
        List<HighlightRuleSpec> rules = rulesPopup.getRules();
        Integer colorIndex = rulesPopup.getColorPickerIndex();
        HighlightRuleSpec editedRule = CollectionsKt.getOrNull(rules, colorIndex != null ? colorIndex : -1);
        int selectedColor = editedRule != null ? editedRule.getColor() : DEFAULT_RULE_COLOR;
        this.renderer.drawShadow(layout.getBounds(), 10.0F, UiColors.SHADOW, 24.0F, 8.0F);
        this.renderer.drawRect(layout.getBounds(), 10.0F, UiColors.POPUP_BACKGROUND, UiColors.POPUP_BORDER);
        this.renderer
            .drawText(
                "Color",
                layout.getBounds().getX() + 12.0F,
                layout.getBounds().getY() + 11.0F,
                11.0F,
                UiColors.TEXT_FAINT,
                UiFonts.INSTANCE.getSemiBold()
            );
        int nextIndex = 0;

        for (int presetColor : PRESET_COLORS) {
            int index = nextIndex++;
            Rect cell = this.getPresetColorRect(layout, index);
            float hover = Animator.animateToggleWithDefaults(
                this.animations,
                TuplesKt.to("color-cell", TuplesKt.to(rulesPopup, index)),
                cell.contains(this.mouseX, this.mouseY),
                0.0F,
                4,
                null
            );
            int fillColor = this.toOpaque(presetColor);
            int borderColor = (presetColor & 0xFFFFFF) == (selectedColor & 0xFFFFFF)
                ? UiColors.KNOB
                : ColorMath.mix(UiColors.FIELD_BORDER, UiColors.FIELD_BORDER_HOVER, hover);
            this.renderer.drawRect(cell, 6.0F, fillColor, borderColor);
        }

        Rect hexField = layout.getHexField();
        int borderColor;
        if (rulesPopup.isHexFieldFocused()) {
            borderColor = UiColors.FIELD_BORDER_FOCUSED;
        } else {
            borderColor = ColorMath.mix(
                UiColors.FIELD_BORDER,
                UiColors.FIELD_BORDER_HOVER,
                Animator.animateToggleWithDefaults(this.animations, TuplesKt.to("hex-hover", rulesPopup), hexField.contains(this.mouseX, this.mouseY), 0.0F, 4, null)
            );
        }

        this.renderer.drawRect(hexField, 8.0F, UiColors.FIELD_BACKGROUND, borderColor);
        UiRenderer.drawTextWithDefaults(
            this.renderer,
            "#",
            hexField.getX() + 10.0F,
            hexField.getCenterY() - UiRenderer.getLineHeightWithDefaults(this.renderer, 14.0F, null, 2, null) / 2.0F,
            14.0F,
            UiColors.TEXT_FAINT,
            null,
            32,
            null
        );
        Rect hexTextRect = layout.getHexText();
        if (rulesPopup.isHexFieldFocused()) {
            this.drawTextInput(rulesPopup.getHexField(), rulesPopup.getHexField().getText(), hexTextRect, 14.0F, true, "RRGGBB", 0.0F);
        } else {
            boolean empty = rulesPopup.getHexField().getText().length() == 0;
            UiRenderer.drawTextWithDefaults(
                this.renderer,
                empty ? "RRGGBB" : rulesPopup.getHexField().getText().toUpperCase(Locale.ROOT),
                hexTextRect.getX(),
                hexTextRect.getCenterY() - UiRenderer.getLineHeightWithDefaults(this.renderer, 14.0F, null, 2, null) / 2.0F,
                14.0F,
                empty ? UiColors.TEXT_FAINT : UiColors.TEXT_PRIMARY,
                null,
                32,
                null
            );
        }
    }

    private final void drawTooltip() {
        if (this.tooltip != null) {
            List<String> lines = this.wrapText(this.tooltip, TOOLTIP_MAX_WIDTH, 13.0F);
            float lineHeight = UiRenderer.getLineHeightWithDefaults(this.renderer, 13.0F, null, 2, null);
            Iterator<String> iterator = lines.iterator();
            if (!iterator.hasNext()) {
                throw new NoSuchElementException();
            }

            float textWidth = UiRenderer.getTextWidthWithDefaults(this.renderer, iterator.next(), 13.0F, null, 4, null);

            while (iterator.hasNext()) {
                textWidth = Math.max(textWidth, UiRenderer.getTextWidthWithDefaults(this.renderer, iterator.next(), 13.0F, null, 4, null));
            }

            float width = textWidth + 20.0F;
            float height = lines.size() * lineHeight + 16.0F;
            float x = RangesKt.coerceAtMost(this.mouseX + 12.0F, this.getScreenWidth() - width - 8.0F);
            float below = this.mouseY + 16.0F;
            float y = below + height > this.getScreenHeight() - 8.0F ? this.mouseY - height - 8.0F : below;
            Rect rect = new Rect(x, y, width, height);
            this.renderer.drawShadow(rect, 8.0F, UiColors.SHADOW, 16.0F, 4.0F);
            this.renderer.drawRect(rect, 8.0F, UiColors.TOOLTIP_BACKGROUND, UiColors.POPUP_BORDER);
            int nextLine = 0;

            for (String lineText : lines) {
                int line = nextLine++;
                if (line < 0) {
                    CollectionsKt.throwIndexOverflow();
                }

                UiRenderer.drawTextWithDefaults(this.renderer, lineText, x + 10.0F, y + 8.0F + line * lineHeight, 13.0F, UiColors.TEXT_SECONDARY, null, 32, null);
            }
        }
    }

    private final List<GroupLayout> layoutGroups() {
        Rect content = this.getContentRect();
        float y = content.getY() - this.scroll;
        List<GroupLayout> layouts = new ArrayList<>();
        List<Triple<Category, OptionGroup, List<Option<?>>>> visibleGroups;
        if (this.isSearching()) {
            String query = StringsKt.trim(this.searchField.getText()).toString();
            List<Category> categories = this.spec.getCategories();
            visibleGroups = new ArrayList<>();

            for (Category category : categories) {
                List<OptionGroup> groups = category.getGroups();
                List<Triple<Category, OptionGroup, List<Option<?>>>> categoryGroups = new ArrayList<>(
                    CollectionsKt.collectionSizeOrDefault(groups, 10)
                );

                for (OptionGroup group : groups) {
                    List<Option<?>> options = group.getOptions();
                    List<Option<?>> matches = new ArrayList<>();

                    for (Option<?> option : options) {
                        if (option.isVisible() && option.matches(query)) {
                            matches.add(option);
                        }
                    }

                    categoryGroups.add(new Triple<>(category, group, matches));
                }

                CollectionsKt.addAll(visibleGroups, categoryGroups);
            }
        } else {
            List<OptionGroup> groups = this.getSelectedCategory().getGroups();
            visibleGroups = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(groups, 10));

            for (OptionGroup group : groups) {
                Category category = this.getSelectedCategory();
                List<Option<?>> options = group.getOptions();
                List<Option<?>> visibleOptions = new ArrayList<>();

                for (Option<?> option : options) {
                    if (option.isVisible()) {
                        visibleOptions.add(option);
                    }
                }

                visibleGroups.add(new Triple<>(category, group, visibleOptions));
            }
        }

        for (Triple<Category, OptionGroup, List<Option<?>>> visibleGroup : visibleGroups) {
            Category category = visibleGroup.component1();
            OptionGroup group = visibleGroup.component2();
            List<Option<?>> options = visibleGroup.component3();
            if (!options.isEmpty()) {
                ToggleOption masterSwitch = this.isSearching() ? null : group.getHeaderToggle();
                List<Option<?>> rowOptions;
                if (masterSwitch == null) {
                    rowOptions = options;
                } else {
                    // the master switch is drawn in the group header
                    rowOptions = new ArrayList<>();

                    for (Option<?> option : options) {
                        if (!Intrinsics.areEqual(option, masterSwitch)) {
                            rowOptions.add(option);
                        }
                    }
                }

                boolean untitled = !this.isSearching() && StringsKt.isBlank(group.getName());
                boolean collapsed = !this.isSearching()
                    && (masterSwitch != null ? !masterSwitch.get() : !untitled && this.spec.getUiState().isCollapsed(category, group));
                float headerHeight = untitled ? 12.0F : GROUP_HEADER_HEIGHT;
                Rect header = new Rect(content.getX(), y, content.getWidth(), headerHeight);
                float rowY = y + headerHeight;
                List<OptionRow> rows;
                if (collapsed) {
                    rows = CollectionsKt.emptyList();
                } else {
                    rows = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rowOptions, 10));

                    for (Option<?> option : rowOptions) {
                        float rowHeight = option.getDescription().length() == 0 ? COMPACT_ROW_HEIGHT : ROW_HEIGHT;
                        OptionRow row = new OptionRow(option, new Rect(content.getX(), rowY, content.getWidth(), rowHeight));
                        rowY += rowHeight;
                        rows.add(row);
                    }
                }

                float bottom = collapsed ? header.getBottom() : rowY + 4.0F;
                layouts.add(new GroupLayout(category, group, new Rect(content.getX(), y, content.getWidth(), bottom - y), header, rows));
                y = bottom + GROUP_GAP;
            }
        }

        this.contentHeight = RangesKt.coerceAtLeast(y - GROUP_GAP + this.scroll - content.getY(), 0.0F);
        return layouts;
    }

    private final Rect getControlRect(OptionRow optionRow) {
        Option option = optionRow.getOption();
        Pair size;
        if (option instanceof ToggleOption) {
            size = TuplesKt.to(40.0F, 22.0F);
        } else if (option instanceof SliderOption) {
            size = TuplesKt.to(SLIDER_WIDTH + 22.0F + SLIDER_VALUE_WIDTH, 24.0F);
        } else if (option instanceof StringOption) {
            size = TuplesKt.to(this.getFieldWidth((StringOption)option), 34.0F);
        } else if (option instanceof ChoiceOption) {
            size = TuplesKt.to(200.0F, 34.0F);
        } else if (option instanceof SoundOption) {
            size = TuplesKt.to(220.0F, 34.0F);
        } else if (option instanceof ColumnsOption) {
            size = TuplesKt.to(200.0F, 34.0F);
        } else if (option instanceof HighlightRulesOption) {
            size = TuplesKt.to(200.0F, 34.0F);
        } else {
            if (!(option instanceof KeybindOption)) {
                throw new NoWhenBranchMatchedException();
            }

            size = TuplesKt.to(130.0F, 34.0F);
        }

        float width = ((Number)size.component1()).floatValue();
        float height = ((Number)size.component2()).floatValue();
        return new Rect(optionRow.getRect().getRight() - 18.0F - width, optionRow.getRect().getCenterY() - height / 2.0F, width, height);
    }

    private final Rect getResetRect(OptionRow optionRow) {
        return new Rect(this.getControlRect(optionRow).getX() - 38.0F, optionRow.getRect().getCenterY() - 14.0F, 28.0F, 28.0F);
    }

    private final Rect getSliderTrack(Rect rect) {
        return new Rect(rect.getX() + 7.0F, rect.getCenterY() - 2.0F, SLIDER_WIDTH, 4.0F);
    }

    private final Rect getSliderHitbox(Rect rect) {
        return new Rect(rect.getX(), rect.getY(), SLIDER_WIDTH + 14.0F, rect.getHeight());
    }

    private final Rect getSliderValueRect(Rect rect) {
        return new Rect(rect.getRight() - SLIDER_VALUE_WIDTH, rect.getY(), SLIDER_VALUE_WIDTH, rect.getHeight());
    }

    private final Rect getEyeRect(Rect rect) {
        return new Rect(rect.getRight() - 34.0F, rect.getCenterY() - 15.0F, 30.0F, 30.0F);
    }

    private final Rect getKeybindClearRect(Rect rect) {
        return new Rect(rect.getRight() - 26.0F, rect.getCenterY() - 11.0F, 22.0F, 22.0F);
    }

    private final Rect getFieldTextRect(Rect rect, StringOption stringOption) {
        return new Rect(rect.getX() + 12.0F, rect.getY(), rect.getWidth() - 24.0F - (stringOption.isSecret() ? 30.0F : 0.0F), rect.getHeight());
    }

    private final String getEditedText(StringOption stringOption) {
        return this.maskText(stringOption, this.optionField.getText());
    }

    private final String maskText(StringOption stringOption, String text) {
        return stringOption.isSecret() && !this.revealedOptions.contains(stringOption) ? StringsKt.repeat(MASK_CHARACTER, text.length()) : text;
    }

    private final float getFieldTextOffset(StringOption stringOption) {
        float visibleWidth = this.getFieldWidth(stringOption) - 24.0F - (stringOption.isSecret() ? 30.0F : 0.0F);
        String visibleText = this.getEditedText(stringOption);
        float caretX = UiRenderer.getTextWidthWithDefaults(
            this.renderer, visibleText.substring(0, RangesKt.coerceAtMost(this.optionField.getCursor(), visibleText.length())), 14.0F, null, 4, null
        );
        return RangesKt.coerceAtLeast(caretX - visibleWidth + 2.0F, 0.0F);
    }

    private final float getFieldWidth(StringOption stringOption) {
        return stringOption.isSecret() ? 300.0F : 260.0F;
    }

    private final Rect getSearchRect() {
        Rect window = this.getWindowRect();
        return new Rect(window.getX() + 16.0F, window.getY() + 76.0F, 204.0F, 38.0F);
    }

    private final Rect getSearchTextRect() {
        Rect searchRect = this.getSearchRect();
        return new Rect(searchRect.getX() + 34.0F, searchRect.getY(), searchRect.getWidth() - 44.0F, searchRect.getHeight());
    }

    private final List<SidebarEntry> layoutSidebar() {
        List<SidebarEntry> entries = new ArrayList<>();
        float y = this.getWindowRect().getY() + SIDEBAR_TOP - this.sidebarScroll;
        String section = null;

        for (Category category : this.spec.getCategories()) {
            if (Intrinsics.areEqual(category.getSection(), "General")) {
                section = null;
                entries.add(new SidebarItem(category, this.getSidebarEntryRect(y, false)));
                y += SIDEBAR_ITEM_HEIGHT + 4.0F;
            } else {
                if (!Intrinsics.areEqual(section, category.getSection())) {
                    section = category.getSection();
                    entries.add(new SidebarParent(category.getSection(), this.getSidebarEntryRect(y, false)));
                    y += SIDEBAR_ITEM_HEIGHT + 4.0F;
                }

                if (!this.spec.getUiState().isSectionCollapsed(category.getSection())) {
                    entries.add(new SidebarItem(category, this.getSidebarEntryRect(y, true)));
                    y += SIDEBAR_ITEM_HEIGHT + 4.0F;
                }
            }
        }

        return entries;
    }

    private final Rect getSidebarEntryRect(float y, boolean nested) {
        float indent = nested ? 24.0F : 12.0F;

        return new Rect(this.getWindowRect().getX() + indent, y, SIDEBAR_WIDTH - 12.0F - indent, SIDEBAR_ITEM_HEIGHT);
    }

    private final float getSidebarContentHeight() {
        float height = 0.0F;
        String section = null;

        for (Category category : this.spec.getCategories()) {
            if (Intrinsics.areEqual(category.getSection(), "General")) {
                section = null;
                height += SIDEBAR_ITEM_HEIGHT + 4.0F;
            } else {
                if (!Intrinsics.areEqual(section, category.getSection())) {
                    section = category.getSection();
                    height += SIDEBAR_ITEM_HEIGHT + 4.0F;
                }

                if (!this.spec.getUiState().isSectionCollapsed(category.getSection())) {
                    height += SIDEBAR_ITEM_HEIGHT + 4.0F;
                }
            }
        }

        return height;
    }

    private final float getMaxSidebarScroll() {
        return RangesKt.coerceAtLeast(this.getSidebarContentHeight() - (this.getWindowRect().getHeight() - SIDEBAR_TOP - 16.0F), 0.0F);
    }

    private final Rect getCloseRect() {
        Rect window = this.getWindowRect();
        return new Rect(window.getRight() - PADDING - 32.0F, window.getY() + 22.0F, 32.0F, 32.0F);
    }

    private final Rect getScrollbarHitbox() {
        Rect content = this.getContentRect();
        return new Rect(content.getRight() + 6.0F, content.getY(), 8.0F, content.getHeight());
    }

    private final Rect getScrollbarThumb() {
        Rect content = this.getContentRect();
        if (this.contentHeight <= content.getHeight()) {
            return null;
        }

        float thumbHeight = RangesKt.coerceAtLeast(content.getHeight() * content.getHeight() / this.contentHeight, 32.0F);
        float thumbY = content.getY() + (content.getHeight() - thumbHeight) * (this.scroll / this.getMaxScroll());
        return new Rect(content.getRight() + 8.0F, thumbY, 4.0F, thumbHeight);
    }

    private final void scrollThumbTo(float thumbY) {
        Rect thumb = this.getScrollbarThumb();
        if (thumb != null) {
            float travel = this.getContentRect().getHeight() - thumb.getHeight();
            if (!(travel <= 0.0F)) {
                this.targetScroll = RangesKt.coerceIn((thumbY - this.getContentRect().getY()) / travel * this.getMaxScroll(), 0.0F, this.getMaxScroll());
                this.scroll = this.targetScroll;
            }
        }
    }

    private final float getMaxScroll() {
        return RangesKt.coerceAtLeast(this.contentHeight - this.getContentRect().getHeight(), 0.0F);
    }

    private final void clampScroll() {
        this.targetScroll = RangesKt.coerceIn(this.targetScroll, 0.0F, this.getMaxScroll());
        this.scroll = RangesKt.coerceIn(this.scroll, 0.0F, this.getMaxScroll());
    }

    private final void openChoicePopup(ChoicePopup choicePopup) {
        Rect listRect = this.getChoiceListRect(choicePopup, this.getChoicePopupRect(choicePopup));
        choicePopup.setScroll(
            RangesKt.coerceIn(choicePopup.getSelectedIndex() * CHOICE_HEIGHT - (listRect.getHeight() - CHOICE_HEIGHT) / 2.0F, 0.0F, this.getMaxChoiceScroll(choicePopup, listRect))
        );
        choicePopup.setTargetScroll(choicePopup.getScroll());
        this.choicePopup = choicePopup;
    }

    private final void selectChoice(ChoicePopup choicePopup, int choice) {
        choicePopup.getOnSelect().invoke(choice);
        this.choicePopup = null;
    }

    private final void clickChoicePopup(ChoicePopup choicePopup, float x, float y) {
        Rect popupRect = this.getChoicePopupRect(choicePopup);
        if (!popupRect.contains(x, y)) {
            this.choicePopup = null;
        } else {
            if (choicePopup.isSearchable()) {
                Rect filterRect = this.getChoiceFilterRect(popupRect);
                if (filterRect.contains(x, y)) {
                    choicePopup.getFilterField()
                        .moveCursor(
                            getCursorIndexWithDefaults(
                                this,
                                choicePopup.getFilterField().getText(),
                                this.getChoiceFilterTextRect(filterRect),
                                x,
                                14.0F,
                                UiFonts.INSTANCE.getRegular(),
                                0.0F,
                                32,
                                null
                            ),
                            false
                        );
                    return;
                }
            }

            Rect listRect = this.getChoiceListRect(choicePopup, popupRect);
            if (listRect.contains(x, y)) {
                int index = (int)((y - listRect.getY() + choicePopup.getScroll()) / CHOICE_HEIGHT);
                Integer choice = CollectionsKt.getOrNull(choicePopup.getVisibleIndices(), index);
                if (choice != null) {
                    this.selectChoice(choicePopup, choice);
                }
            }
        }
    }

    private final void clickColumnsPopup(ColumnsPopup columnsPopup, float x, float y) {
        ColumnsPopupLayout layout = this.layoutColumnsPopup(columnsPopup);
        if (!layout.getBounds().contains(x, y)) {
            this.columnsPopup = null;
        } else {
            int shownIndex = (int)((y - layout.getShownRowsY()) / COLUMN_ROW_HEIGHT);
            if (y >= layout.getShownRowsY() && 0 <= shownIndex && shownIndex < columnsPopup.getOption().get().size()) {
                    String key = columnsPopup.getOption().get().get(shownIndex);
                    Rect rowRect = new Rect(
                        layout.getBounds().getX() + 8.0F,
                        layout.getShownRowsY() + shownIndex * COLUMN_ROW_HEIGHT,
                        layout.getBounds().getWidth() - 16.0F,
                        COLUMN_ROW_HEIGHT
                    );
                    if (this.getColumnHandleRect(rowRect).contains(x, y)) {
                        columnsPopup.setDraggedColumn(key);
                        columnsPopup.setDragOffsetY(y - rowRect.getY());
                        columnsPopup.setDropIndex(shownIndex);
                    } else {
                        columnsPopup.toggleColumn(key);
                    }

                    return;
            }

            int hiddenIndex = (int)((y - layout.getHiddenRowsY()) / COLUMN_ROW_HEIGHT);
            if (y >= layout.getHiddenRowsY() && 0 <= hiddenIndex && hiddenIndex < columnsPopup.getHiddenColumns().size()) {
                    columnsPopup.toggleColumn(columnsPopup.getHiddenColumns().get(hiddenIndex));
            }
        }
    }

    private final void clickRulesPopup(HighlightRulesPopup rulesPopup, float x, float y) {
        if (rulesPopup.getColorPickerIndex() != null) {
            ColorPickerLayout colorPicker = this.layoutColorPicker(rulesPopup);
            if (colorPicker.getBounds().contains(x, y)) {
                int nextIndex = 0;

                for (int presetColor : PRESET_COLORS) {
                    if (this.getPresetColorRect(colorPicker, nextIndex++).contains(x, y)) {
                        rulesPopup.setPickedColor(presetColor);
                        rulesPopup.closeColorPicker();
                        return;
                    }
                }

                if (colorPicker.getHexField().contains(x, y)) {
                    rulesPopup.setHexFieldFocused(true);
                    rulesPopup.getHexField()
                        .moveCursor(
                            getCursorIndexWithDefaults(
                                this,
                                rulesPopup.getHexField().getText(),
                                colorPicker.getHexText(),
                                x,
                                14.0F,
                                UiFonts.INSTANCE.getRegular(),
                                0.0F,
                                32,
                                null
                            ),
                            false
                        );
                }

                return;
            }

            rulesPopup.closeColorPicker();
        }

        HighlightRulesLayout layout = this.layoutRulesPopup(rulesPopup);
        if (!layout.getBounds().contains(x, y)) {
            this.rulesPopup = null;
        } else if (layout.getAddButton().contains(x, y)) {
            rulesPopup.addRule();
            rulesPopup.startEditing(CollectionsKt.getLastIndex(rulesPopup.getRules()));
        } else if (layout.getListArea().contains(x, y)) {
            int index = (int)((y - layout.getListArea().getY() + rulesPopup.getScroll()) / RULE_HEIGHT);
            HighlightRuleSpec rule = CollectionsKt.getOrNull(rulesPopup.getRules(), index);
            if (rule != null) {
                Rect ruleRect = this.getRuleRect(layout, rulesPopup, index);
                if (this.getRuleHandleRect(ruleRect).contains(x, y)) {
                    rulesPopup.resetEditingIndex();
                    rulesPopup.setDraggedIndex(index);
                    rulesPopup.setDragOffsetY(y - ruleRect.getY());
                    rulesPopup.setDropIndex(index);
                } else if (this.getRuleCheckboxRect(ruleRect).contains(x, y)) {
                    rulesPopup.resetEditingIndex();
                    rulesPopup.setRuleEnabled(index, !rule.isEnabled());
                } else if (this.getRuleDeleteRect(ruleRect).contains(x, y)) {
                    rulesPopup.removeRule(index);
                } else if (this.getRuleSwatchRect(ruleRect).contains(x, y)) {
                    rulesPopup.resetEditingIndex();
                    rulesPopup.openColorPicker(index, this.getRuleSwatchRect(ruleRect));
                } else if (this.getRuleTextRect(ruleRect).contains(x, y)) {
                    rulesPopup.startEditing(index);
                    rulesPopup.getRuleField()
                        .moveCursor(
                            this.getCursorIndex(
                                rulesPopup.getRuleField().getText(),
                                this.getRuleTextRect(ruleRect),
                                x,
                                14.0F,
                                UiFonts.INSTANCE.getRegular(),
                                this.getRuleTextOffset(rulesPopup, this.getRuleTextRect(ruleRect))
                            ),
                            false
                        );
                } else {
                    rulesPopup.resetEditingIndex();
                }
            }
        }
    }

    private final void dragColumn(ColumnsPopup columnsPopup, float y) {
        if (columnsPopup.getDraggedColumn() != null) {
            ColumnsPopupLayout layout = this.layoutColumnsPopup(columnsPopup);
            columnsPopup.setDropIndex(
                RangesKt.coerceIn(
                    (int)((y - columnsPopup.getDragOffsetY() - layout.getShownRowsY()) / COLUMN_ROW_HEIGHT + 0.5F),
                    0,
                    CollectionsKt.getLastIndex(columnsPopup.getOption().get())
                )
            );
        }
    }

    private final void dropColumn(ColumnsPopup columnsPopup) {
        String draggedKey = columnsPopup.getDraggedColumn();
        if (draggedKey != null) {
            columnsPopup.moveColumn(draggedKey, columnsPopup.getDropIndex());
            columnsPopup.setDraggedColumn(null);
        }
    }

    private final void dragRule(HighlightRulesPopup rulesPopup, float y) {
        if (rulesPopup.getDraggedIndex() != null) {
            HighlightRulesLayout layout = this.layoutRulesPopup(rulesPopup);
            rulesPopup.setDropIndex(
                RangesKt.coerceIn(
                    (int)((y - rulesPopup.getDragOffsetY() - layout.getListArea().getY() + rulesPopup.getScroll()) / RULE_HEIGHT + 0.5F),
                    0,
                    CollectionsKt.getLastIndex(rulesPopup.getRules())
                )
            );
        }
    }

    private final void dropRule(HighlightRulesPopup rulesPopup) {
        Integer draggedIndex = rulesPopup.getDraggedIndex();
        if (draggedIndex != null) {
            rulesPopup.moveRule(draggedIndex, rulesPopup.getDropIndex());
            rulesPopup.setDraggedIndex(null);
        }
    }

    private final ColumnsPopupLayout layoutColumnsPopup(ColumnsPopup columnsPopup) {
        int shownCount = columnsPopup.getOption().get().size();
        int hiddenCount = columnsPopup.getHiddenColumns().size();
        Pair previewSize = this.getPreviewSize(columnsPopup);
        float previewWidth = ((Number)previewSize.component1()).floatValue();
        float previewHeight = ((Number)previewSize.component2()).floatValue();
        float previewSpace = columnsPopup.getOption().getPreview() != null ? previewHeight + 8.0F : 0.0F;
        float height = 8.0F + previewSpace + COLUMNS_HEADER_HEIGHT + shownCount * COLUMN_ROW_HEIGHT + (hiddenCount > 0
            ? COLUMNS_HEADER_HEIGHT + hiddenCount * COLUMN_ROW_HEIGHT
            : 0.0F) + 8.0F;
        float width = RangesKt.coerceAtMost(Math.max(columnsPopup.getAnchor().getWidth(), Math.max(COLUMNS_POPUP_MIN_WIDTH, previewWidth + 16.0F)), this.getScreenWidth() - 16.0F);
        float below = columnsPopup.getAnchor().getBottom() + 6.0F;
        float preferredY = below + height > this.getScreenHeight() - 8.0F ? columnsPopup.getAnchor().getY() - 6.0F - height : below;
        float y = RangesKt.coerceIn(preferredY, 8.0F, RangesKt.coerceAtLeast(this.getScreenHeight() - 8.0F - height, 8.0F));
        float x = RangesKt.coerceIn(columnsPopup.getAnchor().getRight() - width, 8.0F, this.getScreenWidth() - 8.0F - width);
        Rect box = new Rect(x, y, width, height);
        Rect previewRect = columnsPopup.getOption().getPreview() != null
            ? new Rect(x + 8.0F, y + 8.0F, width - 16.0F, previewHeight)
            : null;
        Rect shownHeader = new Rect(x + 8.0F, y + 8.0F + previewSpace, width - 16.0F, COLUMNS_HEADER_HEIGHT);
        float shownRowsY = shownHeader.getBottom();
        Rect hiddenHeader = new Rect(x + 8.0F, shownRowsY + shownCount * COLUMN_ROW_HEIGHT, width - 16.0F, hiddenCount > 0 ? COLUMNS_HEADER_HEIGHT : 0.0F);
        return new ColumnsPopupLayout(box, previewRect, shownHeader, shownRowsY, hiddenHeader, hiddenHeader.getBottom());
    }

    private final Pair<Float, Float> getPreviewSize(ColumnsPopup columnsPopup) {
        ColumnsPreview preview = columnsPopup.getOption().getPreview();
        if (preview == null) {
            return TuplesKt.to(0.0F, 0.0F);
        }

        Pair size = preview.getSize(columnsPopup.getOption().get());
        int width = ((Number)size.component1()).intValue();
        int height = ((Number)size.component2()).intValue();
        float pixelScale = this.getPreviewScale() / this.getScale();
        return TuplesKt.to(width * pixelScale + 24.0F, PREVIEW_TOP + height * pixelScale + 12.0F);
    }

    private final Rect getColumnHandleRect(Rect rect) {
        return new Rect(rect.getX() + 26.0F, rect.getY(), 24.0F, rect.getHeight());
    }

    private final Rect getColumnCheckboxRect(Rect rect) {
        return new Rect(rect.getX() + 54.0F, rect.getCenterY() - 9.0F, 18.0F, 18.0F);
    }

    private final HighlightRulesLayout layoutRulesPopup(HighlightRulesPopup rulesPopup) {
        int ruleCount = rulesPopup.getRules().size();
        float listHeight = ruleCount == 0 ? EMPTY_RULES_HEIGHT : RangesKt.coerceAtMost(ruleCount, MAX_VISIBLE_RULES) * RULE_HEIGHT;
        float width = RangesKt.coerceAtMost(RULES_POPUP_WIDTH, this.getScreenWidth() - 16.0F);
        float height = 8.0F + listHeight + 8.0F + ADD_RULE_HEIGHT + 6.0F + RULES_HINT_HEIGHT + 8.0F;
        float below = rulesPopup.getAnchor().getBottom() + 6.0F;
        float preferredY = below + height > this.getScreenHeight() - 8.0F ? rulesPopup.getAnchor().getY() - 6.0F - height : below;
        float y = RangesKt.coerceIn(preferredY, 8.0F, RangesKt.coerceAtLeast(this.getScreenHeight() - 8.0F - height, 8.0F));
        float x = RangesKt.coerceIn(rulesPopup.getAnchor().getRight() - width, 8.0F, this.getScreenWidth() - 8.0F - width);
        Rect box = new Rect(x, y, width, height);
        Rect listArea = new Rect(x + 8.0F, y + 8.0F, width - 16.0F, listHeight);
        Rect addButton = new Rect(x + 8.0F, listArea.getBottom() + 8.0F, width - 16.0F, ADD_RULE_HEIGHT);
        Rect hint = new Rect(x + 12.0F, addButton.getBottom() + 6.0F, width - 24.0F, RULES_HINT_HEIGHT);
        return new HighlightRulesLayout(box, listArea, addButton, hint);
    }

    private final float getMaxRulesScroll(HighlightRulesPopup rulesPopup, HighlightRulesLayout layout) {
        return RangesKt.coerceAtLeast(rulesPopup.getRules().size() * RULE_HEIGHT - layout.getListArea().getHeight(), 0.0F);
    }

    private final Rect getRuleRect(HighlightRulesLayout layout, HighlightRulesPopup rulesPopup, int index) {
        return new Rect(
            layout.getListArea().getX(),
            layout.getListArea().getY() + index * RULE_HEIGHT - rulesPopup.getScroll(),
            layout.getListArea().getWidth(),
            RULE_HEIGHT
        );
    }

    private final Rect getRuleHandleRect(Rect rect) {
        return new Rect(rect.getX() + 6.0F, rect.getCenterY() - 8.0F, 16.0F, 16.0F);
    }

    private final Rect getRuleCheckboxRect(Rect rect) {
        return new Rect(rect.getX() + 26.0F, rect.getCenterY() - 9.0F, 18.0F, 18.0F);
    }

    private final Rect getRuleDeleteRect(Rect rect) {
        return new Rect(rect.getRight() - 34.0F, rect.getCenterY() - 14.0F, 28.0F, 28.0F);
    }

    private final Rect getRuleSwatchRect(Rect rect) {
        return new Rect(this.getRuleDeleteRect(rect).getX() - 6.0F - 32.0F, rect.getCenterY() - 11.0F, 32.0F, 22.0F);
    }

    private final Rect getRuleTextRect(Rect rect) {
        float x = this.getRuleCheckboxRect(rect).getRight() + 12.0F;
        return new Rect(x, rect.getY() + 4.0F, this.getRuleSwatchRect(rect).getX() - 12.0F - x, 32.0F);
    }

    private final float getRuleTextOffset(HighlightRulesPopup rulesPopup, Rect rect) {
        float caretX = UiRenderer.getTextWidthWithDefaults(
            this.renderer,
            rulesPopup.getRuleField()
                .getText()
                .substring(0, RangesKt.coerceAtMost(rulesPopup.getRuleField().getCursor(), rulesPopup.getRuleField().getText().length())),
            14.0F,
            null,
            4,
            null
        );
        return RangesKt.coerceAtLeast(caretX - rect.getWidth() + 2.0F, 0.0F);
    }

    private final ColorPickerLayout layoutColorPicker(HighlightRulesPopup rulesPopup) {
        int rowCount = (PRESET_COLORS.length + PRESET_COLORS_PER_ROW - 1) / PRESET_COLORS_PER_ROW;
        float gridWidth = PRESET_COLORS_PER_ROW * PRESET_COLOR_SIZE + (PRESET_COLORS_PER_ROW - 1) * PRESET_COLOR_GAP;
        float gridHeight = rowCount * PRESET_COLOR_SIZE + (rowCount - 1) * PRESET_COLOR_GAP;
        float width = 12.0F + gridWidth + 12.0F;
        float height = 32.0F + gridHeight + 12.0F + HEX_FIELD_HEIGHT + 10.0F;
        Rect anchor = rulesPopup.getColorPickerAnchor();
        float below = anchor.getBottom() + 6.0F;
        float preferredY = below + height > this.getScreenHeight() - 8.0F ? anchor.getY() - 6.0F - height : below;
        float y = RangesKt.coerceIn(preferredY, 8.0F, RangesKt.coerceAtLeast(this.getScreenHeight() - 8.0F - height, 8.0F));
        float x = RangesKt.coerceIn(anchor.getRight() - width, 8.0F, this.getScreenWidth() - 8.0F - width);
        Rect box = new Rect(x, y, width, height);
        float gridY = y + 10.0F + 14.0F + 8.0F;
        Rect hexField = new Rect(x + 12.0F, gridY + gridHeight + 12.0F, width - 24.0F, HEX_FIELD_HEIGHT);
        Rect hexTextRect = new Rect(hexField.getX() + 22.0F, hexField.getY(), hexField.getWidth() - 30.0F, hexField.getHeight());
        return new ColorPickerLayout(box, gridY, hexField, hexTextRect);
    }

    private final Rect getPresetColorRect(ColorPickerLayout layout, int index) {
        return new Rect(layout.getBounds().getX() + 12.0F + (index % PRESET_COLORS_PER_ROW) * (PRESET_COLOR_SIZE + PRESET_COLOR_GAP), layout.getSwatchesY() + (index / PRESET_COLORS_PER_ROW) * (PRESET_COLOR_SIZE + PRESET_COLOR_GAP), PRESET_COLOR_SIZE, PRESET_COLOR_SIZE);
    }

    private final Integer parseHexColor(String text) {
        return text.length() == 6 ? StringsKt.toIntOrNull(text, 16) : null;
    }

    private final int toOpaque(int rgb) {
        return 0xFF000000 | rgb & 0xFFFFFF;
    }

    private final int ensureReadable(int rgb) {
        int red = rgb >> 16 & 0xFF;
        int green = rgb >> 8 & 0xFF;
        int blue = rgb & 0xFF;
        float luminance = 0.299F * red + 0.587F * green + 0.114F * blue;
        if (luminance >= MIN_LUMINANCE) {
            return this.toOpaque(rgb);
        }

        float whiteShare = RangesKt.coerceIn((MIN_LUMINANCE - luminance) / (255.0F - luminance), 0.0F, 1.0F);
        return 0xFF000000 | lighten(whiteShare, red) << 16 | lighten(whiteShare, green) << 8 | lighten(whiteShare, blue);
    }

    private final Rect getChoicePopupRect(ChoicePopup choicePopup) {
        float height = RangesKt.coerceIn(choicePopup.getLabels().size(), 1, MAX_VISIBLE_CHOICES) * CHOICE_HEIGHT + 8.0F + (choicePopup.isSearchable()
            ? CHOICE_FILTER_HEIGHT + 4.0F
            : 0.0F);
        float width = Math.max(choicePopup.getAnchor().getWidth(), choicePopup.isSearchable() ? FILTERED_CHOICE_MIN_WIDTH : 0.0F);
        float below = choicePopup.getAnchor().getBottom() + 6.0F;
        float y = below + height > this.getScreenHeight() - 8.0F ? choicePopup.getAnchor().getY() - 6.0F - height : below;
        return new Rect(choicePopup.getAnchor().getRight() - width, y, width, height);
    }

    private final Rect getChoiceFilterRect(Rect popupRect) {
        return new Rect(popupRect.getX() + 4.0F, popupRect.getY() + 4.0F, popupRect.getWidth() - 8.0F, CHOICE_FILTER_HEIGHT);
    }

    private final Rect getChoiceFilterTextRect(Rect filterRect) {
        return new Rect(filterRect.getX() + 30.0F, filterRect.getY(), filterRect.getWidth() - 38.0F, filterRect.getHeight());
    }

    private final Rect getChoiceListRect(ChoicePopup choicePopup, Rect popupRect) {
        float y = choicePopup.isSearchable() ? popupRect.getY() + 4.0F + CHOICE_FILTER_HEIGHT + 4.0F : popupRect.getY() + 4.0F;

        return new Rect(popupRect.getX() + 4.0F, y, popupRect.getWidth() - 8.0F, popupRect.getBottom() - 4.0F - y);
    }

    private final Rect getChoiceRect(ChoicePopup choicePopup, Rect listRect, int index) {
        return new Rect(listRect.getX(), listRect.getY() + index * CHOICE_HEIGHT - choicePopup.getScroll(), listRect.getWidth(), CHOICE_HEIGHT);
    }

    private final float getMaxChoiceScroll(ChoicePopup choicePopup, Rect listRect) {
        return RangesKt.coerceAtLeast(choicePopup.getVisibleIndices().size() * CHOICE_HEIGHT - listRect.getHeight(), 0.0F);
    }

    private final int getCursorIndex(String text, Rect rect, float mouseX, float textSize, UiFont font, float scrollOffset) {
        float targetX = mouseX - rect.getX() + scrollOffset;

        int index = 0;
        int length = text.length();
        if (index <= length) {
            while (true) {
                float left = this.renderer.getTextWidth(text.substring(0, index), textSize, font);
                float right = index == text.length() ? left : this.renderer.getTextWidth(text.substring(0, index + 1), textSize, font);
                if (targetX < (left + right) / 2.0F) {
                    return index;
                }

                if (index == length) {
                    break;
                }

                index++;
            }
        }

        return text.length();
    }

    static int getCursorIndexWithDefaults(
        ConfigUi configUi,
        String text,
        Rect rect,
        float mouseX,
        float textSize,
        UiFont font,
        float scrollOffset,
        int defaultsMask,
        Object marker
    ) {
        if ((defaultsMask & 32) != 0) {
            scrollOffset = 0.0F;
        }

        return configUi.getCursorIndex(text, rect, mouseX, textSize, font, scrollOffset);
    }

    private final String ellipsize(String text, float maxWidth, float textSize, UiFont font) {
        if (this.renderer.getTextWidth(text, textSize, font) <= maxWidth) {
            return text;
        }

        int length = text.length();

        while (
            length > 0
                && this.renderer.getTextWidth(StringsKt.trimEnd(text.substring(0, length)).toString() + "...", textSize, font) > maxWidth
        ) {
            length--;
        }

        return StringsKt.trimEnd(text.substring(0, length)).toString() + "...";
    }

    private final List<String> wrapText(String text, float maxWidth, float textSize) {
        List<String> lines = new ArrayList<>();
        String line = "";

        for (String word : StringsKt.split(text, new char[]{' '}, false, 0)) {
            String candidate = (line.length() == 0) ? word : line + ' ' + word;

            if ((line.length() > 0) && UiRenderer.getTextWidthWithDefaults(this.renderer, candidate, textSize, null, 4, null) > maxWidth) {
                lines.add(line);
                line = word;
            } else {
                line = candidate;
            }
        }

        if (line.length() > 0) {
            lines.add(line);
        }

        return lines;
    }

    private final float getSliderFraction(SliderOption sliderOption) {
        if (sliderOption.getRange().getLast() == sliderOption.getRange().getFirst()) {
            return 0.0F;
        }

        return (float)(sliderOption.get() - sliderOption.getRange().getFirst()) / (sliderOption.getRange().getLast() - sliderOption.getRange().getFirst());
    }

    private final void setSliderFromMouse(SliderOption sliderOption, Rect track, float mouseX) {
        float fraction = RangesKt.coerceIn((mouseX - track.getX()) / track.getWidth(), 0.0F, 1.0F);
        sliderOption.set(
            sliderOption.getRange().getFirst() + MathKt.roundToInt(fraction * (sliderOption.getRange().getLast() - sliderOption.getRange().getFirst()))
        );
    }

    private final int getSelectedIndex(ChoiceOption<?> option) {
        return option.getChoices().indexOf(option.get());
    }

    private final <T> List<String> getChoiceLabels(ChoiceOption<T> option) {
        List<T> choices = option.getChoices();
        Function1 label = option.getLabel();
        List labels = new ArrayList(CollectionsKt.collectionSizeOrDefault(choices, 10));

        for (T choice : choices) {
            labels.add(label.invoke(choice));
        }

        return labels;
    }

    private final <T> Integer getSelectedColor(ChoiceOption<T> option) {
        Function1<T, Integer> colorOf = option.getColor();
        return colorOf != null ? colorOf.invoke(option.get()) : null;
    }

    private final <T> List<Integer> getChoiceColors(ChoiceOption<T> option) {
        Function1 colorOf = option.getColor();
        if (colorOf == null) {
            return null;
        }

        List<T> choices = option.getChoices();
        List colors = new ArrayList(CollectionsKt.collectionSizeOrDefault(choices, 10));

        for (T choice : choices) {
            colors.add(colorOf.invoke(choice));
        }

        return colors;
    }

    private final <T> void setChoice(ChoiceOption<T> option, int index) {
        option.set(option.getChoices().get(index));
    }

    private static final int lighten(float whiteShare, int channel) {
        return RangesKt.coerceIn(MathKt.roundToInt(channel + (255 - channel) * whiteShare), 0, 255);
    }

    public static final int[] getPresetColors() {
        return PRESET_COLORS;
    }

    /** Kotlin companion object. */
    public static final class Companion {
        Companion() {
        }

        public final int[] getPresetColors() {
            return ConfigUi.getPresetColors();
        }
    }
}
