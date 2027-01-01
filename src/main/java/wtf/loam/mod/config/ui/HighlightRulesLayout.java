package wtf.loam.mod.config.ui;

/** Areas of the highlight rules popup. */
final class HighlightRulesLayout {
    private final Rect bounds;
    private final Rect listArea;
    private final Rect addButton;
    private final Rect hint;

    public HighlightRulesLayout(Rect bounds, Rect listArea, Rect addButton, Rect hint) {
        this.bounds = bounds;
        this.listArea = listArea;
        this.addButton = addButton;
        this.hint = hint;
    }

    public final Rect getBounds() {
        return this.bounds;
    }

    public final Rect getListArea() {
        return this.listArea;
    }

    public final Rect getAddButton() {
        return this.addButton;
    }

    public final Rect getHint() {
        return this.hint;
    }
}
