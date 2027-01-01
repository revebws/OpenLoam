package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.IntRange;
import kotlin.reflect.KProperty;
import net.minecraft.util.EnumChatFormatting;

/** Settings of the chat cleaner, Auto GG and the colors of the mod's messages. */
public final class ChatCategory extends Category {
    public static final ChatCategory INSTANCE = new ChatCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(ChatCategory.class, "cleanChat", "getCleanChat()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(ChatCategory.class, "autoGGEnabled", "getAutoGGEnabled()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(ChatCategory.class, "autoGGWinMessage", "getAutoGGWinMessage()Ljava/lang/String;", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(ChatCategory.class, "autoGGLossMessage", "getAutoGGLossMessage()Ljava/lang/String;", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(ChatCategory.class, "autoGGFirstDelay", "getAutoGGFirstDelay()I", 0)),
        Reflection.mutableProperty1(
            new MutablePropertyReference1Impl(ChatCategory.class, "autoGGSecondMessage", "getAutoGGSecondMessage()Ljava/lang/String;", 0)
        ),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(ChatCategory.class, "autoGGSecondDelay", "getAutoGGSecondDelay()I", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(ChatCategory.class, "autoGGRandomCase", "getAutoGGRandomCase()Z", 0)),
        Reflection.mutableProperty1(
            new MutablePropertyReference1Impl(ChatCategory.class, "primaryColor", "getPrimaryColor()Lnet/minecraft/util/EnumChatFormatting;", 0)
        ),
        Reflection.mutableProperty1(
            new MutablePropertyReference1Impl(ChatCategory.class, "accentColor", "getAccentColor()Lnet/minecraft/util/EnumChatFormatting;", 0)
        )
    };
    private static final OptionGroup generalGroup = Category.groupWithDefaults(INSTANCE, "General", null, 2, null);
    private static final ToggleOption cleanChatOption = OptionGroup.toggleWithDefaults(
        generalGroup, "Chat Cleaner", "Hides repetitive server messages", false, 4, null
    );
    private static final OptionGroup autoGGGroup = Category.groupWithDefaults(INSTANCE, "Auto GG", null, 2, null);
    private static final ToggleOption autoGGEnabledOption = OptionGroup.headerToggleWithDefaults(
        autoGGGroup, "Auto GG", "Sends the messages below when a game ends", false, 4, null
    );
    private static final StringOption autoGGWinMessageOption = OptionGroup.textWithDefaults(
        autoGGGroup, "Win Message", "Sent when you win. Separate options with ; to pick one at random", "gg", false, null, 24, null
    );
    private static final StringOption autoGGLossMessageOption = OptionGroup.textWithDefaults(
        autoGGGroup, "Loss Message", "Sent when you lose. Separate options with ; to pick one at random", "gg", false, null, 24, null
    );
    private static final SliderOption autoGGFirstDelayOption = autoGGGroup.slider(
        "Message Delay", "Milliseconds after the game ends before the win or loss message", 500, new IntRange(0, 5000), 50
    );
    private static final StringOption autoGGSecondMessageOption = OptionGroup.textWithDefaults(
        autoGGGroup, "Second Message", "Sent after either result, leave empty to skip it", null, false, null, 28, null
    );
    private static final SliderOption autoGGSecondDelayOption = autoGGGroup.slider(
        "Second Message Delay", "Milliseconds after the game ends before the second message", 1500, new IntRange(0, 5000), 50
    );
    private static final ToggleOption autoGGRandomCaseOption = OptionGroup.toggleWithDefaults(
        autoGGGroup, "Random Case", "Sends messages with random capitalization like gG or GG", false, 4, null
    );
    private static final OptionGroup colorsGroup = Category.groupWithDefaults(INSTANCE, "Colors", null, 2, null);
    private static final ChoiceOption<EnumChatFormatting> primaryColorOption = colorsGroup.choice(
        "Primary Color",
        "Main color of the mod's chat messages",
        EnumChatFormatting.WHITE,
        ConfigUtil.getChatColors(),
        ConfigUtil::getColorName,
        it -> it.name(),
        it -> ConfigUtil.getRgb(it)
    );
    private static final ChoiceOption<EnumChatFormatting> accentColorOption = colorsGroup.choice(
        "Accent Color",
        "Accent color of the mod's chat messages",
        EnumChatFormatting.GOLD,
        ConfigUtil.getChatColors(),
        ConfigUtil::getColorName,
        it -> it.name(),
        it -> ConfigUtil.getRgb(it)
    );

    private ChatCategory() {
        super("Chat", "Chat cleanup, Auto GG and message colors", "message-text", "General");
    }

    public final boolean getCleanChat() {
        return cleanChatOption.getValue(this, PROPERTIES[0]);
    }

    public final void setCleanChat(boolean value) {
        cleanChatOption.setValue(this, PROPERTIES[0], value);
    }

    public final boolean getAutoGGEnabled() {
        return autoGGEnabledOption.getValue(this, PROPERTIES[1]);
    }

    public final void setAutoGGEnabled(boolean value) {
        autoGGEnabledOption.setValue(this, PROPERTIES[1], value);
    }

    public final String getAutoGGWinMessage() {
        return autoGGWinMessageOption.getValue(this, PROPERTIES[2]);
    }

    public final void setAutoGGWinMessage(String value) {
        autoGGWinMessageOption.setValue(this, PROPERTIES[2], value);
    }

    public final String getAutoGGLossMessage() {
        return autoGGLossMessageOption.getValue(this, PROPERTIES[3]);
    }

    public final void setAutoGGLossMessage(String value) {
        autoGGLossMessageOption.setValue(this, PROPERTIES[3], value);
    }

    public final int getAutoGGFirstDelay() {
        return autoGGFirstDelayOption.getValue(this, PROPERTIES[4]);
    }

    public final void setAutoGGFirstDelay(int value) {
        autoGGFirstDelayOption.setValue(this, PROPERTIES[4], value);
    }

    public final String getAutoGGSecondMessage() {
        return autoGGSecondMessageOption.getValue(this, PROPERTIES[5]);
    }

    public final void setAutoGGSecondMessage(String value) {
        autoGGSecondMessageOption.setValue(this, PROPERTIES[5], value);
    }

    public final int getAutoGGSecondDelay() {
        return autoGGSecondDelayOption.getValue(this, PROPERTIES[6]);
    }

    public final void setAutoGGSecondDelay(int value) {
        autoGGSecondDelayOption.setValue(this, PROPERTIES[6], value);
    }

    public final boolean getAutoGGRandomCase() {
        return autoGGRandomCaseOption.getValue(this, PROPERTIES[7]);
    }

    public final void setAutoGGRandomCase(boolean value) {
        autoGGRandomCaseOption.setValue(this, PROPERTIES[7], value);
    }

    public final EnumChatFormatting getPrimaryColor() {
        return primaryColorOption.getValue(this, PROPERTIES[8]);
    }

    public final void setPrimaryColor(EnumChatFormatting value) {
        primaryColorOption.setValue(this, PROPERTIES[8], value);
    }

    public final EnumChatFormatting getAccentColor() {
        return accentColorOption.getValue(this, PROPERTIES[9]);
    }

    public final void setAccentColor(EnumChatFormatting value) {
        accentColorOption.setValue(this, PROPERTIES[9], value);
    }
}
