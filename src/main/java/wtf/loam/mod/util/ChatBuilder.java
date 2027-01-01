package wtf.loam.mod.util;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent.Action;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

/** Builds a chat message from styled parts. */
@ChatDsl
public final class ChatBuilder {
    private final ChatComponentText message = new ChatComponentText("");
    private HoverEvent hoverEvent;

    public final void text(String text, EnumChatFormatting color, Function1<ClickableTextBuilder, Unit> style) {
        ChatComponentText component = new ChatComponentText(text);
        ClickableTextBuilder styleBuilder = new ClickableTextBuilder(color);
        style.invoke(styleBuilder);
        component.setChatStyle(styleBuilder.buildStyle());
        this.message.appendSibling(component);
    }

    public static void textWithDefaults(ChatBuilder chatBuilder, String text, EnumChatFormatting color, Function1 style, int mask, Object marker) {
        if ((mask & 2) != 0) {
            color = null;
        }

        if ((mask & 4) != 0) {
            style = receiver -> Unit.INSTANCE;
        }

        chatBuilder.text(text, color, style);
    }

    public final void primary(String text, Function1<ClickableTextBuilder, Unit> style) {
        this.text(text, Utils.getPrimaryColor(), style);
    }

    public static void primaryWithDefaults(ChatBuilder chatBuilder, String text, Function1 style, int mask, Object marker) {
        if ((mask & 2) != 0) {
            style = receiver -> Unit.INSTANCE;
        }

        chatBuilder.primary(text, style);
    }

    public final void accent(String text, Function1<ClickableTextBuilder, Unit> style) {
        this.text(text, Utils.getAccentColor(), style);
    }

    public static void accentWithDefaults(ChatBuilder chatBuilder, String text, Function1 style, int mask, Object marker) {
        if ((mask & 2) != 0) {
            style = receiver -> Unit.INSTANCE;
        }

        chatBuilder.accent(text, style);
    }

    public final void space() {
        textWithDefaults(this, " ", null, null, 6, null);
    }

    public final void newLine() {
        textWithDefaults(this, "\n", null, null, 6, null);
    }

    public final void append(IChatComponent component) {
        this.message.appendSibling(component);
    }

    public final void hover(Function1<ChatBuilder, Unit> block) {
        this.hoverEvent = new HoverEvent(Action.SHOW_TEXT, ChatBuilders.buildChat(block));
    }

    public final IChatComponent build() {
        if (this.hoverEvent != null) {
            HoverEvent hoverEvent = this.hoverEvent;

            for (IChatComponent part : this.message.getSiblings()) {
                if (part.getChatStyle().getChatHoverEvent() == null) {
                    part.getChatStyle().setChatHoverEvent(hoverEvent);
                }
            }
        }

        return this.message;
    }
}
