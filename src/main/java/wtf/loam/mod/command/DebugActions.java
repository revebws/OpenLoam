package wtf.loam.mod.command;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import kotlin.jvm.functions.Function1;

/** The actions of {@link DebugCommand} by name. */
public final class DebugActions {
    // the lambda reads INSTANCE lazily: DebugCommand and this class initialise each other
    private static final Map<String, Function1<List<String>, CommandResult>> actions = Collections.singletonMap(
        "dumpconfig", args -> DebugCommand.INSTANCE.dumpConfig(args)
    );

    public static Map<String, Function1<List<String>, CommandResult>> getActions() {
        return actions;
    }
}
