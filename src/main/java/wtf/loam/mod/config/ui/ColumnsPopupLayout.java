package wtf.loam.mod.config.ui;

/** Areas of the columns popup: preview, shown columns and hidden columns. */
final class ColumnsPopupLayout {
    private final Rect bounds;
    private final Rect preview;
    private final Rect shownHeader;
    private final float shownRowsY;
    private final Rect hiddenHeader;
    private final float hiddenRowsY;

    public ColumnsPopupLayout(Rect bounds, Rect preview, Rect shownHeader, float shownRowsY, Rect hiddenHeader, float hiddenRowsY) {
        this.bounds = bounds;
        this.preview = preview;
        this.shownHeader = shownHeader;
        this.shownRowsY = shownRowsY;
        this.hiddenHeader = hiddenHeader;
        this.hiddenRowsY = hiddenRowsY;
    }

    public final Rect getBounds() {
        return this.bounds;
    }

    public final Rect getPreview() {
        return this.preview;
    }

    public final Rect getShownHeader() {
        return this.shownHeader;
    }

    public final float getShownRowsY() {
        return this.shownRowsY;
    }

    public final Rect getHiddenHeader() {
        return this.hiddenHeader;
    }

    public final float getHiddenRowsY() {
        return this.hiddenRowsY;
    }
}
