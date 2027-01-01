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

/** /loam remap: gives the overlay the real name of a nicked player. */
public final class RemapCommand extends SubCommand {
    public static final RemapCommand INSTANCE = new RemapCommand();

    private RemapCommand() {
        super("remap", "lnick", "<player> <nick>", false, "Shows a nicked player's real stats in the overlay");
    }

    @Override
    public CommandResult execute(List<String> args) {
        if (args.size() != 2) {
            return CommandResult.WRONG_USAGE;
        }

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
                        LoamMod.INSTANCE.getPlayerRegistry().addUuidRemap(args.get(1), uuid);
                        Utils.printMessage("Set \"" + name + "\" -> \"" + args.get(1) + '"');
                    }
                } else {
                    Utils.printMessage("Error: " + error.getMessage());
                }
            });
        });
        return CommandResult.OK;
    }

    @Override
    public List<String> getTabCompletions(List<String> args) {
        return !args.isEmpty() ? null : Commands.filterCompletions(args, Utils.getTabPlayerNames());
    }
}
