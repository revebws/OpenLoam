package wtf.loam.mod.command;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.path.PathsKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.Charsets;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.util.ChatBuilder;
import wtf.loam.mod.util.ClickableTextBuilder;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** /loam debug (hidden): tools for the developers. */
public final class DebugCommand extends SubCommand {
    public static final DebugCommand INSTANCE = new DebugCommand();

    private DebugCommand() {
        super("debug", null, '(' + CollectionsKt.joinToString(DebugActions.getActions().keySet(), "|", "", "", -1, "...", null) + ") <args>...", true, "");
    }

    /** Writes the config to a temporary file and prints a link to it. */
    public final CommandResult dumpConfig(List<String> args) {
        try {
            Path path = Files.createTempFile("loam", ".txt");
            PathsKt.writeText(path, LoamMod.INSTANCE.getConfig().toString(), Charsets.UTF_8);
            Utils.printChat(chat -> {
                ChatBuilder.textWithDefaults(chat, path.toAbsolutePath().toString(), null, (Function1<ClickableTextBuilder, Unit>)link -> {
                    link.setUnderlined(true);
                    link.openFile(path.toAbsolutePath().toString());
                    return Unit.INSTANCE;
                }, 2, null);
                return Unit.INSTANCE;
            });
            return CommandResult.OK;
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    @Override
    public CommandResult execute(List<String> args) {
        Function1<List<String>, CommandResult> action = DebugActions.getActions().get(CollectionsKt.firstOrNull(args));
        if (action == null) {
            return CommandResult.WRONG_USAGE;
        }

        return action.invoke(CollectionsKt.drop(args, 1));
    }

    @Override
    public List<String> getTabCompletions(List<String> args) {
        return args.size() == 1 ? Commands.filterCompletions(args, DebugActions.getActions().keySet()) : null;
    }
}
