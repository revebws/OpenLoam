package wtf.loam.mod.config;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.util.EnumChatFormatting;

/** Cached list of all chat formatting codes. */
public final class ChatColorEntries {
    public static final EnumEntries<EnumChatFormatting> enumEntries = EnumEntriesKt.enumEntries(EnumChatFormatting.values());
}
