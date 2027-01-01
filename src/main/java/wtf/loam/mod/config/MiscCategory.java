package wtf.loam.mod.config;

import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KProperty;

/** Settings that fit in no other category. */
public final class MiscCategory extends Category {
    public static final MiscCategory INSTANCE = new MiscCategory();
    static final KProperty<Object>[] PROPERTIES = new KProperty[]{
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "muteLobbySounds", "getMuteLobbySounds()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "betterTab", "getBetterTab()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "hideHitboxForSelf", "getHideHitboxForSelf()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "showCapeOnNickSkin", "getShowCapeOnNickSkin()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "showDistanceShot", "getShowDistanceShot()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "muteOwnSteps", "getMuteOwnSteps()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "tradeIndicator", "getTradeIndicator()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "fixReplayAutoComplete", "getFixReplayAutoComplete()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "autoWhoInReplay", "getAutoWhoInReplay()Z", 0)),
        Reflection.mutableProperty1(new MutablePropertyReference1Impl(MiscCategory.class, "requestPopups", "getRequestPopups()Z", 0))
    };
    private static final OptionGroup lobbyGroup = Category.groupWithDefaults(INSTANCE, "Lobby", null, 2, null);
    private static final ToggleOption muteLobbySoundsOption = OptionGroup.toggleWithDefaults(
        lobbyGroup, "Mute Lobby Sounds", "Mutes portals, pets, gadgets, fireworks and other noisy sounds in lobbies", false, 4, null
    );
    private static final OptionGroup hudGroup = Category.groupWithDefaults(INSTANCE, "HUD", null, 2, null);
    private static final ToggleOption betterTabOption = OptionGroup.toggleWithDefaults(
        hudGroup, "Better Tab", "Hides the header and footer in the tab list", false, 4, null
    );
    private static final ToggleOption hideHitboxForSelfOption = OptionGroup.toggleWithDefaults(hudGroup, "Hide Own Hitbox", null, false, 6, null);
    private static final ToggleOption showCapeOnNickSkinOption = OptionGroup.toggleWithDefaults(hudGroup, "Show Cape While Nicked", null, false, 6, null);
    private static final OptionGroup combatGroup = Category.groupWithDefaults(INSTANCE, "Combat", null, 2, null);
    private static final ToggleOption showDistanceShotOption = OptionGroup.toggleWithDefaults(
        combatGroup, "Show Shot Distance", "Shows how far away a player was when your arrow hit them", false, 4, null
    );
    private static final ToggleOption muteOwnStepsOption = OptionGroup.toggleWithDefaults(combatGroup, "Mute Own Steps", null, false, 6, null);
    private static final ToggleOption tradeIndicatorOption = OptionGroup.toggleWithDefaults(
        combatGroup, "Trade Indicator", "Shows the health difference between you and the player you are fighting", false, 4, null
    );
    private static final OptionGroup replaysGroup = Category.groupWithDefaults(INSTANCE, "Replays", null, 2, null);
    private static final ToggleOption fixReplayAutoCompleteOption = OptionGroup.toggleWithDefaults(replaysGroup, "Fix Replay Autocomplete", null, false, 6, null);
    private static final ToggleOption autoWhoInReplayOption = OptionGroup.toggleWithDefaults(
        replaysGroup, "Auto Who in Replays", "Runs /who when a replay starts", false, 4, null
    );
    private static final OptionGroup requestsGroup = Category.groupWithDefaults(INSTANCE, "Requests", null, 2, null);
    private static final ToggleOption requestPopupsOption = OptionGroup.toggleWithDefaults(
        requestsGroup,
        "Request Popups",
        "Shows a popup for party invites, friend requests and duel requests. Accept or deny them with the request keybinds",
        false,
        4,
        null
    );

    private MiscCategory() {
        super("Misc", "Everything else", "dots-horizontal-circle-outline", "General");
    }

    public final boolean getMuteLobbySounds() {
        return muteLobbySoundsOption.getValue(this, PROPERTIES[0]);
    }

    public final void setMuteLobbySounds(boolean value) {
        muteLobbySoundsOption.setValue(this, PROPERTIES[0], value);
    }

    public final boolean getBetterTab() {
        return betterTabOption.getValue(this, PROPERTIES[1]);
    }

    public final void setBetterTab(boolean value) {
        betterTabOption.setValue(this, PROPERTIES[1], value);
    }

    public final boolean getHideHitboxForSelf() {
        return hideHitboxForSelfOption.getValue(this, PROPERTIES[2]);
    }

    public final void setHideHitboxForSelf(boolean value) {
        hideHitboxForSelfOption.setValue(this, PROPERTIES[2], value);
    }

    public final boolean getShowCapeOnNickSkin() {
        return showCapeOnNickSkinOption.getValue(this, PROPERTIES[3]);
    }

    public final void setShowCapeOnNickSkin(boolean value) {
        showCapeOnNickSkinOption.setValue(this, PROPERTIES[3], value);
    }

    public final boolean getShowDistanceShot() {
        return showDistanceShotOption.getValue(this, PROPERTIES[4]);
    }

    public final void setShowDistanceShot(boolean value) {
        showDistanceShotOption.setValue(this, PROPERTIES[4], value);
    }

    public final boolean getMuteOwnSteps() {
        return muteOwnStepsOption.getValue(this, PROPERTIES[5]);
    }

    public final void setMuteOwnSteps(boolean value) {
        muteOwnStepsOption.setValue(this, PROPERTIES[5], value);
    }

    public final boolean getTradeIndicator() {
        return tradeIndicatorOption.getValue(this, PROPERTIES[6]);
    }

    public final void setTradeIndicator(boolean value) {
        tradeIndicatorOption.setValue(this, PROPERTIES[6], value);
    }

    public final boolean getFixReplayAutoComplete() {
        return fixReplayAutoCompleteOption.getValue(this, PROPERTIES[7]);
    }

    public final void setFixReplayAutoComplete(boolean value) {
        fixReplayAutoCompleteOption.setValue(this, PROPERTIES[7], value);
    }

    public final boolean getAutoWhoInReplay() {
        return autoWhoInReplayOption.getValue(this, PROPERTIES[8]);
    }

    public final void setAutoWhoInReplay(boolean value) {
        autoWhoInReplayOption.setValue(this, PROPERTIES[8], value);
    }

    public final boolean getRequestPopups() {
        return requestPopupsOption.getValue(this, PROPERTIES[9]);
    }

    public final void setRequestPopups(boolean value) {
        requestPopupsOption.setValue(this, PROPERTIES[9], value);
    }
}
