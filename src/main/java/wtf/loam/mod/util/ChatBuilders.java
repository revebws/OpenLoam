package wtf.loam.mod.util;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import net.minecraft.util.IChatComponent;

/** Entry point of the {@link ChatBuilder} DSL. */
public final class ChatBuilders {
    public static final IChatComponent buildChat(Function1<ChatBuilder, Unit> block) {
        ChatBuilder chatBuilder = new ChatBuilder();
        block.invoke(chatBuilder);
        return chatBuilder.build();
    }
}
