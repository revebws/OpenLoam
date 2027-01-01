package wtf.loam.mod.config;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import wtf.loam.mod.Loam;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ConfigSavedEvent;
import wtf.loam.mod.feature.overlay.CommonColumns;
import wtf.loam.mod.feature.overlay.OverlayColumn;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.rule.ParseContext;
import wtf.loam.mod.rule.RuleVisitor;
import wtf.loam.mod.util.KotlinCompat;

/** The config of the mod: lists all categories, loads and saves them, and builds the snapshot read by the features. */
public final class ConfigManager extends ConfigSpec {
    public static final ConfigManager INSTANCE = new ConfigManager();
    private static final List<Category> categories = CollectionsKt.listOf(
        ApiCategory.INSTANCE,
        OverlayCategory.INSTANCE,
        ChatCategory.INSTANCE,
        RanksCategory.INSTANCE,
        AntiCheatCategory.INSTANCE,
        BedwarsCategory.INSTANCE,
        DuelsCategory.INSTANCE,
        SkywarsCategory.INSTANCE,
        MinemenCategory.INSTANCE,
        MiscCategory.INSTANCE,
        TagsCategory.INSTANCE,
        KeybindsCategory.INSTANCE
    );

    private ConfigManager() {
        super(1, new File(ConfigUtil.getConfigDirectory(), "config.json"));
    }

    @Override
    public List<Category> getCategories() {
        return categories;
    }

    public final void loadConfig() {
        for (String id : this.findDuplicateIds()) {
            Loam.getLogger().warn("Duplicate config id: " + id);
        }

        ConfigLoadResult result = this.load();
        if (result instanceof ConfigUnreadable) {
            Loam.getLogger().error("Could not read " + this.getFile().getName() + ", using defaults", ((ConfigUnreadable)result).getCause());
        } else if (!Intrinsics.areEqual(result, ConfigLoaded.INSTANCE) && !Intrinsics.areEqual(result, ConfigMissing.INSTANCE)) {
            throw new NoWhenBranchMatchedException();
        }

        LoamMod.INSTANCE.setConfig(this.createLegacyConfig());
    }

    public final void saveConfig() {
        ConfigSaveResult result = this.save();
        if (result instanceof ConfigSaveFailed) {
            Loam.getLogger().error("Could not save " + this.getFile().getName(), ((ConfigSaveFailed)result).getCause());
        }

        LoamMod.INSTANCE.setConfig(this.createLegacyConfig());
        LoamMod.INSTANCE.getEventBus().post(new ConfigSavedEvent());
    }

    private final List<String> getCustomApis() {
        List<String> parts = StringsKt.split(TagsCategory.INSTANCE.getCustomApis(), new char[]{','}, false, 0);
        List<String> trimmed = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(parts, 10));

        for (String part : parts) {
            trimmed.add(StringsKt.trim(part).toString());
        }

        List<String> urls = new ArrayList<>();

        for (String url : trimmed) {
            if (url.length() > 0) {
                urls.add(url);
            }
        }

        return urls;
    }

    public final LegacyConfig createLegacyConfig() {
        String hypixelApiKey = ApiCategory.INSTANCE.getHypixelApiKey();
        byte overlayAlpha = (byte)OverlayCategory.INSTANCE.getBackgroundOpacity();
        Map<OverlayMode, OverlayModeGroup> groups = OverlayCategory.INSTANCE.getOverlayGroups();
        Map<OverlayMode, OverlayModeSettings> overlays = new LinkedHashMap<>(MapsKt.mapCapacity(groups.size()));

        for (Entry<OverlayMode, OverlayModeGroup> entry : groups.entrySet()) {
            OverlayMode mode = entry.getKey();
            OverlayModeGroup group = entry.getValue();
            OverlayModeSettings settings = INSTANCE.createOverlayModeSettings(mode, group);
            overlays.put(entry.getKey(), settings);
        }

        return new LegacyConfig(
            hypixelApiKey,
            overlayAlpha,
            overlays,
            this.getCustomApis(),
            AntiCheatCategory.INSTANCE.getAutoBlock(),
            AntiCheatCategory.INSTANCE.getLegitScaffold(),
            AntiCheatCategory.INSTANCE.getNoSlow(),
            AntiCheatCategory.INSTANCE.getScaffold(),
            AntiCheatCategory.INSTANCE.getPlaySound(),
            AntiCheatCategory.INSTANCE.getSound(),
            BedwarsCategory.INSTANCE.getMiddleClickInBedwarsGuis(),
            BedwarsCategory.INSTANCE.getAutoWho(),
            BedwarsCategory.INSTANCE.getBedwarsHitboxes(),
            SkywarsCategory.INSTANCE.getSkywarsHitboxes(),
            BedwarsCategory.INSTANCE.getMissingTrapReminder(),
            BedwarsCategory.INSTANCE.getBedDisconnectTimer(),
            BedwarsCategory.INSTANCE.getPartyGameStats(),
            BedwarsCategory.INSTANCE.getBedwarsTeamStats(),
            BedwarsCategory.INSTANCE.getBedwarsTeamStatsMode(),
            BedwarsCategory.INSTANCE.getBedwarsTeamStatsMinFkdr(),
            BedwarsCategory.INSTANCE.getBedwarsTeamStatsMinWs(),
            MiscCategory.INSTANCE.getRequestPopups(),
            ChatCategory.INSTANCE.getAutoGGEnabled(),
            ChatCategory.INSTANCE.getAutoGGWinMessage(),
            ChatCategory.INSTANCE.getAutoGGLossMessage(),
            ChatCategory.INSTANCE.getAutoGGFirstDelay(),
            ChatCategory.INSTANCE.getAutoGGSecondMessage(),
            ChatCategory.INSTANCE.getAutoGGSecondDelay(),
            ChatCategory.INSTANCE.getAutoGGRandomCase(),
            MinemenCategory.INSTANCE.getUtils(),
            BedwarsCategory.INSTANCE.getMagicMilkTimer().getMode(),
            BedwarsCategory.INSTANCE.getMagicMilkTimer().getSoundName().get(),
            BedwarsCategory.INSTANCE.getJumpBoostReminder().getMode(),
            BedwarsCategory.INSTANCE.getJumpBoostReminder().getSoundName().get(),
            BedwarsCategory.INSTANCE.getMiningFatigueNotifier().getMode(),
            BedwarsCategory.INSTANCE.getMiningFatigueNotifier().getSoundName().get(),
            BedwarsCategory.INSTANCE.getMiningFatigueExpiry(),
            BedwarsCategory.INSTANCE.getOutOfArrowsReminder().getMode(),
            BedwarsCategory.INSTANCE.getOutOfArrowsReminder().getSoundName().get(),
            BedwarsCategory.INSTANCE.getRemoveParticles(),
            BedwarsCategory.INSTANCE.getBlockDropProtection(),
            MiscCategory.INSTANCE.getShowDistanceShot(),
            MiscCategory.INSTANCE.getBetterTab(),
            MiscCategory.INSTANCE.getMuteOwnSteps(),
            MiscCategory.INSTANCE.getTradeIndicator(),
            KeybindsCategory.INSTANCE.getNick(),
            KeybindsCategory.INSTANCE.getPat(),
            KeybindsCategory.INSTANCE.getPopupAccept(),
            KeybindsCategory.INSTANCE.getPopupDeny(),
            TagsCategory.INSTANCE.getMdiIconRendering(),
            DuelsCategory.INSTANCE.getDuelsPerformance(),
            ChatCategory.INSTANCE.getPrimaryColor(),
            ChatCategory.INSTANCE.getAccentColor(),
            OverlayCategory.INSTANCE.getShowTimers(),
            OverlayCategory.INSTANCE.getCompactTimers(),
            MiscCategory.INSTANCE.getHideHitboxForSelf(),
            MiscCategory.INSTANCE.getMuteLobbySounds(),
            ChatCategory.INSTANCE.getCleanChat(),
            MiscCategory.INSTANCE.getFixReplayAutoComplete(),
            MiscCategory.INSTANCE.getAutoWhoInReplay(),
            MiscCategory.INSTANCE.getShowCapeOnNickSkin(),
            DuelsCategory.INSTANCE.getDuelsChatStats(),
            new CustomRankSettings(
                RanksCategory.INSTANCE.getChat(),
                RanksCategory.INSTANCE.getParty(),
                RanksCategory.INSTANCE.getGuild(),
                RanksCategory.INSTANCE.getFriends(),
                RanksCategory.INSTANCE.getMessages(),
                RanksCategory.INSTANCE.getTab(),
                RanksCategory.INSTANCE.getMenus(),
                RanksCategory.INSTANCE.getHolograms(),
                RanksCategory.INSTANCE.getTitles()
            )
        );
    }

    private final OverlayModeSettings createOverlayModeSettings(OverlayMode mode, OverlayModeGroup group) {
        Map<String, OverlayColumn> availableColumns = mode.getColumns();
        Iterable<String> chosenColumns = group.getColumns().get();
        List<String> selectedColumns = new ArrayList<>();

        for (String id : chosenColumns) {
            if (availableColumns.containsKey(id)) {
                selectedColumns.add(id);
            }
        }

        boolean enabled = group.getEnabled().get();
        boolean compactMode = group.getCompactMode().get();
        OverlayColumn compactModeColumn = MapsKt.getValue(availableColumns, group.getCompactStat().get());
        Iterable<HighlightRuleSpec> ruleSpecs = group.getHighlights().get();
        List<HighlightRuleSpec> enabledRules = new ArrayList<>();

        for (HighlightRuleSpec spec : ruleSpecs) {
            if (spec.isEnabled()) {
                enabledRules.add(spec);
            }
        }

        List<HighlightRule> highlightRules = new ArrayList<>();

        for (HighlightRuleSpec spec : enabledRules) {
            Object result;
            try {
                result = new HighlightRule(RuleVisitor.parseRule(spec.getRule(), new ParseContext(availableColumns)), spec.getColor());
            } catch (Throwable throwable) {
                result = ResultKt.createFailure(throwable);
            }

            Throwable cause = KotlinCompat.exceptionOrNull(result);
            if (cause != null) {
                Loam.getLogger().error("Failed to parse highlight rule: {}", new Object[]{spec.getRule(), cause});
            }

            HighlightRule highlightRule = (HighlightRule)(KotlinCompat.isFailure(result) ? null : result);
            if (highlightRule != null) {
                highlightRules.add(highlightRule);
            }
        }

        // no valid column selected: fall back to the defaults of the mode
        List<String> columnIds = selectedColumns.isEmpty() ? mode.getDefaultColumns() : selectedColumns;
        List<OverlayColumn> columns = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(columnIds, 10));

        for (String id : columnIds) {
            columns.add(MapsKt.getValue(availableColumns, id));
        }

        List<OverlayColumn> visibleColumns = new ArrayList<>();

        for (OverlayColumn column : columns) {
            // the icon tags come from the custom tag APIs, so the column is useless without one
            if (column != CommonColumns.INSTANCE.getIconTagColumn() || !INSTANCE.getCustomApis().isEmpty()) {
                visibleColumns.add(column);
            }
        }

        return new OverlayModeSettings(enabled, compactMode, compactModeColumn, highlightRules, visibleColumns);
    }
}
