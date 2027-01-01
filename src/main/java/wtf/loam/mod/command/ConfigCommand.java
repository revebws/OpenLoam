package wtf.loam.mod.command;

import java.util.List;
import wtf.loam.mod.LoamMod;

/** /loam config: opens the settings screen. */
public final class ConfigCommand extends SubCommand {
    public static final ConfigCommand INSTANCE = new ConfigCommand();

    private ConfigCommand() {
        super("config", "lconfig", null, false, "Opens the Loam settings");
    }

    @Override
    public CommandResult execute(List<String> args) {
        if (!args.isEmpty()) {
            return CommandResult.WRONG_USAGE;
        }

        LoamMod.INSTANCE.setConfigScreenRequested(true);
        return CommandResult.OK;
    }
}
