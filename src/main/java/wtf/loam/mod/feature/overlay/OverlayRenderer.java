package wtf.loam.mod.feature.overlay;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.config.HighlightRule;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.rule.EvaluationContext;
import wtf.loam.mod.util.AccessorUtil;
import wtf.loam.mod.util.FetchDone;
import wtf.loam.mod.util.FetchError;
import wtf.loam.mod.util.FetchPending;
import wtf.loam.mod.util.FetchState;
import wtf.loam.mod.util.FetchStates;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** Builds and draws the player stats overlay, as a table or in compact mode. */
public final class OverlayRenderer {
    private final OverlayElement createCompactName(PlayerData playerData, OverlayConfig overlayConfig) {
        String prefix;
        if (playerData.isNicked()) {
            prefix = "§r§5[NICK] §r";
        } else {
            FetchState<HypixelData> hypixelData = playerData.getHypixelData();
            FetchState<String> prefixState;
            if (hypixelData instanceof FetchDone) {
                String dataPrefix = overlayConfig.getNamePrefix(((FetchDone<HypixelData>)hypixelData).getValue());
                String spacedPrefix = dataPrefix != null ? dataPrefix + ' ' : null;
                prefixState = new FetchDone<>(spacedPrefix != null ? spacedPrefix : "");
            } else if (hypixelData instanceof FetchPending) {
                prefixState = FetchPending.INSTANCE;
            } else if (hypixelData instanceof FetchError) {
                prefixState = new FetchError(((FetchError)hypixelData).getError());
            } else {
                throw new NoWhenBranchMatchedException();
            }

            prefix = FetchStates.valueOrDefault(prefixState, "");
        }

        return new TextElement(prefix + playerData.getDisplayName() + " • ", -1);
    }

    private final GridData createCompactGrid(int screenWidth, List<PlayerData> players, OverlayConfig overlayConfig, OverlayMode mode) {
        // reads the vanilla tab list header or footer
        Function1<Field, List<OverlayElement>> readTabText = field -> {
            Object value;
            try {
                value = field.get(Utils.getMinecraft().ingameGUI.getTabList());
            } catch (Throwable throwable) {
                value = ResultKt.createFailure(throwable);
            }

            IChatComponent component = (IChatComponent)(KotlinCompat.isFailure(value) ? null : value);
            String formattedText = component != null ? component.getFormattedText() : null;
            List<String> lines = formattedText != null
                ? Utils.getMinecraft().fontRendererObj.listFormattedStringToWidth(formattedText, screenWidth - 50)
                : null;
            if (lines == null) {
                return CollectionsKt.emptyList();
            }

            List<OverlayElement> elements = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(lines, 10));
            for (String line : lines) {
                elements.add(new TextElement(line, -1));
            }

            return elements;
        };
        List<OverlayElement> header = CollectionsKt.plus(overlayConfig.getCompactHeader(), readTabText.invoke(AccessorUtil.INSTANCE.getHeader()));
        List<OverlayElement> footer = CollectionsKt.plus(readTabText.invoke(AccessorUtil.INSTANCE.getFooter()), overlayConfig.getCompactFooter());
        List<List<OverlayElement>> rows = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(players, 10));

        for (PlayerData playerData : players) {
            OverlayElement[] row = new OverlayElement[]{HeadElement.companion.create(playerData), null, null};
            OverlayElement[] nameAndStats = new OverlayElement[]{this.createCompactName(playerData, overlayConfig), null};
            OverlayElement[] statAndTags = new OverlayElement[2];
            OverlayElement stat = this.isLoading(playerData) ? this.createLoadingText() : overlayConfig.getCompactStat(playerData);
            statAndTags[0] = stat != null ? stat : new Spacer(0);
            statAndTags[1] = CommonColumns.INSTANCE.getIconTagColumn().createElement(playerData, mode);
            nameAndStats[1] = new RowElement(statAndTags, 3);
            row[1] = new RowElement(nameAndStats, 0);
            OverlayElement suffix = overlayConfig.getCompactSuffix(playerData, mode);
            row[2] = suffix != null
                ? new RightAligned(new RowElement(new OverlayElement[]{new Spacer(5), suffix}, 0))
                : new Spacer(0);
            rows.add(CollectionsKt.listOf(row));
        }

        return GridData.withDefaults(header, footer, rows, 0, 1, 1, 3, null, 128);
    }

    private final GridData createTableGrid(List<PlayerData> players, OverlayConfig overlayConfig, OverlayMode mode) {
        List<OverlayElement> header = overlayConfig.getHeader();
        List<OverlayElement> footer = overlayConfig.getFooter();
        List<OverlayColumn> columns = overlayConfig.getColumns();
        List<OverlayElement> labels = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(columns, 10));

        for (OverlayColumn column : columns) {
            labels.add(new TextElement(column.getLabel(), -1));
        }

        List<List<OverlayElement>> playerRows = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(players, 10));

        for (PlayerData playerData : players) {
            List<OverlayElement> row = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(columns, 10));

            for (OverlayColumn column : columns) {
                row.add(column.createElement(playerData, mode));
            }

            playerRows.add(row);
        }

        List<List<OverlayElement>> rows = CollectionsKt.plus(CollectionsKt.listOf(labels), playerRows);
        return new GridData(header, footer, rows, 5, 1, 5, 5, RangesKt.until(1, rows.size()));
    }

    private final List<Integer> getColumnWidths(List<List<OverlayElement>> rows) {
        List<OverlayElement> firstRow = CollectionsKt.firstOrNull(rows);
        if (firstRow == null) {
            return CollectionsKt.emptyList();
        }

        List<Integer> columnWidths = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(firstRow, 10));
        int nextColumn = 0;

        for (Object ignored : firstRow) {
            int column = nextColumn++;
            if (column < 0) {
                CollectionsKt.throwIndexOverflow();
            }

            Integer maxWidth = null;
            Iterator<List<OverlayElement>> iterator = rows.iterator();
            if (iterator.hasNext()) {
                maxWidth = iterator.next().get(column).getWidth();

                while (iterator.hasNext()) {
                    Integer width = iterator.next().get(column).getWidth();
                    if (((Comparable<Integer>)maxWidth).compareTo(width) < 0) {
                        maxWidth = width;
                    }
                }
            }

            columnWidths.add(maxWidth != null ? maxWidth : 0);
        }

        return columnWidths;
    }

    private final int getGapsSize(int count, int gap) {
        return count <= 1 ? 0 : (count - 1) * gap;
    }

    private final Integer getHighlightColor(PlayerData playerData, OverlayMode overlayMode) {
        for (HighlightRule highlightRule : overlayMode.getSettings().getHighlightRules()) {
            if (highlightRule.getCondition().evaluate(new EvaluationContext(playerData))) {
                return highlightRule.getColor();
            }
        }

        return null;
    }

    public final void renderOverlay(int screenWidth, List<PlayerData> players, boolean compact, OverlayConfig overlayConfig, OverlayMode mode) {
        GridData gridData = compact
            ? this.createCompactGrid(screenWidth, players, overlayConfig, mode)
            : this.createTableGrid(players, overlayConfig, mode);
        this.drawGrid(
            screenWidth / 2,
            20,
            (LoamMod.INSTANCE.getConfig().getOverlayAlpha() & 255) << 24,
            gridData,
            index -> !compact && this.isLoading(players.get(index)),
            index -> {
                Integer highlight = this.getHighlightColor(players.get(index), mode);
                highlight = highlight != null ? highlight & 0xFFFFFF | 0x60000000 : null;
                return compact ? highlight != null ? highlight : 0x20FFFFFF : highlight;
            }
        );
    }

    public final Pair<Integer, Integer> measurePreview(List<PlayerData> players, OverlayConfig overlayConfig, OverlayMode mode) {
        return this.measureGrid(this.createTableGrid(players, overlayConfig, mode));
    }

    public final void renderPreview(List<PlayerData> players, OverlayConfig overlayConfig, OverlayMode mode, int backgroundColor) {
        GridData gridData = this.createTableGrid(players, overlayConfig, mode);
        drawGridWithDefaults(this, this.measureGrid(gridData).getFirst() / 2, 0, backgroundColor, gridData, null, index -> {
            Integer highlight = this.getHighlightColor(players.get(index), mode);
            return highlight != null ? highlight & 0xFFFFFF | 0x60000000 : null;
        }, 16, null);
    }

    public final void renderTable(int screenWidth, List<String> labels, List<List<OverlayElement>> rows) {
        List<OverlayElement> labelRow = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(labels, 10));

        for (String label : labels) {
            labelRow.add(new TextElement(label, -1));
        }

        List<List<OverlayElement>> cells = CollectionsKt.plus(CollectionsKt.listOf(labelRow), rows);
        drawGridWithDefaults(
            this,
            screenWidth / 2,
            20,
            (LoamMod.INSTANCE.getConfig().getOverlayAlpha() & 255) << 24,
            new GridData(CollectionsKt.emptyList(), CollectionsKt.emptyList(), cells, 5, 1, 5, 5, RangesKt.until(1, cells.size())),
            null,
            index -> null,
            16,
            null
        );
    }

    private final boolean isLoading(PlayerData playerData) {
        return !playerData.isNicked() && playerData.getHypixelData() instanceof FetchPending;
    }

    private final OverlayElement createLoadingText() {
        int activeDot = (int)(System.currentTimeMillis() / 250 % 3);
        return new TextElement(CollectionsKt.joinToString(new IntRange(0, 2), "", "", "", -1, "...", dot -> dot == activeDot ? "§fO" : "§7o"), -1);
    }

    private final void drawLoadingText(float centerX, int y) {
        OverlayElement overlayElement = this.createLoadingText();
        overlayElement.render(centerX - overlayElement.getWidth() / 2.0F, y, overlayElement.getWidth());
    }

    private final Pair<Integer, Integer> measureGrid(GridData gridData) {
        List<Integer> columnWidths = this.getColumnWidths(gridData.getCells());
        int cellsWidth = CollectionsKt.sumOfInt(columnWidths) + this.getGapsSize(columnWidths.size(), gridData.getXGap());
        int cellsHeight = gridData.getRowCount() * 8 + this.getGapsSize(gridData.getRowCount(), gridData.getYGap());
        int horizontalPadding = 2 * gridData.getXPadding();
        Integer headerWidth = null;
        Iterator<OverlayElement> headerIterator = gridData.getHeader().iterator();
        if (headerIterator.hasNext()) {
            headerWidth = headerIterator.next().getWidth();

            while (headerIterator.hasNext()) {
                Integer lineWidth = headerIterator.next().getWidth();
                if (((Comparable<Integer>)headerWidth).compareTo(lineWidth) < 0) {
                    headerWidth = lineWidth;
                }
            }
        }

        int headerWidthOrZero = headerWidth != null ? headerWidth : 0;
        Integer footerWidth = null;
        Iterator<OverlayElement> footerIterator = gridData.getFooter().iterator();
        if (footerIterator.hasNext()) {
            footerWidth = footerIterator.next().getWidth();

            while (footerIterator.hasNext()) {
                Integer lineWidth = footerIterator.next().getWidth();
                if (((Comparable<Integer>)footerWidth).compareTo(lineWidth) < 0) {
                    footerWidth = lineWidth;
                }
            }
        }

        int totalWidth = horizontalPadding + Math.max(cellsWidth, Math.max(headerWidthOrZero, footerWidth != null ? footerWidth : 0));
        int totalHeight = 2 * gridData.getYPadding()
            + cellsHeight
            + 8 * gridData.getHeader().size()
            + this.getGapsSize(gridData.getHeader().size(), gridData.getYGap())
            + (!gridData.getHeader().isEmpty() ? gridData.getYPadding() : 0)
            + 8 * gridData.getFooter().size()
            + this.getGapsSize(gridData.getFooter().size(), gridData.getYGap())
            + (!gridData.getFooter().isEmpty() ? gridData.getYPadding() : 0);
        return TuplesKt.to(totalWidth, totalHeight);
    }

    private final void drawGrid(
        int centerX,
        int top,
        int backgroundColor,
        GridData gridData,
        Function1<Integer, Boolean> isPlayerLoading,
        Function1<Integer, Integer> playerRowColor
    ) {
        List<Integer> columnWidths = this.getColumnWidths(gridData.getCells());
        int cellsWidth = CollectionsKt.sumOfInt(columnWidths) + this.getGapsSize(columnWidths.size(), gridData.getXGap());
        Pair<Integer, Integer> size = this.measureGrid(gridData);
        int totalWidth = size.component1();
        Gui.drawRect(centerX - totalWidth / 2, top, centerX + totalWidth / 2, top + size.component2(), backgroundColor);
        int y = top + gridData.getYPadding();

        for (OverlayElement line : gridData.getHeader()) {
            line.render(centerX - (float)line.getWidth() / 2, y, line.getWidth());
            y += 8 + gridData.getYGap();
        }

        if (!gridData.getHeader().isEmpty()) {
            y += gridData.getYPadding() - gridData.getYGap();
        }

        int nextRow = 0;

        for (List<OverlayElement> cells : gridData.getCells()) {
            int row = nextRow++;
            float x = centerX - (float)cellsWidth / 2;
            IntRange playerRows = gridData.getPlayerRows();
            int firstPlayerRow = playerRows.getFirst();
            if (row <= playerRows.getLast() && firstPlayerRow <= row) {
                Integer rowColor = playerRowColor.invoke(row - gridData.getPlayerRows().getFirst());
                if (rowColor != null) {
                    Gui.drawRect((int)x, y, (int)(x + cellsWidth), y + 8, rowColor);
                }
            }

            // last run of empty columns: the loading text is centered in it
            Float emptyStart = null;
            float emptyEnd = 0.0F;
            boolean previousEmpty = false;
            int nextColumn = 0;

            for (OverlayElement cell : cells) {
                int column = nextColumn++;
                if (cell.getWidth() == 0) {
                    if (!previousEmpty) {
                        emptyStart = x;
                    }

                    emptyEnd = x + columnWidths.get(column).floatValue();
                    previousEmpty = true;
                } else {
                    previousEmpty = false;
                }

                cell.render(x, y, columnWidths.get(column));
                x += columnWidths.get(column) + gridData.getXGap();
            }

            IntRange loadableRows = gridData.getPlayerRows();
            int firstLoadableRow = loadableRows.getFirst();
            if (row <= loadableRows.getLast() && firstLoadableRow <= row && isPlayerLoading.invoke(row - gridData.getPlayerRows().getFirst())) {
                this.drawLoadingText(emptyStart != null ? (emptyStart + emptyEnd) / 2 : centerX, y);
            }

            y += 8;
            if (row < CollectionsKt.getLastIndex(gridData.getCells())) {
                y += gridData.getYGap();
            }
        }

        y += gridData.getYPadding();

        for (OverlayElement line : gridData.getFooter()) {
            line.render(centerX - (float)line.getWidth() / 2, y, line.getWidth());
            y += 8 + gridData.getYGap();
        }
    }

    static void drawGridWithDefaults(
        OverlayRenderer overlayRenderer,
        int centerX,
        int top,
        int backgroundColor,
        GridData gridData,
        Function1<Integer, Boolean> isPlayerLoading,
        Function1<Integer, Integer> playerRowColor,
        int mask,
        Object unused
    ) {
        if ((mask & 16) != 0) {
            isPlayerLoading = index -> false;
        }

        overlayRenderer.drawGrid(centerX, top, backgroundColor, gridData, isPlayerLoading, playerRowColor);
    }
}
