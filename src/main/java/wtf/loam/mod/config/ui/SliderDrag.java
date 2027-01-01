package wtf.loam.mod.config.ui;

import wtf.loam.mod.config.SliderOption;

/** The knob of a slider is being dragged. */
public final class SliderDrag implements DragState {
    private final SliderOption option;
    private final Rect track;

    public SliderDrag(SliderOption option, Rect track) {
        this.option = option;
        this.track = track;
    }

    public final SliderOption getOption() {
        return this.option;
    }

    public final Rect getTrack() {
        return this.track;
    }
}
