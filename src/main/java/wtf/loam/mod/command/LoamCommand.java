package wtf.loam.mod.command;

import java.util.ArrayList;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.ArraysKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.BlockPos;
import wtf.loam.mod.util.KotlinCompat;

/** The /loam command: runs the {@link SubCommand} named by the first argument. */
final class LoamCommand extends CommandBase {
    public static final LoamCommand INSTANCE = new LoamCommand();

    private LoamCommand() {
    }

    @Override
    public String getCommandName() {
        return "loam";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/loam help";
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        try {
            List<SubCommand> subCommands = Commands.getSubCommands();
            SubCommand subCommand = null;
            for (SubCommand candidate : subCommands) {
                if (Intrinsics.areEqual(candidate.getName(), ArraysKt.firstOrNull(args))) {
                    subCommand = candidate;
                    break;
                }
            }

            if (subCommand == null) {
                HelpCommand.INSTANCE.showPage(1);
                return;
            }

            switch (subCommand.execute(ArraysKt.drop(args, 1))) {
                case OK:
                    return;
                case WRONG_USAGE:
                    StringBuilder usage = new StringBuilder();
                    usage.append("/loam " + subCommand.getName());
                    if (subCommand.getUsage() != null) {
                        usage.append(' ' + subCommand.getUsage());
                    }

                    throw new WrongUsageException(usage.toString());
                default:
                    throw new NoWhenBranchMatchedException();
            }
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            List<String> typed = ArraysKt.toList(args);
            List<SubCommand> subCommands = Commands.getSubCommands();
            List<String> names = new ArrayList<>();

            for (SubCommand subCommand : subCommands) {
                String name = !subCommand.isHidden() ? subCommand.getName() : null;
                if (name != null) {
                    names.add(name);
                }
            }

            return Commands.filterCompletions(typed, names);
        }

        List<SubCommand> subCommands = Commands.getSubCommands();
        SubCommand subCommand = null;
        for (SubCommand candidate : subCommands) {
            if (Intrinsics.areEqual(candidate.getName(), args[0])) {
                subCommand = candidate;
                break;
            }
        }

        return subCommand == null ? null : subCommand.getTabCompletions(ArraysKt.drop(args, 1));
    }
}
