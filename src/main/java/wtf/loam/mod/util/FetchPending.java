package wtf.loam.mod.util;

/** The value is still being fetched. */
public final class FetchPending implements FetchState {
    public static final FetchPending INSTANCE = new FetchPending();

    private FetchPending() {
    }
}
