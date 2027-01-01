package wtf.loam.mod.feature.overlay;

import java.util.List;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;

/** Content and spacing of one overlay grid, ready to be measured and drawn. */
final class GridData {
    private final List<OverlayElement> header;
    private final List<OverlayElement> footer;
    private final List<List<OverlayElement>> cells;
    private final int xGap;
    private final int yGap;
    private final int xPadding;
    private final int yPadding;
    private final IntRange playerRows;

    public GridData(
        List<OverlayElement> header,
        List<OverlayElement> footer,
        List<List<OverlayElement>> cells,
        int xGap,
        int yGap,
        int xPadding,
        int yPadding,
        IntRange playerRows
    ) {
        this.header = header;
        this.footer = footer;
        this.cells = cells;
        this.xGap = xGap;
        this.yGap = yGap;
        this.xPadding = xPadding;
        this.yPadding = yPadding;
        this.playerRows = playerRows;
    }

    public static GridData withDefaults(
        List<OverlayElement> header, List<OverlayElement> footer, List<List<OverlayElement>> cells, int xGap, int yGap, int xPadding, int yPadding, IntRange playerRows, int mask
    ) {
        if ((mask & 128) != 0) {
            playerRows = RangesKt.until(0, cells.size());
        }

        return new GridData(header, footer, cells, xGap, yGap, xPadding, yPadding, playerRows);
    }

    public final List<OverlayElement> getHeader() {
        return this.header;
    }

    public final List<OverlayElement> getFooter() {
        return this.footer;
    }

    public final List<List<OverlayElement>> getCells() {
        return this.cells;
    }

    public final int getXGap() {
        return this.xGap;
    }

    public final int getYGap() {
        return this.yGap;
    }

    public final int getXPadding() {
        return this.xPadding;
    }

    public final int getYPadding() {
        return this.yPadding;
    }

    public final IntRange getPlayerRows() {
        return this.playerRows;
    }

    public final int getRowCount() {
        return this.cells.size();
    }

    public final List<OverlayElement> component1() {
        return this.header;
    }

    public final List<OverlayElement> component2() {
        return this.footer;
    }

    public final List<List<OverlayElement>> component3() {
        return this.cells;
    }

    public final int component4() {
        return this.xGap;
    }

    public final int component5() {
        return this.yGap;
    }

    public final int component6() {
        return this.xPadding;
    }

    public final int component7() {
        return this.yPadding;
    }

    public final IntRange component8() {
        return this.playerRows;
    }

    public final GridData copy(
        List<OverlayElement> header,
        List<OverlayElement> footer,
        List<List<OverlayElement>> cells,
        int xGap,
        int yGap,
        int xPadding,
        int yPadding,
        IntRange playerRows
    ) {
        return new GridData(header, footer, cells, xGap, yGap, xPadding, yPadding, playerRows);
    }

    public static GridData copyWithDefaults(
        GridData gridData,
        List<OverlayElement> header,
        List<OverlayElement> footer,
        List<List<OverlayElement>> cells,
        int xGap,
        int yGap,
        int xPadding,
        int yPadding,
        IntRange playerRows,
        int mask,
        Object unused
    ) {
        if ((mask & 1) != 0) {
            header = gridData.header;
        }

        if ((mask & 2) != 0) {
            footer = gridData.footer;
        }

        if ((mask & 4) != 0) {
            cells = gridData.cells;
        }

        if ((mask & 8) != 0) {
            xGap = gridData.xGap;
        }

        if ((mask & 16) != 0) {
            yGap = gridData.yGap;
        }

        if ((mask & 32) != 0) {
            xPadding = gridData.xPadding;
        }

        if ((mask & 64) != 0) {
            yPadding = gridData.yPadding;
        }

        if ((mask & 128) != 0) {
            playerRows = gridData.playerRows;
        }

        return gridData.copy(header, footer, cells, xGap, yGap, xPadding, yPadding, playerRows);
    }

    @Override
    public String toString() {
        return "GridData(header="
            + this.header
            + ", footer="
            + this.footer
            + ", cells="
            + this.cells
            + ", xGap="
            + this.xGap
            + ", yGap="
            + this.yGap
            + ", xPadding="
            + this.xPadding
            + ", yPadding="
            + this.yPadding
            + ", playerRows="
            + this.playerRows
            + ')';
    }

    @Override
    public int hashCode() {
        int result = ((this.header.hashCode() * 31 + this.footer.hashCode()) * 31 + this.cells.hashCode()) * 31 + Integer.hashCode(this.xGap);
        return (((result * 31 + Integer.hashCode(this.yGap)) * 31 + Integer.hashCode(this.xPadding)) * 31 + Integer.hashCode(this.yPadding)) * 31
            + this.playerRows.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof GridData)) {
            return false;
        }

        GridData gridData = (GridData)other;
        return Intrinsics.areEqual(this.header, gridData.header)
            && Intrinsics.areEqual(this.footer, gridData.footer)
            && Intrinsics.areEqual(this.cells, gridData.cells)
            && this.xGap == gridData.xGap
            && this.yGap == gridData.yGap
            && this.xPadding == gridData.xPadding
            && this.yPadding == gridData.yPadding
            && Intrinsics.areEqual(this.playerRows, gridData.playerRows);
    }
}
