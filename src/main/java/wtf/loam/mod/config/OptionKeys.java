package wtf.loam.mod.config;

import java.util.Locale;
import kotlin.text.Regex;
import kotlin.text.StringsKt;

/** Derives the ids used in the config file from display names. */
public final class OptionKeys {
    public static final String toId(String name) {
        String normalized = StringsKt.trim(name).toString().toLowerCase(Locale.ROOT);
        String id = StringsKt.trim(new Regex("[^a-z0-9]+").replace(normalized, "-"), '-');
        return id.length() == 0 ? "option" : id;
    }
}
