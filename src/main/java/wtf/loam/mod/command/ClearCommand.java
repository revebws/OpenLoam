package wtf.loam.mod.command;

import java.util.List;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.util.Utils;

/** /loam clear: removes all the players added to the overlay by hand. */
public final class ClearCommand extends SubCommand {
    public static final ClearCommand INSTANCE = new ClearCommand();

    private ClearCommand() {
        super("clear", "lclear", null, false, "Removes all added players from the overlay");
    }

    @Override
    public CommandResult execute(List<String> args) {
        int removed = LoamMod.INSTANCE.getPlayerRegistry().clearManualPlayers();
        if (removed == 0) {
            Utils.printMessage("No players to clear");
        } else {
            Utils.printMessage("Removed " + removed + " player" + (removed > 1 ? "s" : ""));
        }

        return CommandResult.OK;
    }
}
