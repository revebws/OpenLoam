package wtf.loam.mod.command;

import java.util.ArrayList;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.text.StringsKt;
import net.minecraft.command.CommandHandler;

/** The list of the {@link SubCommand}s, their registration and their tab completion. */
public final class Commands {
    private static final List<SubCommand> subCommands = CollectionsKt.listOf(
        HelpCommand.INSTANCE,
        StatsCommand.INSTANCE,
        FindCapeCommand.INSTANCE,
        AddCommand.INSTANCE,
        RemoveCommand.INSTANCE,
        ClearCommand.INSTANCE,
        ConfigCommand.INSTANCE,
        FastReportCommand.INSTANCE,
        DebugCommand.INSTANCE,
        RemapCommand.INSTANCE
    );

    public static final List<String> filterCompletions(List<String> args, Iterable<String> possibilities) {
        String typed = CollectionsKt.lastOrNull(args);
        if (typed == null) {
            return null;
        }

        List<String> result = new ArrayList<>();

        for (String possibility : possibilities) {
            if (StringsKt.startsWith(possibility, typed, true)) {
                result.add(possibility);
            }
        }

        return result;
    }

    public static final List<SubCommand> getVisibleCommands() {
        List<SubCommand> result = new ArrayList<>();

        for (SubCommand subCommand : subCommands) {
            if (subCommand.getName() != null && !subCommand.isHidden()) {
                result.add(subCommand);
            }
        }

        return result;
    }

    public static final void registerCommands(CommandHandler handler) {
        handler.registerCommand(LoamCommand.INSTANCE);

        for (SubCommand subCommand : subCommands) {
            if (subCommand.getShortcut() != null) {
                StringBuilder usage = new StringBuilder().append('/').append(subCommand.getShortcut());
                String arguments = subCommand.getUsage();
                arguments = arguments != null ? ' ' + arguments : null;
                if (arguments == null) {
                    arguments = "";
                }

                handler.registerCommand(new ShortcutCommand(subCommand, usage.append(arguments).toString()));
            }
        }
    }

    public static final List<SubCommand> getSubCommands() {
        return subCommands;
    }
}
