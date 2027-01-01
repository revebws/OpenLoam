package wtf.loam.mod.feature.overlay;

import kotlin.ranges.RangesKt;

/** Places several elements next to each other, skipping the empty ones. */
public final class RowElement implements OverlayElement {
    private final OverlayElement[] cells;
    private final int gap;

    public RowElement(OverlayElement[] cells, int gap) {
        this.cells = cells;
        this.gap = gap;
    }

    public final OverlayElement[] getCells() {
        return this.cells;
    }

    public final int getGap() {
        return this.gap;
    }

    @Override
    public int getWidth() {
        int totalWidth = 0;
        for (OverlayElement cell : this.cells) {
            totalWidth += cell.getWidth();
        }

        int visibleCells = 0;
        for (OverlayElement cell : this.cells) {
            if (cell.getWidth() != 0) {
                visibleCells++;
            }
        }

        return totalWidth + RangesKt.coerceAtLeast((visibleCells - 1) * this.gap, 0);
    }

    @Override
    public void render(float x, float y, int width) {
        float cellX = x;
        for (OverlayElement cell : this.cells) {
            int cellWidth = cell.getWidth();
            if (cellWidth != 0) {
                cell.render(cellX, y, cellWidth);
                cellX += cellWidth + this.gap;
            }
        }
    }
}
