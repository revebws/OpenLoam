package wtf.loam.mod.command;

import java.util.List;
import kotlin.collections.CollectionsKt;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.util.Utils;

/** /loam remove: removes a player added to the overlay by hand. */
public final class RemoveCommand extends SubCommand {
    public static final RemoveCommand INSTANCE = new RemoveCommand();

    private RemoveCommand() {
        super("remove", "lremove", "<player>", false, "Removes an added player from the overlay");
    }

    @Override
    public CommandResult execute(List<String> args) {
        String name = CollectionsKt.singleOrNull(args);
        if (name == null) {
            return CommandResult.WRONG_USAGE;
        }

        PlayerData playerData = LoamMod.INSTANCE.getPlayerRegistry().removeManualPlayer(name);
        if (playerData == null) {
            Utils.printMessage("No player named \"" + name + '"');
        } else {
            Utils.printMessage("Removed " + playerData.getName());
        }

        return CommandResult.OK;
    }

    @Override
    public List<String> getTabCompletions(List<String> args) {
        return args.size() != 1 ? null : Commands.filterCompletions(args, LoamMod.INSTANCE.getPlayerRegistry().getManualPlayerNames());
    }
}
