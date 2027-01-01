package wtf.loam.mod.config;

/** The places where custom ranks are shown. */
public final class CustomRankSettings {
    private final boolean chat;
    private final boolean party;
    private final boolean guild;
    private final boolean friends;
    private final boolean messages;
    private final boolean tab;
    private final boolean menus;
    private final boolean holograms;
    private final boolean titles;

    public CustomRankSettings(
        boolean chat, boolean party, boolean guild, boolean friends, boolean messages, boolean tab, boolean menus, boolean holograms, boolean titles
    ) {
        this.chat = chat;
        this.party = party;
        this.guild = guild;
        this.friends = friends;
        this.messages = messages;
        this.tab = tab;
        this.menus = menus;
        this.holograms = holograms;
        this.titles = titles;
    }

    public final boolean isChat() {
        return this.chat;
    }

    public final boolean isParty() {
        return this.party;
    }

    public final boolean isGuild() {
        return this.guild;
    }

    public final boolean isFriends() {
        return this.friends;
    }

    public final boolean isMessages() {
        return this.messages;
    }

    public final boolean isTab() {
        return this.tab;
    }

    public final boolean isMenus() {
        return this.menus;
    }

    public final boolean isHolograms() {
        return this.holograms;
    }

    public final boolean isTitles() {
        return this.titles;
    }

    public final boolean component1() {
        return this.chat;
    }

    public final boolean component2() {
        return this.party;
    }

    public final boolean component3() {
        return this.guild;
    }

    public final boolean component4() {
        return this.friends;
    }

    public final boolean component5() {
        return this.messages;
    }

    public final boolean component6() {
        return this.tab;
    }

    public final boolean component7() {
        return this.menus;
    }

    public final boolean component8() {
        return this.holograms;
    }

    public final boolean component9() {
        return this.titles;
    }

    public final CustomRankSettings copy(
        boolean chat, boolean party, boolean guild, boolean friends, boolean messages, boolean tab, boolean menus, boolean holograms, boolean titles
    ) {
        return new CustomRankSettings(chat, party, guild, friends, messages, tab, menus, holograms, titles);
    }

    public static CustomRankSettings copyWithDefaults(
        CustomRankSettings customRankSettings,
        boolean chat,
        boolean party,
        boolean guild,
        boolean friends,
        boolean messages,
        boolean tab,
        boolean menus,
        boolean holograms,
        boolean titles,
        int mask,
        Object marker
    ) {
        if ((mask & 1) != 0) {
            chat = customRankSettings.chat;
        }

        if ((mask & 2) != 0) {
            party = customRankSettings.party;
        }

        if ((mask & 4) != 0) {
            guild = customRankSettings.guild;
        }

        if ((mask & 8) != 0) {
            friends = customRankSettings.friends;
        }

        if ((mask & 16) != 0) {
            messages = customRankSettings.messages;
        }

        if ((mask & 32) != 0) {
            tab = customRankSettings.tab;
        }

        if ((mask & 64) != 0) {
            menus = customRankSettings.menus;
        }

        if ((mask & 128) != 0) {
            holograms = customRankSettings.holograms;
        }

        if ((mask & 256) != 0) {
            titles = customRankSettings.titles;
        }

        return customRankSettings.copy(chat, party, guild, friends, messages, tab, menus, holograms, titles);
    }

    @Override
    public String toString() {
        return "CustomRankSettings(chat="
            + this.chat
            + ", party="
            + this.party
            + ", guild="
            + this.guild
            + ", friends="
            + this.friends
            + ", messages="
            + this.messages
            + ", tab="
            + this.tab
            + ", menus="
            + this.menus
            + ", holograms="
            + this.holograms
            + ", titles="
            + this.titles
            + ')';
    }

    @Override
    public int hashCode() {
        int hash = ((Boolean.hashCode(this.chat) * 31 + Boolean.hashCode(this.party)) * 31 + Boolean.hashCode(this.guild)) * 31 + Boolean.hashCode(this.friends);
        return ((((hash * 31 + Boolean.hashCode(this.messages)) * 31 + Boolean.hashCode(this.tab)) * 31 + Boolean.hashCode(this.menus)) * 31 + Boolean.hashCode(this.holograms)) * 31 + Boolean.hashCode(this.titles);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof CustomRankSettings)) {
            return false;
        }

        CustomRankSettings customRankSettings = (CustomRankSettings)other;
        return this.chat == customRankSettings.chat
            && this.party == customRankSettings.party
            && this.guild == customRankSettings.guild
            && this.friends == customRankSettings.friends
            && this.messages == customRankSettings.messages
            && this.tab == customRankSettings.tab
            && this.menus == customRankSettings.menus
            && this.holograms == customRankSettings.holograms
            && this.titles == customRankSettings.titles;
    }
}
