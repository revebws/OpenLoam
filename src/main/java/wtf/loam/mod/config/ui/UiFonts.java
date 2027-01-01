package wtf.loam.mod.config.ui;

/** Fonts of the config screen. */
public final class UiFonts {
    public static final UiFonts INSTANCE = new UiFonts();
    private static final UiFont regular = new UiFont("/assets/loam/fonts/DMSans-Regular.ttf");
    private static final UiFont medium = new UiFont("/assets/loam/fonts/DMSans-Medium.ttf");
    private static final UiFont semiBold = new UiFont("/assets/loam/fonts/DMSans-SemiBold.ttf");

    private UiFonts() {
    }

    public final UiFont getRegular() {
        return regular;
    }

    public final UiFont getMedium() {
        return medium;
    }

    public final UiFont getSemiBold() {
        return semiBold;
    }
}
