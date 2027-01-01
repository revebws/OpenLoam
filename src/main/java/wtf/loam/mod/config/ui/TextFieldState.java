package wtf.loam.mod.config.ui;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

/** Editable text of a field: content, cursor, selection and keyboard handling. */
public final class TextFieldState {
    private final int maxLength;
    private final Function1<Character, Boolean> filter;
    private String text;
    private int cursor;
    private int selectionAnchor;

    public TextFieldState(int maxLength, Function1<Character, Boolean> filter) {
        this.maxLength = maxLength;
        this.filter = filter;
        this.text = "";
    }

    public final String getText() {
        return this.text;
    }

    public final int getCursor() {
        return this.cursor;
    }

    public final int getSelectionStart() {
        return Math.min(this.cursor, this.selectionAnchor);
    }

    public final int getSelectionEnd() {
        return Math.max(this.cursor, this.selectionAnchor);
    }

    public final boolean hasSelection() {
        return this.cursor != this.selectionAnchor;
    }

    public final String getSelectedText() {
        return this.text.substring(this.getSelectionStart(), this.getSelectionEnd());
    }

    public final void setText(String text) {
        this.text = StringsKt.take(text, this.maxLength);
        this.cursor = this.text.length();
        this.selectionAnchor = this.cursor;
    }

    public final void moveCursor(int index, boolean keepSelection) {
        this.cursor = RangesKt.coerceIn(index, 0, this.text.length());
        if (!keepSelection) {
            this.selectionAnchor = this.cursor;
        }
    }

    public final TextFieldResult handleKey(char character, int keyCode, boolean shift, boolean ctrl) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            return TextFieldResult.Cancel;
        } else if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
            return TextFieldResult.Commit;
        } else if (ctrl && keyCode == Keyboard.KEY_A) {
            this.selectionAnchor = 0;
            this.cursor = this.text.length();
            return TextFieldResult.Used;
        } else if (ctrl && keyCode == Keyboard.KEY_C) {
            if (this.hasSelection()) {
                GuiScreen.setClipboardString(this.getSelectedText());
            }

            return TextFieldResult.Used;
        } else if (ctrl && keyCode == Keyboard.KEY_X) {
            if (!this.hasSelection()) {
                return TextFieldResult.Used;
            }

            GuiScreen.setClipboardString(this.getSelectedText());
            this.insert("");
            return TextFieldResult.Changed;
        } else if (ctrl && keyCode == Keyboard.KEY_V) {
            return this.paste();
        } else if (keyCode == Keyboard.KEY_LEFT) {
            int index;
            if (ctrl) {
                index = this.findPreviousWord(this.cursor);
            } else {
                index = this.hasSelection() && !shift ? this.getSelectionStart() : this.cursor - 1;
            }

            this.moveCursor(index, shift);
            return TextFieldResult.Used;
        } else if (keyCode == Keyboard.KEY_RIGHT) {
            int index;
            if (ctrl) {
                index = this.findNextWord(this.cursor);
            } else {
                index = this.hasSelection() && !shift ? this.getSelectionEnd() : this.cursor + 1;
            }

            this.moveCursor(index, shift);
            return TextFieldResult.Used;
        } else if (keyCode == Keyboard.KEY_HOME) {
            this.moveCursor(0, shift);
            return TextFieldResult.Used;
        } else if (keyCode == Keyboard.KEY_END) {
            this.moveCursor(this.text.length(), shift);
            return TextFieldResult.Used;
        } else if (keyCode == Keyboard.KEY_BACK) {
            if (this.hasSelection()) {
                this.insert("");
            } else {
                this.delete(ctrl ? this.findPreviousWord(this.cursor) : this.cursor - 1, this.cursor);
            }

            return TextFieldResult.Changed;
        } else if (keyCode == Keyboard.KEY_DELETE) {
            if (this.hasSelection()) {
                this.insert("");
            } else {
                this.delete(this.cursor, ctrl ? this.findNextWord(this.cursor) : this.cursor + 1);
            }

            return TextFieldResult.Changed;
        } else if (character >= ' ' && character != 127 && this.filter.invoke(character)) {
            this.insert(String.valueOf(character));
            return TextFieldResult.Changed;
        } else {
            return TextFieldResult.Used;
        }
    }

    private final TextFieldResult paste() {
        String clipboard = GuiScreen.getClipboardString();
        if (clipboard == null) {
            clipboard = "";
        }

        CharSequence singleSpaced = StringsKt.replace(clipboard, "\r\n", " ", false);
        List<Character> characters = new ArrayList<>(singleSpaced.length());

        for (int i = 0; i < singleSpaced.length(); i++) {
            char character = singleSpaced.charAt(i);
            switch (character) {
                case '\n':
                case '\r':
                    character = ' ';
                    break;
                default:
            }

            characters.add(character);
        }

        List<Character> accepted = new ArrayList<>();

        for (Character boxed : characters) {
            char character = boxed;
            if (character >= ' ' && character != 127 && this.filter.invoke(character)) {
                accepted.add(boxed);
            }
        }

        String pasted = CollectionsKt.joinToString(accepted, "", "", "", -1, "...", null);
        if (pasted.length() == 0) {
            return TextFieldResult.Used;
        }

        this.insert(pasted);
        return TextFieldResult.Changed;
    }

    /** Replaces the selection, without exceeding the maximum length. */
    private final void insert(String text) {
        String inserted = StringsKt.take(text, RangesKt.coerceAtLeast(this.maxLength - (this.text.length() - (this.getSelectionEnd() - this.getSelectionStart())), 0));
        this.text = this.text.substring(0, this.getSelectionStart()) + inserted + this.text.substring(this.getSelectionEnd());
        this.cursor = this.getSelectionStart() + inserted.length();
        this.selectionAnchor = this.cursor;
    }

    private final void delete(int from, int to) {
        int start = RangesKt.coerceIn(from, 0, this.text.length());
        int end = RangesKt.coerceIn(to, 0, this.text.length());
        if (start < end) {
            this.text = this.text.substring(0, start) + this.text.substring(end);
            this.cursor = start;
            this.selectionAnchor = start;
        }
    }

    private final int findPreviousWord(int from) {
        int index = RangesKt.coerceIn(from, 0, this.text.length());

        while (index > 0 && CharsKt.isWhitespace(this.text.charAt(index - 1))) {
            index--;
        }

        while (index > 0 && !CharsKt.isWhitespace(this.text.charAt(index - 1))) {
            index--;
        }

        return index;
    }

    private final int findNextWord(int from) {
        int index = RangesKt.coerceIn(from, 0, this.text.length());

        while (index < this.text.length() && CharsKt.isWhitespace(this.text.charAt(index))) {
            index++;
        }

        while (index < this.text.length() && !CharsKt.isWhitespace(this.text.charAt(index))) {
            index++;
        }

        return index;
    }

    public static final boolean acceptAll(char character) {
        return true;
    }

    public TextFieldState() {
        this(256, TextFieldState::acceptAll);
    }
}
