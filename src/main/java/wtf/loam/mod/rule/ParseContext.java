package wtf.loam.mod.rule;

import java.util.Map;
import kotlin.jvm.internal.Intrinsics;
import wtf.loam.mod.feature.overlay.OverlayColumn;

/** Columns a rule may refer to, by name. */
public final class ParseContext {
    private final Map<String, OverlayColumn> columns;

    public ParseContext(Map<String, OverlayColumn> columns) {
        this.columns = columns;
    }

    public final Map<String, OverlayColumn> getColumns() {
        return this.columns;
    }

    public final Map<String, OverlayColumn> component1() {
        return this.columns;
    }

    public final ParseContext copy(Map<String, OverlayColumn> columns) {
        return new ParseContext(columns);
    }

    public static ParseContext copyWithDefaults(ParseContext parseContext, Map<String, OverlayColumn> columns, int mask, Object marker) {
        if ((mask & 1) != 0) {
            columns = parseContext.columns;
        }

        return parseContext.copy(columns);
    }

    @Override
    public String toString() {
        return "ParseContext(columns=" + this.columns + ')';
    }

    @Override
    public int hashCode() {
        return this.columns.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof ParseContext)) {
            return false;
        }

        return Intrinsics.areEqual(this.columns, ((ParseContext)other).columns);
    }
}
