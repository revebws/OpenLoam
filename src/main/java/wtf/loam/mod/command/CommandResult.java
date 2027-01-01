package wtf.loam.mod.command;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/** What a {@link SubCommand} tells its caller. */
public enum CommandResult {
    OK,
    WRONG_USAGE;

    private static final CommandResult[] values = createValues();
    private static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(values);

    public static EnumEntries<CommandResult> getEnumEntries() {
        return enumEntries;
    }

    private static final CommandResult[] createValues() {
        return new CommandResult[]{OK, WRONG_USAGE};
    }
}
