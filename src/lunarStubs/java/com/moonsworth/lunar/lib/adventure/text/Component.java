package com.moonsworth.lunar.lib.adventure.text;

/** Compile-only signature of the class shipped with Lunar Client. */
public interface Component {
    static TextComponent text(String content) {
        throw new UnsupportedOperationException();
    }

    Component append(Component component);
}
