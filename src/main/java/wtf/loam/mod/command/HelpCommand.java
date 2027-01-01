package wtf.loam.mod.command;

import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.util.BuildInfoLoader;
import wtf.loam.mod.util.ChatBuilder;
import wtf.loam.mod.util.ChatBuilders;
import wtf.loam.mod.util.Utils;

/** /loam help: lists the commands, a few per page. */
public final class HelpCommand extends SubCommand {
    public static final HelpCommand INSTANCE = new HelpCommand();

    private HelpCommand() {
        super("help", null, "<page?>", false, "Lists all Loam commands");
    }

    @Override
    public CommandResult execute(List<String> args) {
        String pageArgument = CollectionsKt.firstOrNull(args);
        int page = 1;
        if (pageArgument != null) {
            Integer number = StringsKt.toIntOrNull(pageArgument);
            if (number == null) {
                return CommandResult.WRONG_USAGE;
            }

            page = number;
        }

        this.showPage(page);
        return CommandResult.OK;
    }

    public final void showPage(int requestedPage) {
        List<SubCommand> commands = Commands.getVisibleCommands();
        int pageCount = (commands.size() + 6 - 1) / 6;
        int page = RangesKt.coerceIn(requestedPage, 1, pageCount);
        List<SubCommand> pageCommands = CollectionsKt.take(CollectionsKt.drop(commands, (page - 1) * 6), 6);
        IChatComponent message = ChatBuilders.buildChat(chat -> {
            INSTANCE.appendSeparator(chat);
            chat.accent(" Loam ", accent -> {
                accent.setBold(true);
                return Unit.INSTANCE;
            });
            ChatBuilder.textWithDefaults(chat, 'v' + BuildInfoLoader.getBuildInfo().getVersion() + ' ', EnumChatFormatting.GRAY, null, 4, null);
            INSTANCE.appendSeparator(chat);

            for (SubCommand subCommand : pageCommands) {
                chat.newLine();
                INSTANCE.appendCommand(chat, subCommand);
            }

            chat.newLine();
            INSTANCE.appendSeparator(chat);
            chat.space();
            INSTANCE.appendPageButton(chat, "<< Prev", page - 1, page > 1);
            ChatBuilder.textWithDefaults(chat, "  " + page + '/' + pageCount + "  ", EnumChatFormatting.GRAY, null, 4, null);
            INSTANCE.appendPageButton(chat, "Next >>", page + 1, page < pageCount);
            chat.space();
            INSTANCE.appendSeparator(chat);
            return Unit.INSTANCE;
        });
        GuiIngame ingameGUI = Utils.getMinecraft().ingameGUI;
        if (ingameGUI != null) {
            GuiNewChat chatGUI = ingameGUI.getChatGUI();
            if (chatGUI != null) {
                // fixed id: a new page replaces the previous one in the chat
                chatGUI.printChatMessageWithOptionalDeletion(message, 1280262477);
            }
        }
    }

    private final void appendSeparator(ChatBuilder chat) {
        chat.text("------------", EnumChatFormatting.DARK_GRAY, line -> {
            line.setStrikethrough(true);
            return Unit.INSTANCE;
        });
    }

    private final void appendCommand(ChatBuilder chat, SubCommand subCommand) {
        String command = "/loam " + subCommand.getName();
        String arguments = subCommand.getUsage();
        arguments = arguments != null ? ' ' + arguments : null;
        String usage = arguments != null ? arguments : "";
        chat.text(command, Utils.getAccentColor(), link -> {
            link.hover(hover -> {
                ChatBuilder.accentWithDefaults(hover, command, null, 2, null);
                ChatBuilder.textWithDefaults(hover, usage, EnumChatFormatting.GRAY, null, 4, null);
                hover.newLine();
                ChatBuilder.textWithDefaults(hover, subCommand.getDescription(), EnumChatFormatting.WHITE, null, 4, null);
                String shortcut = subCommand.getShortcut();
                if (shortcut != null) {
                    hover.newLine();
                    ChatBuilder.textWithDefaults(hover, "Shortcut: /" + shortcut, EnumChatFormatting.GRAY, null, 4, null);
                }

                hover.newLine();
                ChatBuilder.textWithDefaults(hover, "Click to type this command", EnumChatFormatting.YELLOW, null, 4, null);
                return Unit.INSTANCE;
            });
            link.suggestCommand(command + ' ');
            return Unit.INSTANCE;
        });
        ChatBuilder.textWithDefaults(chat, usage, EnumChatFormatting.GRAY, null, 4, null);
        ChatBuilder.textWithDefaults(chat, " - ", EnumChatFormatting.DARK_GRAY, null, 4, null);
        ChatBuilder.textWithDefaults(chat, subCommand.getDescription(), EnumChatFormatting.WHITE, null, 4, null);
    }

    private final void appendPageButton(ChatBuilder chat, String label, int page, boolean enabled) {
        if (!enabled) {
            ChatBuilder.textWithDefaults(chat, label, EnumChatFormatting.DARK_GRAY, null, 4, null);
        } else {
            chat.text(label, Utils.getAccentColor(), link -> {
                link.hover("Go to page " + page, EnumChatFormatting.GRAY);
                link.runCommand("/loam help " + page);
                return Unit.INSTANCE;
            });
        }
    }
}
