package wtf.loam.mod.command;

import java.util.List;
import java.util.UUID;
import kotlin.Pair;
import kotlin.jvm.internal.Ref.ObjectRef;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.API;
import wtf.loam.mod.util.Utils;

/** /loam findcape (hidden): tells whether a player has an OptiFine cape. */
public final class FindCapeCommand extends SubCommand {
    public static final FindCapeCommand INSTANCE = new FindCapeCommand();

    private FindCapeCommand() {
        super("findcape", null, "<player>", true, "");
    }

    @Override
    public CommandResult execute(List<String> args) {
        if (args.size() != 1) {
            return CommandResult.WRONG_USAGE;
        }

        LoamMod.INSTANCE
            .getExecutorService()
            .submit(
                () -> {
                    ObjectRef<String> message = new ObjectRef<>();

                    try {
                        Pair<String, UUID> player = API.INSTANCE.fetchUuid(args.get(0));
                        if (player != null) {
                            String name = player.component1();
                            message.element = API.INSTANCE.hasOptifineCape(name)
                                ? "§b" + name + " §r§fhas an §r§dOptifine §r§fcape!"
                                : "§b" + name + " §r§flikely has no cape.";
                            return;
                        }

                        message.element = "§b\"" + args.get(0) + "\" §r§fdoes not exist!";
                    } catch (Throwable error) {
                        message.element = "Error: " + error.getMessage();
                        error.printStackTrace();
                        return;
                    } finally {
                        if (message.element != null) {
                            Utils.getMinecraft().addScheduledTask(() -> showResult(message));
                        }
                    }
                }
            );
        return CommandResult.OK;
    }

    private static final void showResult(ObjectRef<String> message) {
        Utils.printMessage(message.element);
    }
}
