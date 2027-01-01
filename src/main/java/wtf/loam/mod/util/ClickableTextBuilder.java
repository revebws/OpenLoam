package wtf.loam.mod.util;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

/** Builds the style of a chat part: color, formatting, hover text and click action. */
@ChatDsl
public final class ClickableTextBuilder {
    private EnumChatFormatting color;
    private boolean bold;
    private boolean italic;
    private boolean underlined;
    private boolean strikethrough;
    private boolean obfuscated;
    private IChatComponent hoverText;
    private ClickEvent clickEvent;

    public ClickableTextBuilder(EnumChatFormatting color) {
        this.color = color;
    }

    public final EnumChatFormatting getColor() {
        return this.color;
    }

    public final void setColor(EnumChatFormatting color) {
        this.color = color;
    }

    public final boolean isBold() {
        return this.bold;
    }

    public final void setBold(boolean bold) {
        this.bold = bold;
    }

    public final boolean isItalic() {
        return this.italic;
    }

    public final void setItalic(boolean italic) {
        this.italic = italic;
    }

    public final boolean isUnderlined() {
        return this.underlined;
    }

    public final void setUnderlined(boolean underlined) {
        this.underlined = underlined;
    }

    public final boolean isStrikethrough() {
        return this.strikethrough;
    }

    public final void setStrikethrough(boolean strikethrough) {
        this.strikethrough = strikethrough;
    }

    public final boolean isObfuscated() {
        return this.obfuscated;
    }

    public final void setObfuscated(boolean obfuscated) {
        this.obfuscated = obfuscated;
    }

    public final void hover(String text, EnumChatFormatting color) {
        this.hoverText = ChatBuilders.buildChat(chat -> {
            ChatBuilder.textWithDefaults(chat, text, color, null, 4, null);
            return Unit.INSTANCE;
        });
    }

    public static void hoverWithDefaults(ClickableTextBuilder builder, String text, EnumChatFormatting color, int mask, Object marker) {
        if ((mask & 2) != 0) {
            color = null;
        }

        builder.hover(text, color);
    }

    public final void hover(Function1<ChatBuilder, Unit> block) {
        this.hoverText = ChatBuilders.buildChat(block);
    }

    public final void runCommand(String command) {
        this.clickEvent = new ClickEvent(Action.RUN_COMMAND, command);
    }

    public final void suggestCommand(String command) {
        this.clickEvent = new ClickEvent(Action.SUGGEST_COMMAND, command);
    }

    public final void openUrl(String url) {
        this.clickEvent = new ClickEvent(Action.OPEN_URL, url);
    }

    public final void openFile(String path) {
        this.clickEvent = new ClickEvent(Action.OPEN_FILE, path);
    }

    public final ChatStyle buildStyle() {
        ChatStyle chatStyle = new ChatStyle();
        chatStyle.setColor(this.color);
        if (this.bold) {
            chatStyle.setBold(true);
        }

        if (this.italic) {
            chatStyle.setItalic(true);
        }

        if (this.underlined) {
            chatStyle.setUnderlined(true);
        }

        if (this.strikethrough) {
            chatStyle.setStrikethrough(true);
        }

        if (this.obfuscated) {
            chatStyle.setObfuscated(true);
        }

        if (this.hoverText != null) {
            chatStyle.setChatHoverEvent(new HoverEvent(net.minecraft.event.HoverEvent.Action.SHOW_TEXT, this.hoverText));
        }

        if (this.clickEvent != null) {
            chatStyle.setChatClickEvent(this.clickEvent);
        }

        return chatStyle;
    }

    public ClickableTextBuilder() {
        this(null);
    }
}
