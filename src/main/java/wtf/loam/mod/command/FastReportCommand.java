package wtf.loam.mod.command;

import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.text.StringsKt;
import net.minecraft.util.EnumChatFormatting;
import wtf.loam.mod.util.Utils;

/** /loam fastreport: short form of the /wdr command of Hypixel. */
public final class FastReportCommand extends SubCommand {
    public static final FastReportCommand INSTANCE = new FastReportCommand();

    private FastReportCommand() {
        super("fastreport", "fr", "<player>", false, "Reports a player to Hypixel for cheating");
    }

    @Override
    public List<String> getTabCompletions(List<String> args) {
        return args.size() == 1 ? Commands.filterCompletions(args, Utils.getTabPlayerNames()) : null;
    }

    @Override
    public CommandResult execute(List<String> args) {
        String player = CollectionsKt.firstOrNull(args);
        if (player != null) {
            String name = StringsKt.trim(EnumChatFormatting.getTextWithoutFormattingCodes(player)).toString();
            if (name != null) {
                Utils.getMinecraft().thePlayer.sendChatMessage("/wdr " + name + " cheating");
                return CommandResult.OK;
            }
        }

        return CommandResult.WRONG_USAGE;
    }
}
