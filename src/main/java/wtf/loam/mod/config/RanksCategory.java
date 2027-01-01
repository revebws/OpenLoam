package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;

/** Settings that control where custom ranks are shown. */
public final class RanksCategory extends Category {
    public static final RanksCategory INSTANCE = new RanksCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(RanksCategory.class, "chat", "getChat()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(RanksCategory.class, "party", "getParty()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(RanksCategory.class, "guild", "getGuild()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(RanksCategory.class, "friends", "getFriends()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(RanksCategory.class, "messages", "getMessages()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(RanksCategory.class, "tab", "getTab()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(RanksCategory.class, "menus", "getMenus()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(RanksCategory.class, "holograms", "getHolograms()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(RanksCategory.class, "titles", "getTitles()Z", 0))
    };
    private static final OptionGroup showInGroup = Category.groupWithDefaults(INSTANCE, "Show In", null, 2, null);
    private static final ToggleOption chatOption = showInGroup.toggle("Show in Chat", "Public, team and lobby chat", true);
    private static final ToggleOption partyOption = showInGroup.toggle("Show in Party", "Party chat, invites and party lists", true);
    private static final ToggleOption guildOption = showInGroup.toggle("Show in Guild", "Guild and officer chat, guild lists and notifications", true);
    private static final ToggleOption friendsOption = showInGroup.toggle(
        "Show in Friends", "Friend lists, requests and join or leave notifications", true
    );
    private static final ToggleOption messagesOption = showInGroup.toggle("Show in Messages", "Private messages", true);
    private static final ToggleOption tabOption = showInGroup.toggle("Show in Tab", "The tab list and nametags", true);
    private static final ToggleOption menusOption = showInGroup.toggle(
        "Show in Menus", "Item names and lore in menus, like the friends and guild menus", true
    );
    private static final ToggleOption hologramsOption = showInGroup.toggle("Show in Holograms", "Floating text, like lobby leaderboards", true);
    private static final ToggleOption titlesOption = showInGroup.toggle("Show in Titles", "Titles, subtitles and the action bar", true);

    private RanksCategory() {
        super("Ranks", "Where custom ranks are shown", "crown", "General");
    }

    public final boolean getChat() {
        return chatOption.getValue(this, PROPERTIES[0]);
    }

    public final void setChat(boolean value) {
        chatOption.setValue(this, PROPERTIES[0], value);
    }

    public final boolean getParty() {
        return partyOption.getValue(this, PROPERTIES[1]);
    }

    public final void setParty(boolean value) {
        partyOption.setValue(this, PROPERTIES[1], value);
    }

    public final boolean getGuild() {
        return guildOption.getValue(this, PROPERTIES[2]);
    }

    public final void setGuild(boolean value) {
        guildOption.setValue(this, PROPERTIES[2], value);
    }

    public final boolean getFriends() {
        return friendsOption.getValue(this, PROPERTIES[3]);
    }

    public final void setFriends(boolean value) {
        friendsOption.setValue(this, PROPERTIES[3], value);
    }

    public final boolean getMessages() {
        return messagesOption.getValue(this, PROPERTIES[4]);
    }

    public final void setMessages(boolean value) {
        messagesOption.setValue(this, PROPERTIES[4], value);
    }

    public final boolean getTab() {
        return tabOption.getValue(this, PROPERTIES[5]);
    }

    public final void setTab(boolean value) {
        tabOption.setValue(this, PROPERTIES[5], value);
    }

    public final boolean getMenus() {
        return menusOption.getValue(this, PROPERTIES[6]);
    }

    public final void setMenus(boolean value) {
        menusOption.setValue(this, PROPERTIES[6], value);
    }

    public final boolean getHolograms() {
        return hologramsOption.getValue(this, PROPERTIES[7]);
    }

    public final void setHolograms(boolean value) {
        hologramsOption.setValue(this, PROPERTIES[7], value);
    }

    public final boolean getTitles() {
        return titlesOption.getValue(this, PROPERTIES[8]);
    }

    public final void setTitles(boolean value) {
        titlesOption.setValue(this, PROPERTIES[8], value);
    }
}
