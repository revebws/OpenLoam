package wtf.loam.mod.config.ui;

import wtf.loam.mod.config.Option;

/** An option and the row it is drawn in. */
final class OptionRow {
    private final Option<?> option;
    private final Rect rect;

    public OptionRow(Option<?> option, Rect rect) {
        this.option = option;
        this.rect = rect;
    }

    public final Option<?> getOption() {
        return this.option;
    }

    public final Rect getRect() {
        return this.rect;
    }
}
