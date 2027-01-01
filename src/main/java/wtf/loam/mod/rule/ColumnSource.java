package wtf.loam.mod.rule;

import java.util.Map;
import wtf.loam.mod.feature.overlay.OverlayColumn;

/** Number read from an overlay column of the player. */
public final class ColumnSource implements NumberSource {
    private final NumericColumn column;

    public ColumnSource(String name, Map<String, OverlayColumn> columns) {
        this.column = (NumericColumn)columns.get(name);
    }

    public final NumericColumn getColumn() {
        return this.column;
    }

    @Override
    public Double evaluate(EvaluationContext context) {
        return this.column.getNumericValue(context.getPlayer());
    }
}
