package wtf.loam.mod.command;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.hypixel.data.type.GameType;

/** All the game types of Hypixel. */
public final class GameTypeEntries {
    public static final EnumEntries<GameType> enumEntries = EnumEntriesKt.enumEntries(GameType.values());
}
