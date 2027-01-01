package wtf.loam.mod.command;

import java.util.List;

/**
 * A command typed after /loam. It can also have a shortcut, registered as a command of its own; hidden commands are left out of the
 * help and of the tab completion.
 */
public abstract class SubCommand {
    private final String name;
    private final String shortcut;
    private final String usage;
    private final boolean hidden;
    private final String description;

    SubCommand(String name, String shortcut, String usage, boolean hidden, String description) {
        this.name = name;
        this.shortcut = shortcut;
        this.usage = usage;
        this.hidden = hidden;
        this.description = description;
    }

    public final String getName() {
        return this.name;
    }

    public final String getShortcut() {
        return this.shortcut;
    }

    public final String getUsage() {
        return this.usage;
    }

    public final boolean isHidden() {
        return this.hidden;
    }

    public final String getDescription() {
        return this.description;
    }

    public abstract CommandResult execute(List<String> args);

    /** Possible values of the last argument, or null for none. */
    public List<String> getTabCompletions(List<String> args) {
        return null;
    }
}
