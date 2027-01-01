package wtf.loam.mod.config;

import java.util.List;
import java.util.Map;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.util.EnumChatFormatting;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.util.KotlinCompat;

/** Immutable snapshot of all options, read by the features. */
public final class LegacyConfig {
    private final String hypixelApiKey;
    private final byte overlayAlpha;
    private final Map<OverlayMode, OverlayModeSettings> overlays;
    private final List<String> customCubelifyApis;
    private final boolean autoBlockCheck;
    private final boolean legitScaffoldCheck;
    private final boolean noSlowCheck;
    private final boolean scaffoldCheck;
    private final boolean anticheatFlagPlaySound;
    private final String anticheatFlagSound;
    private final boolean useMiddleClickInBwGuis;
    private final boolean autoWho;
    private final boolean bedwarsHitboxes;
    private final boolean skywarsHitboxes;
    private final boolean missingTrapReminder;
    private final boolean bedDisconnectTimer;
    private final boolean partyGameStats;
    private final boolean bedwarsTeamStats;
    private final TeamStatsMode bedwarsTeamStatsMode;
    private final int bedwarsTeamStatsMinFkdr;
    private final int bedwarsTeamStatsMinWs;
    private final boolean requestPopups;
    private final boolean autoGG;
    private final String autoGGWinMessage;
    private final String autoGGLossMessage;
    private final int autoGGFirstDelay;
    private final String autoGGSecondMessage;
    private final int autoGGSecondDelay;
    private final boolean autoGGRandomCase;
    private final boolean minemenUtils;
    private final NotifierMode magicMilkTimerMode;
    private final String magicMilkTimerSound;
    private final NotifierMode jumpBoostReminderMode;
    private final String jumpBoostReminderSound;
    private final NotifierMode miningFatigueNotifierMode;
    private final String miningFatigueNotifierSound;
    private final boolean miningFatigueExpiry;
    private final NotifierMode outOfArrowsReminderMode;
    private final String outOfArrowsReminderSound;
    private final boolean removeParticles;
    private final boolean blockDropProtection;
    private final boolean showDistanceShot;
    private final boolean betterTab;
    private final boolean muteOwnSteps;
    private final boolean tradeIndicator;
    private final int nickKeyCode;
    private final int patKeyCode;
    private final int popupAcceptKeyCode;
    private final int popupDenyKeyCode;
    private final boolean mdiIconRendering;
    private final boolean duelsPerformance;
    private final EnumChatFormatting primaryColor;
    private final EnumChatFormatting accentColor;
    private final boolean showTimers;
    private final boolean compactTimers;
    private final boolean hideHitboxForSelf;
    private final boolean muteLobbySounds;
    private final boolean cleanChat;
    private final boolean fixReplayAutoComplete;
    private final boolean addAutoWhoInReplay;
    private final boolean showCapeOnNickSkin;
    private final boolean duelsChatStats;
    private final CustomRankSettings customRanks;

    LegacyConfig(
        String hypixelApiKey,
        byte overlayAlpha,
        Map<OverlayMode, OverlayModeSettings> overlays,
        List<String> customCubelifyApis,
        boolean autoBlockCheck,
        boolean legitScaffoldCheck,
        boolean noSlowCheck,
        boolean scaffoldCheck,
        boolean anticheatFlagPlaySound,
        String anticheatFlagSound,
        boolean useMiddleClickInBwGuis,
        boolean autoWho,
        boolean bedwarsHitboxes,
        boolean skywarsHitboxes,
        boolean missingTrapReminder,
        boolean bedDisconnectTimer,
        boolean partyGameStats,
        boolean bedwarsTeamStats,
        TeamStatsMode bedwarsTeamStatsMode,
        int bedwarsTeamStatsMinFkdr,
        int bedwarsTeamStatsMinWs,
        boolean requestPopups,
        boolean autoGG,
        String autoGGWinMessage,
        String autoGGLossMessage,
        int autoGGFirstDelay,
        String autoGGSecondMessage,
        int autoGGSecondDelay,
        boolean autoGGRandomCase,
        boolean minemenUtils,
        NotifierMode magicMilkTimerMode,
        String magicMilkTimerSound,
        NotifierMode jumpBoostReminderMode,
        String jumpBoostReminderSound,
        NotifierMode miningFatigueNotifierMode,
        String miningFatigueNotifierSound,
        boolean miningFatigueExpiry,
        NotifierMode outOfArrowsReminderMode,
        String outOfArrowsReminderSound,
        boolean removeParticles,
        boolean blockDropProtection,
        boolean showDistanceShot,
        boolean betterTab,
        boolean muteOwnSteps,
        boolean tradeIndicator,
        int nickKeyCode,
        int patKeyCode,
        int popupAcceptKeyCode,
        int popupDenyKeyCode,
        boolean mdiIconRendering,
        boolean duelsPerformance,
        EnumChatFormatting primaryColor,
        EnumChatFormatting accentColor,
        boolean showTimers,
        boolean compactTimers,
        boolean hideHitboxForSelf,
        boolean muteLobbySounds,
        boolean cleanChat,
        boolean fixReplayAutoComplete,
        boolean addAutoWhoInReplay,
        boolean showCapeOnNickSkin,
        boolean duelsChatStats,
        CustomRankSettings customRanks
    ) {
        this.hypixelApiKey = hypixelApiKey;
        this.overlayAlpha = overlayAlpha;
        this.overlays = overlays;
        this.customCubelifyApis = customCubelifyApis;
        this.autoBlockCheck = autoBlockCheck;
        this.legitScaffoldCheck = legitScaffoldCheck;
        this.noSlowCheck = noSlowCheck;
        this.scaffoldCheck = scaffoldCheck;
        this.anticheatFlagPlaySound = anticheatFlagPlaySound;
        this.anticheatFlagSound = anticheatFlagSound;
        this.useMiddleClickInBwGuis = useMiddleClickInBwGuis;
        this.autoWho = autoWho;
        this.bedwarsHitboxes = bedwarsHitboxes;
        this.skywarsHitboxes = skywarsHitboxes;
        this.missingTrapReminder = missingTrapReminder;
        this.bedDisconnectTimer = bedDisconnectTimer;
        this.partyGameStats = partyGameStats;
        this.bedwarsTeamStats = bedwarsTeamStats;
        this.bedwarsTeamStatsMode = bedwarsTeamStatsMode;
        this.bedwarsTeamStatsMinFkdr = bedwarsTeamStatsMinFkdr;
        this.bedwarsTeamStatsMinWs = bedwarsTeamStatsMinWs;
        this.requestPopups = requestPopups;
        this.autoGG = autoGG;
        this.autoGGWinMessage = autoGGWinMessage;
        this.autoGGLossMessage = autoGGLossMessage;
        this.autoGGFirstDelay = autoGGFirstDelay;
        this.autoGGSecondMessage = autoGGSecondMessage;
        this.autoGGSecondDelay = autoGGSecondDelay;
        this.autoGGRandomCase = autoGGRandomCase;
        this.minemenUtils = minemenUtils;
        this.magicMilkTimerMode = magicMilkTimerMode;
        this.magicMilkTimerSound = magicMilkTimerSound;
        this.jumpBoostReminderMode = jumpBoostReminderMode;
        this.jumpBoostReminderSound = jumpBoostReminderSound;
        this.miningFatigueNotifierMode = miningFatigueNotifierMode;
        this.miningFatigueNotifierSound = miningFatigueNotifierSound;
        this.miningFatigueExpiry = miningFatigueExpiry;
        this.outOfArrowsReminderMode = outOfArrowsReminderMode;
        this.outOfArrowsReminderSound = outOfArrowsReminderSound;
        this.removeParticles = removeParticles;
        this.blockDropProtection = blockDropProtection;
        this.showDistanceShot = showDistanceShot;
        this.betterTab = betterTab;
        this.muteOwnSteps = muteOwnSteps;
        this.tradeIndicator = tradeIndicator;
        this.nickKeyCode = nickKeyCode;
        this.patKeyCode = patKeyCode;
        this.popupAcceptKeyCode = popupAcceptKeyCode;
        this.popupDenyKeyCode = popupDenyKeyCode;
        this.mdiIconRendering = mdiIconRendering;
        this.duelsPerformance = duelsPerformance;
        this.primaryColor = primaryColor;
        this.accentColor = accentColor;
        this.showTimers = showTimers;
        this.compactTimers = compactTimers;
        this.hideHitboxForSelf = hideHitboxForSelf;
        this.muteLobbySounds = muteLobbySounds;
        this.cleanChat = cleanChat;
        this.fixReplayAutoComplete = fixReplayAutoComplete;
        this.addAutoWhoInReplay = addAutoWhoInReplay;
        this.showCapeOnNickSkin = showCapeOnNickSkin;
        this.duelsChatStats = duelsChatStats;
        this.customRanks = customRanks;
    }

    public final String getHypixelApiKey() {
        return this.hypixelApiKey;
    }

    public final byte getOverlayAlpha() {
        return this.overlayAlpha;
    }

    public final Map<OverlayMode, OverlayModeSettings> getOverlays() {
        return this.overlays;
    }

    public final List<String> getCustomCubelifyApis() {
        return this.customCubelifyApis;
    }

    public final boolean isAutoBlockCheck() {
        return this.autoBlockCheck;
    }

    public final boolean isLegitScaffoldCheck() {
        return this.legitScaffoldCheck;
    }

    public final boolean isNoSlowCheck() {
        return this.noSlowCheck;
    }

    public final boolean isScaffoldCheck() {
        return this.scaffoldCheck;
    }

    public final boolean isAnticheatFlagPlaySound() {
        return this.anticheatFlagPlaySound;
    }

    public final String getAnticheatFlagSound() {
        return this.anticheatFlagSound;
    }

    public final boolean isUseMiddleClickInBwGuis() {
        return this.useMiddleClickInBwGuis;
    }

    public final boolean isAutoWho() {
        return this.autoWho;
    }

    public final boolean isBedwarsHitboxes() {
        return this.bedwarsHitboxes;
    }

    public final boolean isSkywarsHitboxes() {
        return this.skywarsHitboxes;
    }

    public final boolean isMissingTrapReminder() {
        return this.missingTrapReminder;
    }

    public final boolean isBedDisconnectTimer() {
        return this.bedDisconnectTimer;
    }

    public final boolean isPartyGameStats() {
        return this.partyGameStats;
    }

    public final boolean isBedwarsTeamStats() {
        return this.bedwarsTeamStats;
    }

    public final TeamStatsMode getBedwarsTeamStatsMode() {
        return this.bedwarsTeamStatsMode;
    }

    public final int getBedwarsTeamStatsMinFkdr() {
        return this.bedwarsTeamStatsMinFkdr;
    }

    public final int getBedwarsTeamStatsMinWs() {
        return this.bedwarsTeamStatsMinWs;
    }

    public final boolean isRequestPopups() {
        return this.requestPopups;
    }

    public final boolean isAutoGG() {
        return this.autoGG;
    }

    public final String getAutoGGWinMessage() {
        return this.autoGGWinMessage;
    }

    public final String getAutoGGLossMessage() {
        return this.autoGGLossMessage;
    }

    public final int getAutoGGFirstDelay() {
        return this.autoGGFirstDelay;
    }

    public final String getAutoGGSecondMessage() {
        return this.autoGGSecondMessage;
    }

    public final int getAutoGGSecondDelay() {
        return this.autoGGSecondDelay;
    }

    public final boolean isAutoGGRandomCase() {
        return this.autoGGRandomCase;
    }

    public final boolean isMinemenUtils() {
        return this.minemenUtils;
    }

    public final NotifierMode getMagicMilkTimerMode() {
        return this.magicMilkTimerMode;
    }

    public final String getMagicMilkTimerSound() {
        return this.magicMilkTimerSound;
    }

    public final NotifierMode getJumpBoostReminderMode() {
        return this.jumpBoostReminderMode;
    }

    public final String getJumpBoostReminderSound() {
        return this.jumpBoostReminderSound;
    }

    public final NotifierMode getMiningFatigueNotifierMode() {
        return this.miningFatigueNotifierMode;
    }

    public final String getMiningFatigueNotifierSound() {
        return this.miningFatigueNotifierSound;
    }

    public final boolean isMiningFatigueExpiry() {
        return this.miningFatigueExpiry;
    }

    public final NotifierMode getOutOfArrowsReminderMode() {
        return this.outOfArrowsReminderMode;
    }

    public final String getOutOfArrowsReminderSound() {
        return this.outOfArrowsReminderSound;
    }

    public final boolean isRemoveParticles() {
        return this.removeParticles;
    }

    public final boolean isBlockDropProtection() {
        return this.blockDropProtection;
    }

    public final boolean isShowDistanceShot() {
        return this.showDistanceShot;
    }

    public final boolean isBetterTab() {
        return this.betterTab;
    }

    public final boolean isMuteOwnSteps() {
        return this.muteOwnSteps;
    }

    public final boolean isTradeIndicator() {
        return this.tradeIndicator;
    }

    public final int getNickKeyCode() {
        return this.nickKeyCode;
    }

    public final int getPatKeyCode() {
        return this.patKeyCode;
    }

    public final int getPopupAcceptKeyCode() {
        return this.popupAcceptKeyCode;
    }

    public final int getPopupDenyKeyCode() {
        return this.popupDenyKeyCode;
    }

    public final boolean isMdiIconRendering() {
        return this.mdiIconRendering;
    }

    public final boolean isDuelsPerformance() {
        return this.duelsPerformance;
    }

    public final EnumChatFormatting getPrimaryColor() {
        return this.primaryColor;
    }

    public final EnumChatFormatting getAccentColor() {
        return this.accentColor;
    }

    public final boolean isShowTimers() {
        return this.showTimers;
    }

    public final boolean isCompactTimers() {
        return this.compactTimers;
    }

    public final boolean isHideHitboxForSelf() {
        return this.hideHitboxForSelf;
    }

    public final boolean isMuteLobbySounds() {
        return this.muteLobbySounds;
    }

    public final boolean isCleanChat() {
        return this.cleanChat;
    }

    public final boolean isFixReplayAutoComplete() {
        return this.fixReplayAutoComplete;
    }

    public final boolean isAddAutoWhoInReplay() {
        return this.addAutoWhoInReplay;
    }

    public final boolean isShowCapeOnNickSkin() {
        return this.showCapeOnNickSkin;
    }

    public final boolean isDuelsChatStats() {
        return this.duelsChatStats;
    }

    public final CustomRankSettings getCustomRanks() {
        return this.customRanks;
    }

    public final String component1() {
        return this.hypixelApiKey;
    }

    public final byte component2() {
        return this.overlayAlpha;
    }

    public final Map<OverlayMode, OverlayModeSettings> component3() {
        return this.overlays;
    }

    public final List<String> component4() {
        return this.customCubelifyApis;
    }

    public final boolean component5() {
        return this.autoBlockCheck;
    }

    public final boolean component6() {
        return this.legitScaffoldCheck;
    }

    public final boolean component7() {
        return this.noSlowCheck;
    }

    public final boolean component8() {
        return this.scaffoldCheck;
    }

    public final boolean component9() {
        return this.anticheatFlagPlaySound;
    }

    public final String component10() {
        return this.anticheatFlagSound;
    }

    public final boolean component11() {
        return this.useMiddleClickInBwGuis;
    }

    public final boolean component12() {
        return this.autoWho;
    }

    public final boolean component13() {
        return this.bedwarsHitboxes;
    }

    public final boolean component14() {
        return this.skywarsHitboxes;
    }

    public final boolean component15() {
        return this.missingTrapReminder;
    }

    public final boolean component16() {
        return this.bedDisconnectTimer;
    }

    public final boolean component17() {
        return this.partyGameStats;
    }

    public final boolean component18() {
        return this.bedwarsTeamStats;
    }

    public final TeamStatsMode component19() {
        return this.bedwarsTeamStatsMode;
    }

    public final int component20() {
        return this.bedwarsTeamStatsMinFkdr;
    }

    public final int component21() {
        return this.bedwarsTeamStatsMinWs;
    }

    public final boolean component22() {
        return this.requestPopups;
    }

    public final boolean component23() {
        return this.autoGG;
    }

    public final String component24() {
        return this.autoGGWinMessage;
    }

    public final String component25() {
        return this.autoGGLossMessage;
    }

    public final int component26() {
        return this.autoGGFirstDelay;
    }

    public final String component27() {
        return this.autoGGSecondMessage;
    }

    public final int component28() {
        return this.autoGGSecondDelay;
    }

    public final boolean component29() {
        return this.autoGGRandomCase;
    }

    public final boolean component30() {
        return this.minemenUtils;
    }

    public final NotifierMode component31() {
        return this.magicMilkTimerMode;
    }

    public final String component32() {
        return this.magicMilkTimerSound;
    }

    public final NotifierMode component33() {
        return this.jumpBoostReminderMode;
    }

    public final String component34() {
        return this.jumpBoostReminderSound;
    }

    public final NotifierMode component35() {
        return this.miningFatigueNotifierMode;
    }

    public final String component36() {
        return this.miningFatigueNotifierSound;
    }

    public final boolean component37() {
        return this.miningFatigueExpiry;
    }

    public final NotifierMode component38() {
        return this.outOfArrowsReminderMode;
    }

    public final String component39() {
        return this.outOfArrowsReminderSound;
    }

    public final boolean component40() {
        return this.removeParticles;
    }

    public final boolean component41() {
        return this.blockDropProtection;
    }

    public final boolean component42() {
        return this.showDistanceShot;
    }

    public final boolean component43() {
        return this.betterTab;
    }

    public final boolean component44() {
        return this.muteOwnSteps;
    }

    public final boolean component45() {
        return this.tradeIndicator;
    }

    public final int component46() {
        return this.nickKeyCode;
    }

    public final int component47() {
        return this.patKeyCode;
    }

    public final int component48() {
        return this.popupAcceptKeyCode;
    }

    public final int component49() {
        return this.popupDenyKeyCode;
    }

    public final boolean component50() {
        return this.mdiIconRendering;
    }

    public final boolean component51() {
        return this.duelsPerformance;
    }

    public final EnumChatFormatting component52() {
        return this.primaryColor;
    }

    public final EnumChatFormatting component53() {
        return this.accentColor;
    }

    public final boolean component54() {
        return this.showTimers;
    }

    public final boolean component55() {
        return this.compactTimers;
    }

    public final boolean component56() {
        return this.hideHitboxForSelf;
    }

    public final boolean component57() {
        return this.muteLobbySounds;
    }

    public final boolean component58() {
        return this.cleanChat;
    }

    public final boolean component59() {
        return this.fixReplayAutoComplete;
    }

    public final boolean component60() {
        return this.addAutoWhoInReplay;
    }

    public final boolean component61() {
        return this.showCapeOnNickSkin;
    }

    public final boolean component62() {
        return this.duelsChatStats;
    }

    public final CustomRankSettings component63() {
        return this.customRanks;
    }

    public final LegacyConfig copy(
        String hypixelApiKey,
        byte overlayAlpha,
        Map<OverlayMode, OverlayModeSettings> overlays,
        List<String> customCubelifyApis,
        boolean autoBlockCheck,
        boolean legitScaffoldCheck,
        boolean noSlowCheck,
        boolean scaffoldCheck,
        boolean anticheatFlagPlaySound,
        String anticheatFlagSound,
        boolean useMiddleClickInBwGuis,
        boolean autoWho,
        boolean bedwarsHitboxes,
        boolean skywarsHitboxes,
        boolean missingTrapReminder,
        boolean bedDisconnectTimer,
        boolean partyGameStats,
        boolean bedwarsTeamStats,
        TeamStatsMode bedwarsTeamStatsMode,
        int bedwarsTeamStatsMinFkdr,
        int bedwarsTeamStatsMinWs,
        boolean requestPopups,
        boolean autoGG,
        String autoGGWinMessage,
        String autoGGLossMessage,
        int autoGGFirstDelay,
        String autoGGSecondMessage,
        int autoGGSecondDelay,
        boolean autoGGRandomCase,
        boolean minemenUtils,
        NotifierMode magicMilkTimerMode,
        String magicMilkTimerSound,
        NotifierMode jumpBoostReminderMode,
        String jumpBoostReminderSound,
        NotifierMode miningFatigueNotifierMode,
        String miningFatigueNotifierSound,
        boolean miningFatigueExpiry,
        NotifierMode outOfArrowsReminderMode,
        String outOfArrowsReminderSound,
        boolean removeParticles,
        boolean blockDropProtection,
        boolean showDistanceShot,
        boolean betterTab,
        boolean muteOwnSteps,
        boolean tradeIndicator,
        int nickKeyCode,
        int patKeyCode,
        int popupAcceptKeyCode,
        int popupDenyKeyCode,
        boolean mdiIconRendering,
        boolean duelsPerformance,
        EnumChatFormatting primaryColor,
        EnumChatFormatting accentColor,
        boolean showTimers,
        boolean compactTimers,
        boolean hideHitboxForSelf,
        boolean muteLobbySounds,
        boolean cleanChat,
        boolean fixReplayAutoComplete,
        boolean addAutoWhoInReplay,
        boolean showCapeOnNickSkin,
        boolean duelsChatStats,
        CustomRankSettings customRanks
    ) {
        return new LegacyConfig(
            hypixelApiKey,
            overlayAlpha,
            overlays,
            customCubelifyApis,
            autoBlockCheck,
            legitScaffoldCheck,
            noSlowCheck,
            scaffoldCheck,
            anticheatFlagPlaySound,
            anticheatFlagSound,
            useMiddleClickInBwGuis,
            autoWho,
            bedwarsHitboxes,
            skywarsHitboxes,
            missingTrapReminder,
            bedDisconnectTimer,
            partyGameStats,
            bedwarsTeamStats,
            bedwarsTeamStatsMode,
            bedwarsTeamStatsMinFkdr,
            bedwarsTeamStatsMinWs,
            requestPopups,
            autoGG,
            autoGGWinMessage,
            autoGGLossMessage,
            autoGGFirstDelay,
            autoGGSecondMessage,
            autoGGSecondDelay,
            autoGGRandomCase,
            minemenUtils,
            magicMilkTimerMode,
            magicMilkTimerSound,
            jumpBoostReminderMode,
            jumpBoostReminderSound,
            miningFatigueNotifierMode,
            miningFatigueNotifierSound,
            miningFatigueExpiry,
            outOfArrowsReminderMode,
            outOfArrowsReminderSound,
            removeParticles,
            blockDropProtection,
            showDistanceShot,
            betterTab,
            muteOwnSteps,
            tradeIndicator,
            nickKeyCode,
            patKeyCode,
            popupAcceptKeyCode,
            popupDenyKeyCode,
            mdiIconRendering,
            duelsPerformance,
            primaryColor,
            accentColor,
            showTimers,
            compactTimers,
            hideHitboxForSelf,
            muteLobbySounds,
            cleanChat,
            fixReplayAutoComplete,
            addAutoWhoInReplay,
            showCapeOnNickSkin,
            duelsChatStats,
            customRanks
        );
    }

    public static LegacyConfig copyWithDefaults(
        LegacyConfig legacyConfig,
        String hypixelApiKey,
        byte overlayAlpha,
        Map<OverlayMode, OverlayModeSettings> overlays,
        List<String> customCubelifyApis,
        boolean autoBlockCheck,
        boolean legitScaffoldCheck,
        boolean noSlowCheck,
        boolean scaffoldCheck,
        boolean anticheatFlagPlaySound,
        String anticheatFlagSound,
        boolean useMiddleClickInBwGuis,
        boolean autoWho,
        boolean bedwarsHitboxes,
        boolean skywarsHitboxes,
        boolean missingTrapReminder,
        boolean bedDisconnectTimer,
        boolean partyGameStats,
        boolean bedwarsTeamStats,
        TeamStatsMode bedwarsTeamStatsMode,
        int bedwarsTeamStatsMinFkdr,
        int bedwarsTeamStatsMinWs,
        boolean requestPopups,
        boolean autoGG,
        String autoGGWinMessage,
        String autoGGLossMessage,
        int autoGGFirstDelay,
        String autoGGSecondMessage,
        int autoGGSecondDelay,
        boolean autoGGRandomCase,
        boolean minemenUtils,
        NotifierMode magicMilkTimerMode,
        String magicMilkTimerSound,
        NotifierMode jumpBoostReminderMode,
        String jumpBoostReminderSound,
        NotifierMode miningFatigueNotifierMode,
        String miningFatigueNotifierSound,
        boolean miningFatigueExpiry,
        NotifierMode outOfArrowsReminderMode,
        String outOfArrowsReminderSound,
        boolean removeParticles,
        boolean blockDropProtection,
        boolean showDistanceShot,
        boolean betterTab,
        boolean muteOwnSteps,
        boolean tradeIndicator,
        int nickKeyCode,
        int patKeyCode,
        int popupAcceptKeyCode,
        int popupDenyKeyCode,
        boolean mdiIconRendering,
        boolean duelsPerformance,
        EnumChatFormatting primaryColor,
        EnumChatFormatting accentColor,
        boolean showTimers,
        boolean compactTimers,
        boolean hideHitboxForSelf,
        boolean muteLobbySounds,
        boolean cleanChat,
        boolean fixReplayAutoComplete,
        boolean addAutoWhoInReplay,
        boolean showCapeOnNickSkin,
        boolean duelsChatStats,
        CustomRankSettings customRanks,
        int lowMask,
        int highMask,
        Object marker
    ) {
        if ((lowMask & 0x1) != 0) {
            hypixelApiKey = legacyConfig.hypixelApiKey;
        }

        if ((lowMask & 0x2) != 0) {
            overlayAlpha = legacyConfig.overlayAlpha;
        }

        if ((lowMask & 0x4) != 0) {
            overlays = legacyConfig.overlays;
        }

        if ((lowMask & 0x8) != 0) {
            customCubelifyApis = legacyConfig.customCubelifyApis;
        }

        if ((lowMask & 0x10) != 0) {
            autoBlockCheck = legacyConfig.autoBlockCheck;
        }

        if ((lowMask & 0x20) != 0) {
            legitScaffoldCheck = legacyConfig.legitScaffoldCheck;
        }

        if ((lowMask & 0x40) != 0) {
            noSlowCheck = legacyConfig.noSlowCheck;
        }

        if ((lowMask & 0x80) != 0) {
            scaffoldCheck = legacyConfig.scaffoldCheck;
        }

        if ((lowMask & 0x100) != 0) {
            anticheatFlagPlaySound = legacyConfig.anticheatFlagPlaySound;
        }

        if ((lowMask & 0x200) != 0) {
            anticheatFlagSound = legacyConfig.anticheatFlagSound;
        }

        if ((lowMask & 0x400) != 0) {
            useMiddleClickInBwGuis = legacyConfig.useMiddleClickInBwGuis;
        }

        if ((lowMask & 0x800) != 0) {
            autoWho = legacyConfig.autoWho;
        }

        if ((lowMask & 0x1000) != 0) {
            bedwarsHitboxes = legacyConfig.bedwarsHitboxes;
        }

        if ((lowMask & 0x2000) != 0) {
            skywarsHitboxes = legacyConfig.skywarsHitboxes;
        }

        if ((lowMask & 0x4000) != 0) {
            missingTrapReminder = legacyConfig.missingTrapReminder;
        }

        if ((lowMask & 0x8000) != 0) {
            bedDisconnectTimer = legacyConfig.bedDisconnectTimer;
        }

        if ((lowMask & 0x10000) != 0) {
            partyGameStats = legacyConfig.partyGameStats;
        }

        if ((lowMask & 0x20000) != 0) {
            bedwarsTeamStats = legacyConfig.bedwarsTeamStats;
        }

        if ((lowMask & 0x40000) != 0) {
            bedwarsTeamStatsMode = legacyConfig.bedwarsTeamStatsMode;
        }

        if ((lowMask & 0x80000) != 0) {
            bedwarsTeamStatsMinFkdr = legacyConfig.bedwarsTeamStatsMinFkdr;
        }

        if ((lowMask & 0x100000) != 0) {
            bedwarsTeamStatsMinWs = legacyConfig.bedwarsTeamStatsMinWs;
        }

        if ((lowMask & 0x200000) != 0) {
            requestPopups = legacyConfig.requestPopups;
        }

        if ((lowMask & 0x400000) != 0) {
            autoGG = legacyConfig.autoGG;
        }

        if ((lowMask & 0x800000) != 0) {
            autoGGWinMessage = legacyConfig.autoGGWinMessage;
        }

        if ((lowMask & 0x1000000) != 0) {
            autoGGLossMessage = legacyConfig.autoGGLossMessage;
        }

        if ((lowMask & 0x2000000) != 0) {
            autoGGFirstDelay = legacyConfig.autoGGFirstDelay;
        }

        if ((lowMask & 0x4000000) != 0) {
            autoGGSecondMessage = legacyConfig.autoGGSecondMessage;
        }

        if ((lowMask & 0x8000000) != 0) {
            autoGGSecondDelay = legacyConfig.autoGGSecondDelay;
        }

        if ((lowMask & 0x10000000) != 0) {
            autoGGRandomCase = legacyConfig.autoGGRandomCase;
        }

        if ((lowMask & 0x20000000) != 0) {
            minemenUtils = legacyConfig.minemenUtils;
        }

        if ((lowMask & 0x40000000) != 0) {
            magicMilkTimerMode = legacyConfig.magicMilkTimerMode;
        }

        if ((lowMask & 0x80000000) != 0) {
            magicMilkTimerSound = legacyConfig.magicMilkTimerSound;
        }

        if ((highMask & 0x1) != 0) {
            jumpBoostReminderMode = legacyConfig.jumpBoostReminderMode;
        }

        if ((highMask & 0x2) != 0) {
            jumpBoostReminderSound = legacyConfig.jumpBoostReminderSound;
        }

        if ((highMask & 0x4) != 0) {
            miningFatigueNotifierMode = legacyConfig.miningFatigueNotifierMode;
        }

        if ((highMask & 0x8) != 0) {
            miningFatigueNotifierSound = legacyConfig.miningFatigueNotifierSound;
        }

        if ((highMask & 0x10) != 0) {
            miningFatigueExpiry = legacyConfig.miningFatigueExpiry;
        }

        if ((highMask & 0x20) != 0) {
            outOfArrowsReminderMode = legacyConfig.outOfArrowsReminderMode;
        }

        if ((highMask & 0x40) != 0) {
            outOfArrowsReminderSound = legacyConfig.outOfArrowsReminderSound;
        }

        if ((highMask & 0x80) != 0) {
            removeParticles = legacyConfig.removeParticles;
        }

        if ((highMask & 0x100) != 0) {
            blockDropProtection = legacyConfig.blockDropProtection;
        }

        if ((highMask & 0x200) != 0) {
            showDistanceShot = legacyConfig.showDistanceShot;
        }

        if ((highMask & 0x400) != 0) {
            betterTab = legacyConfig.betterTab;
        }

        if ((highMask & 0x800) != 0) {
            muteOwnSteps = legacyConfig.muteOwnSteps;
        }

        if ((highMask & 0x1000) != 0) {
            tradeIndicator = legacyConfig.tradeIndicator;
        }

        if ((highMask & 0x2000) != 0) {
            nickKeyCode = legacyConfig.nickKeyCode;
        }

        if ((highMask & 0x4000) != 0) {
            patKeyCode = legacyConfig.patKeyCode;
        }

        if ((highMask & 0x8000) != 0) {
            popupAcceptKeyCode = legacyConfig.popupAcceptKeyCode;
        }

        if ((highMask & 0x10000) != 0) {
            popupDenyKeyCode = legacyConfig.popupDenyKeyCode;
        }

        if ((highMask & 0x20000) != 0) {
            mdiIconRendering = legacyConfig.mdiIconRendering;
        }

        if ((highMask & 0x40000) != 0) {
            duelsPerformance = legacyConfig.duelsPerformance;
        }

        if ((highMask & 0x80000) != 0) {
            primaryColor = legacyConfig.primaryColor;
        }

        if ((highMask & 0x100000) != 0) {
            accentColor = legacyConfig.accentColor;
        }

        if ((highMask & 0x200000) != 0) {
            showTimers = legacyConfig.showTimers;
        }

        if ((highMask & 0x400000) != 0) {
            compactTimers = legacyConfig.compactTimers;
        }

        if ((highMask & 0x800000) != 0) {
            hideHitboxForSelf = legacyConfig.hideHitboxForSelf;
        }

        if ((highMask & 0x1000000) != 0) {
            muteLobbySounds = legacyConfig.muteLobbySounds;
        }

        if ((highMask & 0x2000000) != 0) {
            cleanChat = legacyConfig.cleanChat;
        }

        if ((highMask & 0x4000000) != 0) {
            fixReplayAutoComplete = legacyConfig.fixReplayAutoComplete;
        }

        if ((highMask & 0x8000000) != 0) {
            addAutoWhoInReplay = legacyConfig.addAutoWhoInReplay;
        }

        if ((highMask & 0x10000000) != 0) {
            showCapeOnNickSkin = legacyConfig.showCapeOnNickSkin;
        }

        if ((highMask & 0x20000000) != 0) {
            duelsChatStats = legacyConfig.duelsChatStats;
        }

        if ((highMask & 0x40000000) != 0) {
            customRanks = legacyConfig.customRanks;
        }

        return legacyConfig.copy(
            hypixelApiKey,
            overlayAlpha,
            overlays,
            customCubelifyApis,
            autoBlockCheck,
            legitScaffoldCheck,
            noSlowCheck,
            scaffoldCheck,
            anticheatFlagPlaySound,
            anticheatFlagSound,
            useMiddleClickInBwGuis,
            autoWho,
            bedwarsHitboxes,
            skywarsHitboxes,
            missingTrapReminder,
            bedDisconnectTimer,
            partyGameStats,
            bedwarsTeamStats,
            bedwarsTeamStatsMode,
            bedwarsTeamStatsMinFkdr,
            bedwarsTeamStatsMinWs,
            requestPopups,
            autoGG,
            autoGGWinMessage,
            autoGGLossMessage,
            autoGGFirstDelay,
            autoGGSecondMessage,
            autoGGSecondDelay,
            autoGGRandomCase,
            minemenUtils,
            magicMilkTimerMode,
            magicMilkTimerSound,
            jumpBoostReminderMode,
            jumpBoostReminderSound,
            miningFatigueNotifierMode,
            miningFatigueNotifierSound,
            miningFatigueExpiry,
            outOfArrowsReminderMode,
            outOfArrowsReminderSound,
            removeParticles,
            blockDropProtection,
            showDistanceShot,
            betterTab,
            muteOwnSteps,
            tradeIndicator,
            nickKeyCode,
            patKeyCode,
            popupAcceptKeyCode,
            popupDenyKeyCode,
            mdiIconRendering,
            duelsPerformance,
            primaryColor,
            accentColor,
            showTimers,
            compactTimers,
            hideHitboxForSelf,
            muteLobbySounds,
            cleanChat,
            fixReplayAutoComplete,
            addAutoWhoInReplay,
            showCapeOnNickSkin,
            duelsChatStats,
            customRanks
        );
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("Config(hypixelApiKey=")
            .append(this.hypixelApiKey)
            .append(", overlayAlpha=")
            .append(KotlinCompat.ubyteToString(this.overlayAlpha))
            .append(", overlays=")
            .append(this.overlays)
            .append(", customCubelifyApis=")
            .append(this.customCubelifyApis)
            .append(", autoBlockCheck=")
            .append(this.autoBlockCheck)
            .append(", legitScaffoldCheck=")
            .append(this.legitScaffoldCheck)
            .append(", noSlowCheck=")
            .append(this.noSlowCheck)
            .append(", scaffoldCheck=")
            .append(this.scaffoldCheck)
            .append(", anticheatFlagPlaySound=")
            .append(this.anticheatFlagPlaySound)
            .append(", anticheatFlagSound=")
            .append(this.anticheatFlagSound)
            .append(", useMiddleClickInBwGuis=")
            .append(this.useMiddleClickInBwGuis)
            .append(", autoWho=");
        builder.append(this.autoWho)
            .append(", bedwarsHitboxes=")
            .append(this.bedwarsHitboxes)
            .append(", skywarsHitboxes=")
            .append(this.skywarsHitboxes)
            .append(", missingTrapReminder=")
            .append(this.missingTrapReminder)
            .append(", bedDisconnectTimer=")
            .append(this.bedDisconnectTimer)
            .append(", partyGameStats=")
            .append(this.partyGameStats)
            .append(", bedwarsTeamStats=")
            .append(this.bedwarsTeamStats)
            .append(", bedwarsTeamStatsMode=")
            .append(this.bedwarsTeamStatsMode)
            .append(", bedwarsTeamStatsMinFkdr=")
            .append(this.bedwarsTeamStatsMinFkdr)
            .append(", bedwarsTeamStatsMinWs=")
            .append(this.bedwarsTeamStatsMinWs)
            .append(", requestPopups=")
            .append(this.requestPopups)
            .append(", autoGG=")
            .append(this.autoGG);
        builder.append(", autoGGWinMessage=")
            .append(this.autoGGWinMessage)
            .append(", autoGGLossMessage=")
            .append(this.autoGGLossMessage)
            .append(", autoGGFirstDelay=")
            .append(this.autoGGFirstDelay)
            .append(", autoGGSecondMessage=")
            .append(this.autoGGSecondMessage)
            .append(", autoGGSecondDelay=")
            .append(this.autoGGSecondDelay)
            .append(", autoGGRandomCase=")
            .append(this.autoGGRandomCase)
            .append(", minemenUtils=")
            .append(this.minemenUtils)
            .append(", magicMilkTimerMode=")
            .append(this.magicMilkTimerMode)
            .append(", magicMilkTimerSound=")
            .append(this.magicMilkTimerSound)
            .append(", jumpBoostReminderMode=")
            .append(this.jumpBoostReminderMode)
            .append(", jumpBoostReminderSound=")
            .append(this.jumpBoostReminderSound)
            .append(", miningFatigueNotifierMode=");
        builder.append(this.miningFatigueNotifierMode)
            .append(", miningFatigueNotifierSound=")
            .append(this.miningFatigueNotifierSound)
            .append(", miningFatigueExpiry=")
            .append(this.miningFatigueExpiry)
            .append(", outOfArrowsReminderMode=")
            .append(this.outOfArrowsReminderMode)
            .append(", outOfArrowsReminderSound=")
            .append(this.outOfArrowsReminderSound)
            .append(", removeParticles=")
            .append(this.removeParticles)
            .append(", blockDropProtection=")
            .append(this.blockDropProtection)
            .append(", showDistanceShot=")
            .append(this.showDistanceShot)
            .append(", betterTab=")
            .append(this.betterTab)
            .append(", muteOwnSteps=")
            .append(this.muteOwnSteps)
            .append(", tradeIndicator=")
            .append(this.tradeIndicator)
            .append(", nickKeyCode=")
            .append(this.nickKeyCode);
        builder.append(", patKeyCode=")
            .append(this.patKeyCode)
            .append(", popupAcceptKeyCode=")
            .append(this.popupAcceptKeyCode)
            .append(", popupDenyKeyCode=")
            .append(this.popupDenyKeyCode)
            .append(", mdiIconRendering=")
            .append(this.mdiIconRendering)
            .append(", duelsPerformance=")
            .append(this.duelsPerformance)
            .append(", primaryColor=")
            .append(this.primaryColor)
            .append(", accentColor=")
            .append(this.accentColor)
            .append(", showTimers=")
            .append(this.showTimers)
            .append(", compactTimers=")
            .append(this.compactTimers)
            .append(", hideHitboxForSelf=")
            .append(this.hideHitboxForSelf)
            .append(", muteLobbySounds=")
            .append(this.muteLobbySounds)
            .append(", cleanChat=");
        builder.append(this.cleanChat)
            .append(", fixReplayAutoComplete=")
            .append(this.fixReplayAutoComplete)
            .append(", addAutoWhoInReplay=")
            .append(this.addAutoWhoInReplay)
            .append(", showCapeOnNickSkin=")
            .append(this.showCapeOnNickSkin)
            .append(", duelsChatStats=")
            .append(this.duelsChatStats)
            .append(", customRanks=")
            .append(this.customRanks)
            .append(')');
        return builder.toString();
    }

    @Override
    public int hashCode() {
        int hash = ((this.hypixelApiKey.hashCode() * 31 + KotlinCompat.ubyteHashCode(this.overlayAlpha)) * 31 + this.overlays.hashCode()) * 31 + this.customCubelifyApis.hashCode();
        hash = (((hash * 31 + Boolean.hashCode(this.autoBlockCheck)) * 31 + Boolean.hashCode(this.legitScaffoldCheck)) * 31 + Boolean.hashCode(this.noSlowCheck)) * 31 + Boolean.hashCode(this.scaffoldCheck);
        hash = (((hash * 31 + Boolean.hashCode(this.anticheatFlagPlaySound)) * 31 + this.anticheatFlagSound.hashCode()) * 31 + Boolean.hashCode(this.useMiddleClickInBwGuis)) * 31 + Boolean.hashCode(this.autoWho);
        hash = (((hash * 31 + Boolean.hashCode(this.bedwarsHitboxes)) * 31 + Boolean.hashCode(this.skywarsHitboxes)) * 31 + Boolean.hashCode(this.missingTrapReminder)) * 31 + Boolean.hashCode(this.bedDisconnectTimer);
        hash = (((hash * 31 + Boolean.hashCode(this.partyGameStats)) * 31 + Boolean.hashCode(this.bedwarsTeamStats)) * 31 + this.bedwarsTeamStatsMode.hashCode()) * 31 + Integer.hashCode(this.bedwarsTeamStatsMinFkdr);
        hash = (((hash * 31 + Integer.hashCode(this.bedwarsTeamStatsMinWs)) * 31 + Boolean.hashCode(this.requestPopups)) * 31 + Boolean.hashCode(this.autoGG)) * 31 + this.autoGGWinMessage.hashCode();
        hash = (((hash * 31 + this.autoGGLossMessage.hashCode()) * 31 + Integer.hashCode(this.autoGGFirstDelay)) * 31 + this.autoGGSecondMessage.hashCode()) * 31 + Integer.hashCode(this.autoGGSecondDelay);
        hash = (((hash * 31 + Boolean.hashCode(this.autoGGRandomCase)) * 31 + Boolean.hashCode(this.minemenUtils)) * 31 + this.magicMilkTimerMode.hashCode()) * 31 + this.magicMilkTimerSound.hashCode();
        hash = (((hash * 31 + this.jumpBoostReminderMode.hashCode()) * 31 + this.jumpBoostReminderSound.hashCode()) * 31 + this.miningFatigueNotifierMode.hashCode()) * 31 + this.miningFatigueNotifierSound.hashCode();
        hash = (((hash * 31 + Boolean.hashCode(this.miningFatigueExpiry)) * 31 + this.outOfArrowsReminderMode.hashCode()) * 31 + this.outOfArrowsReminderSound.hashCode()) * 31 + Boolean.hashCode(this.removeParticles);
        hash = (((hash * 31 + Boolean.hashCode(this.blockDropProtection)) * 31 + Boolean.hashCode(this.showDistanceShot)) * 31 + Boolean.hashCode(this.betterTab)) * 31 + Boolean.hashCode(this.muteOwnSteps);
        hash = (((hash * 31 + Boolean.hashCode(this.tradeIndicator)) * 31 + Integer.hashCode(this.nickKeyCode)) * 31 + Integer.hashCode(this.patKeyCode)) * 31 + Integer.hashCode(this.popupAcceptKeyCode);
        hash = (((hash * 31 + Integer.hashCode(this.popupDenyKeyCode)) * 31 + Boolean.hashCode(this.mdiIconRendering)) * 31 + Boolean.hashCode(this.duelsPerformance)) * 31 + this.primaryColor.hashCode();
        hash = (((hash * 31 + this.accentColor.hashCode()) * 31 + Boolean.hashCode(this.showTimers)) * 31 + Boolean.hashCode(this.compactTimers)) * 31 + Boolean.hashCode(this.hideHitboxForSelf);
        hash = (((hash * 31 + Boolean.hashCode(this.muteLobbySounds)) * 31 + Boolean.hashCode(this.cleanChat)) * 31 + Boolean.hashCode(this.fixReplayAutoComplete)) * 31 + Boolean.hashCode(this.addAutoWhoInReplay);
        return ((hash * 31 + Boolean.hashCode(this.showCapeOnNickSkin)) * 31 + Boolean.hashCode(this.duelsChatStats)) * 31 + this.customRanks.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof LegacyConfig)) {
            return false;
        }

        LegacyConfig legacyConfig = (LegacyConfig)other;
        return Intrinsics.areEqual(this.hypixelApiKey, legacyConfig.hypixelApiKey)
            && this.overlayAlpha == legacyConfig.overlayAlpha
            && Intrinsics.areEqual(this.overlays, legacyConfig.overlays)
            && Intrinsics.areEqual(this.customCubelifyApis, legacyConfig.customCubelifyApis)
            && this.autoBlockCheck == legacyConfig.autoBlockCheck
            && this.legitScaffoldCheck == legacyConfig.legitScaffoldCheck
            && this.noSlowCheck == legacyConfig.noSlowCheck
            && this.scaffoldCheck == legacyConfig.scaffoldCheck
            && this.anticheatFlagPlaySound == legacyConfig.anticheatFlagPlaySound
            && Intrinsics.areEqual(this.anticheatFlagSound, legacyConfig.anticheatFlagSound)
            && this.useMiddleClickInBwGuis == legacyConfig.useMiddleClickInBwGuis
            && this.autoWho == legacyConfig.autoWho
            && this.bedwarsHitboxes == legacyConfig.bedwarsHitboxes
            && this.skywarsHitboxes == legacyConfig.skywarsHitboxes
            && this.missingTrapReminder == legacyConfig.missingTrapReminder
            && this.bedDisconnectTimer == legacyConfig.bedDisconnectTimer
            && this.partyGameStats == legacyConfig.partyGameStats
            && this.bedwarsTeamStats == legacyConfig.bedwarsTeamStats
            && this.bedwarsTeamStatsMode == legacyConfig.bedwarsTeamStatsMode
            && this.bedwarsTeamStatsMinFkdr == legacyConfig.bedwarsTeamStatsMinFkdr
            && this.bedwarsTeamStatsMinWs == legacyConfig.bedwarsTeamStatsMinWs
            && this.requestPopups == legacyConfig.requestPopups
            && this.autoGG == legacyConfig.autoGG
            && Intrinsics.areEqual(this.autoGGWinMessage, legacyConfig.autoGGWinMessage)
            && Intrinsics.areEqual(this.autoGGLossMessage, legacyConfig.autoGGLossMessage)
            && this.autoGGFirstDelay == legacyConfig.autoGGFirstDelay
            && Intrinsics.areEqual(this.autoGGSecondMessage, legacyConfig.autoGGSecondMessage)
            && this.autoGGSecondDelay == legacyConfig.autoGGSecondDelay
            && this.autoGGRandomCase == legacyConfig.autoGGRandomCase
            && this.minemenUtils == legacyConfig.minemenUtils
            && Intrinsics.areEqual(this.magicMilkTimerMode, legacyConfig.magicMilkTimerMode)
            && Intrinsics.areEqual(this.magicMilkTimerSound, legacyConfig.magicMilkTimerSound)
            && Intrinsics.areEqual(this.jumpBoostReminderMode, legacyConfig.jumpBoostReminderMode)
            && Intrinsics.areEqual(this.jumpBoostReminderSound, legacyConfig.jumpBoostReminderSound)
            && Intrinsics.areEqual(this.miningFatigueNotifierMode, legacyConfig.miningFatigueNotifierMode)
            && Intrinsics.areEqual(this.miningFatigueNotifierSound, legacyConfig.miningFatigueNotifierSound)
            && this.miningFatigueExpiry == legacyConfig.miningFatigueExpiry
            && Intrinsics.areEqual(this.outOfArrowsReminderMode, legacyConfig.outOfArrowsReminderMode)
            && Intrinsics.areEqual(this.outOfArrowsReminderSound, legacyConfig.outOfArrowsReminderSound)
            && this.removeParticles == legacyConfig.removeParticles
            && this.blockDropProtection == legacyConfig.blockDropProtection
            && this.showDistanceShot == legacyConfig.showDistanceShot
            && this.betterTab == legacyConfig.betterTab
            && this.muteOwnSteps == legacyConfig.muteOwnSteps
            && this.tradeIndicator == legacyConfig.tradeIndicator
            && this.nickKeyCode == legacyConfig.nickKeyCode
            && this.patKeyCode == legacyConfig.patKeyCode
            && this.popupAcceptKeyCode == legacyConfig.popupAcceptKeyCode
            && this.popupDenyKeyCode == legacyConfig.popupDenyKeyCode
            && this.mdiIconRendering == legacyConfig.mdiIconRendering
            && this.duelsPerformance == legacyConfig.duelsPerformance
            && this.primaryColor == legacyConfig.primaryColor
            && this.accentColor == legacyConfig.accentColor
            && this.showTimers == legacyConfig.showTimers
            && this.compactTimers == legacyConfig.compactTimers
            && this.hideHitboxForSelf == legacyConfig.hideHitboxForSelf
            && this.muteLobbySounds == legacyConfig.muteLobbySounds
            && this.cleanChat == legacyConfig.cleanChat
            && this.fixReplayAutoComplete == legacyConfig.fixReplayAutoComplete
            && this.addAutoWhoInReplay == legacyConfig.addAutoWhoInReplay
            && this.showCapeOnNickSkin == legacyConfig.showCapeOnNickSkin
            && this.duelsChatStats == legacyConfig.duelsChatStats
            && Intrinsics.areEqual(this.customRanks, legacyConfig.customRanks);
    }
}
