package wtf.loam.mod.config.ui;

import wtf.loam.mod.config.StringOption;

/** The text of an option field is being selected. */
public final class TextSelectionDrag implements DragState {
    private final StringOption option;
    private final Rect textArea;

    public TextSelectionDrag(StringOption option, Rect textArea) {
        this.option = option;
        this.textArea = textArea;
    }

    public final StringOption getOption() {
        return this.option;
    }

    public final Rect getTextArea() {
        return this.textArea;
    }
}
