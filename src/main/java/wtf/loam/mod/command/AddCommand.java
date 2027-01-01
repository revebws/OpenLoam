package wtf.loam.mod.command;

import java.util.List;
import java.util.UUID;
import kotlin.Pair;
import kotlin.ResultKt;
import net.minecraft.client.Minecraft;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.API;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** /loam add: adds a player to the overlay, even one who is not in the lobby. */
public final class AddCommand extends SubCommand {
    public static final AddCommand INSTANCE = new AddCommand();

    private AddCommand() {
        super("add", "ladd", "<player>", false, "Adds a player to the overlay");
    }

    @Override
    public CommandResult execute(List<String> args) {
        if (args.size() != 1) {
            return CommandResult.WRONG_USAGE;
        } else if (LoamMod.INSTANCE.getPlayerRegistry().hasManualPlayer(args.get(0))) {
            Utils.printMessage(args.get(0) + " is already added");
            return CommandResult.OK;
        } else {
            LoamMod.INSTANCE.getExecutorService().submit(() -> {
                // a Pair of name and UUID, null when unknown, or a kotlin.Result failure
                Object lookup;
                try {
                    lookup = API.INSTANCE.fetchUuid(args.get(0));
                } catch (Throwable error) {
                    lookup = ResultKt.createFailure(error);
                }

                Object result = lookup;
                Minecraft.getMinecraft().addScheduledTask(() -> {
                    Throwable error = KotlinCompat.exceptionOrNull(result);
                    if (error == null) {
                        Pair<String, UUID> player = (Pair<String, UUID>)result;
                        if (result == null) {
                            Utils.printMessage("Could not find a player with the name \"" + args.get(0) + '"');
                        } else {
                            String name = player.component1();
                            UUID uuid = player.component2();
                            if (LoamMod.INSTANCE.getPlayerRegistry().addManualPlayer(name, uuid)) {
                                Utils.printMessage("Added " + name);
                            } else {
                                Utils.printMessage(name + " is already added");
                            }
                        }
                    } else {
                        Utils.printMessage("Error: " + error.getMessage());
                    }
                });
            });
            return CommandResult.OK;
        }
    }

    @Override
    public List<String> getTabCompletions(List<String> args) {
        return args.size() != 1 ? null : Commands.filterCompletions(args, Utils.getTabPlayerNames());
    }
}
