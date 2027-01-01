package wtf.loam.mod.feature;

import kotlin.jvm.functions.Function2;
import wtf.loam.mod.util.ChatFilter;
import wtf.loam.mod.util.ChatFilters;

/** Creates the chat filter of the Slumber Hotel item messages. */
public final class SlumberFilters {
    public static final ChatFilter createSlumberItemsFilter() {
        return ChatFilters.createChatFilter((Function2)new SlumberItemsFilter(null));
    }
}
