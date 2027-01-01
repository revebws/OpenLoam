package wtf.loam.mod.command;

import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.ArraysKt;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.BlockPos;
import wtf.loam.mod.util.KotlinCompat;

/** A command of its own for a {@link SubCommand}, e.g. /ls for /loam stats. */
public final class ShortcutCommand extends CommandBase {
    final SubCommand subCommand;
    final String usage;

    ShortcutCommand(SubCommand subCommand, String usage) {
        this.subCommand = subCommand;
        this.usage = usage;
    }

    @Override
    public String getCommandName() {
        return this.subCommand.getShortcut();
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return this.usage;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        try {
            switch (this.subCommand.execute(ArraysKt.toList(args))) {
                case OK:
                    return;
                case WRONG_USAGE:
                    throw new WrongUsageException(this.getCommandUsage(sender));
                default:
                    throw new NoWhenBranchMatchedException();
            }
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        return this.subCommand.getTabCompletions(ArraysKt.toList(args));
    }
}
