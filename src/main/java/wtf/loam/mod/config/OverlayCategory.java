package wtf.loam.mod.config;

import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KProperty;
import wtf.loam.mod.feature.overlay.mode.BedwarsOverlay;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.feature.overlay.mode.OverlayModes;

/** Settings of the stats overlay, with one group per overlay mode. */
public final class OverlayCategory extends Category {
    public static final OverlayCategory INSTANCE = new OverlayCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(OverlayCategory.class, "backgroundOpacity", "getBackgroundOpacity()I", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(OverlayCategory.class, "showTimers", "getShowTimers()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(OverlayCategory.class, "compactTimers", "getCompactTimers()Z", 0))
    };
    private static final OptionGroup generalGroup = Category.groupWithDefaults(INSTANCE, "General", null, 2, null);
    private static final SliderOption backgroundOpacityOption = OptionGroup.sliderWithDefaults(
        generalGroup, "Background Opacity", "How dark the overlay background is, from transparent to solid black", 0, new IntRange(0, 255), 0, 16, null
    );
    private static final Map<OverlayMode, OverlayModeGroup> overlayGroups;
    private static final OptionGroup bedwarsGroup;
    private static final ToggleOption showTimersOption;
    private static final Option<Boolean> compactTimersOption;

    private OverlayCategory() {
        super("Overlay", "The stats overlay shown while holding Tab", "table-large", "General");
    }

    public final int getBackgroundOpacity() {
        return backgroundOpacityOption.getValue(this, PROPERTIES[0]);
    }

    public final void setBackgroundOpacity(int value) {
        backgroundOpacityOption.setValue(this, PROPERTIES[0], value);
    }

    public final Map<OverlayMode, OverlayModeGroup> getOverlayGroups() {
        return overlayGroups;
    }

    public final boolean getShowTimers() {
        return showTimersOption.getValue(this, PROPERTIES[1]);
    }

    public final void setShowTimers(boolean value) {
        showTimersOption.setValue(this, PROPERTIES[1], value);
    }

    public final boolean getCompactTimers() {
        return compactTimersOption.getValue(this, PROPERTIES[2]);
    }

    public final void setCompactTimers(boolean value) {
        compactTimersOption.setValue(this, PROPERTIES[2], value);
    }

    static {
        Iterable<OverlayMode> modes = OverlayModes.INSTANCE.getModes();
        Map<OverlayMode, OverlayModeGroup> groups = new LinkedHashMap<>(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(modes, 10)), 16));

        for (OverlayMode mode : modes) {
            groups.put(mode, new OverlayModeGroup(Category.groupWithDefaults(INSTANCE, mode.getName(), null, 2, null), mode));
        }

        overlayGroups = groups;
        bedwarsGroup = MapsKt.getValue(overlayGroups, BedwarsOverlay.INSTANCE).getGroup();
        showTimersOption = OptionGroup.toggleWithDefaults(bedwarsGroup, "Show Timers", "Shows diamond and emerald timers in the overlay header", false, 4, null);
        compactTimersOption = OptionGroup.toggleWithDefaults(bedwarsGroup, "Compact Timers", null, false, 6, null).enabledWhen(() -> INSTANCE.getShowTimers());
    }
}
