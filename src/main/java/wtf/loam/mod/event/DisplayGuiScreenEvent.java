package wtf.loam.mod.event;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.GuiScreen;

/** Posted before Minecraft replaces the current screen; cancelling keeps it. */
public final class DisplayGuiScreenEvent extends CancellableEvent {
    private final GuiScreen current;
    private final GuiScreen newScreen;

    public DisplayGuiScreenEvent(GuiScreen current, GuiScreen newScreen) {
        super(false);
        this.current = current;
        this.newScreen = newScreen;
    }

    public final GuiScreen getCurrent() {
        return this.current;
    }

    public final GuiScreen getNewScreen() {
        return this.newScreen;
    }

    public final GuiScreen component1() {
        return this.current;
    }

    public final GuiScreen component2() {
        return this.newScreen;
    }

    public final DisplayGuiScreenEvent copy(GuiScreen current, GuiScreen newScreen) {
        return new DisplayGuiScreenEvent(current, newScreen);
    }

    public static DisplayGuiScreenEvent copyWithDefaults(
        DisplayGuiScreenEvent event, GuiScreen current, GuiScreen newScreen, int mask, Object marker
    ) {
        if ((mask & 1) != 0) {
            current = event.current;
        }

        if ((mask & 2) != 0) {
            newScreen = event.newScreen;
        }

        return event.copy(current, newScreen);
    }

    @Override
    public String toString() {
        return "DisplayGuiScreenEvent(current=" + this.current + ", new=" + this.newScreen + ')';
    }

    @Override
    public int hashCode() {
        return (this.current == null ? 0 : this.current.hashCode()) * 31 + (this.newScreen == null ? 0 : this.newScreen.hashCode());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof DisplayGuiScreenEvent)) {
            return false;
        }

        DisplayGuiScreenEvent other = (DisplayGuiScreenEvent)obj;
        return Intrinsics.areEqual(this.current, other.current)
            && Intrinsics.areEqual(this.newScreen, other.newScreen);
    }
}
