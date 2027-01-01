package wtf.loam.mod.feature;

/** A request shown by {@link RequestPopup}; the deny command is null when it can only be dismissed. */
final class PopupRequest {
    private final String title;
    private final String acceptCommand;
    private final String denyCommand;

    public PopupRequest(String title, String acceptCommand, String denyCommand) {
        this.title = title;
        this.acceptCommand = acceptCommand;
        this.denyCommand = denyCommand;
    }

    public final String getTitle() {
        return this.title;
    }

    public final String getAcceptCommand() {
        return this.acceptCommand;
    }

    public final String getDenyCommand() {
        return this.denyCommand;
    }
}
