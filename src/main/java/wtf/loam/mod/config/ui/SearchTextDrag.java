package wtf.loam.mod.config.ui;

/** The text of the search field is being selected. */
public final class SearchTextDrag implements DragState {
    public static final SearchTextDrag INSTANCE = new SearchTextDrag();

    private SearchTextDrag() {
    }

    @Override
    public String toString() {
        return "SearchText";
    }

    @Override
    public int hashCode() {
        return -95411359;
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof SearchTextDrag;
    }
}
