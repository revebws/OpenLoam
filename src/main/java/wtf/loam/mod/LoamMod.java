package wtf.loam.mod;

import java.util.Collection;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.NetworkManager;
import wtf.loam.mod.api.PlayerCache;
import wtf.loam.mod.command.Commands;
import wtf.loam.mod.config.LegacyConfig;
import wtf.loam.mod.config.ui.ConfigScreen;
import wtf.loam.mod.event.DisconnectEvent;
import wtf.loam.mod.event.EventBus;
import wtf.loam.mod.event.GameStartEvent;
import wtf.loam.mod.event.PlaySoundEvent;
import wtf.loam.mod.event.RenderEntityEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.event.invoke.LambdaInvokerFactory;
import wtf.loam.mod.feature.AntiCheatAlerts;
import wtf.loam.mod.feature.AutoGG;
import wtf.loam.mod.feature.BedwarsTeamStats;
import wtf.loam.mod.feature.BedwarsTracker;
import wtf.loam.mod.feature.ChatCleaner;
import wtf.loam.mod.feature.CustomRanks;
import wtf.loam.mod.feature.DuelsChatStatsTrigger;
import wtf.loam.mod.feature.DuelsPerformance;
import wtf.loam.mod.feature.HitboxColorizer;
import wtf.loam.mod.feature.MagicMilkTimer;
import wtf.loam.mod.feature.MentionStats;
import wtf.loam.mod.feature.MinemenUtils;
import wtf.loam.mod.feature.MiscFeatures;
import wtf.loam.mod.feature.NickSkinCape;
import wtf.loam.mod.feature.PartyGameStats;
import wtf.loam.mod.feature.RequestPopup;
import wtf.loam.mod.feature.ShopTracker;
import wtf.loam.mod.feature.TradeIndicator;
import wtf.loam.mod.feature.TrapNotifier;
import wtf.loam.mod.feature.patpat.PatPatHandler;
import wtf.loam.mod.feature.patpat.PatPatRenderer;
import wtf.loam.mod.feature.overlay.PlayerRegistry;
import wtf.loam.mod.feature.tab.AutoWho;
import wtf.loam.mod.feature.tab.TabCompleteHandler;
import wtf.loam.mod.platform.Platform;
import wtf.loam.mod.render.MaterialIcons;
import wtf.loam.mod.render.Textures;
import wtf.loam.mod.util.AccessorUtil;
import wtf.loam.mod.util.GameDetector;
import wtf.loam.mod.util.Keybindings;
import wtf.loam.mod.util.SoundPlayer;
import wtf.loam.mod.util.Utils;

/** The mod: shared services, registration of the features and a few small ones. */
public final class LoamMod {
    public static final LoamMod INSTANCE = new LoamMod();
    private static final EventBus eventBus;
    private static final ExecutorService executorService = Executors.newWorkStealingPool(Math.max(64, Runtime.getRuntime().availableProcessors() * 2));
    public static LegacyConfig config;
    public static Keybindings keybindings;
    public static GameDetector gameDetector;
    public static PlayerRegistry playerRegistry;
    public static HitboxColorizer hitboxColorizer;
    public static MiscFeatures miscFeatures;
    private static long tickCount;
    private static boolean initialized;
    private static boolean configScreenRequested;
    private static final List<String> MUTED_LOBBY_SOUNDS = CollectionsKt.listOf(
        "portal.portal",
        "mob.slime",
        "mob.enderdragon",
        "mob.wither",
        "mob.skeleton",
        "mob.bat",
        "mob.endermen",
        "mob.chicken.plop",
        "random.orb",
        "random.pop",
        "random.levelup",
        "random.explode",
        "random.bow",
        "game.tnt.primed",
        "fireworks",
        "fire.fire"
    );

    private LoamMod() {
    }

    public final EventBus getEventBus() {
        return eventBus;
    }

    public final ExecutorService getExecutorService() {
        return executorService;
    }

    public final LegacyConfig getConfig() {
        if (config != null) {
            return config;
        }

        Intrinsics.throwUninitializedPropertyAccessException("config");
        return null;
    }

    public final void setConfig(LegacyConfig value) {
        config = value;
    }

    public final Keybindings getKeybindings() {
        if (keybindings != null) {
            return keybindings;
        }

        Intrinsics.throwUninitializedPropertyAccessException("keybindings");
        return null;
    }

    public final void setKeybindings(Keybindings value) {
        keybindings = value;
    }

    public final GameDetector getGameDetector() {
        if (gameDetector != null) {
            return gameDetector;
        }

        Intrinsics.throwUninitializedPropertyAccessException("hypixelManager");
        return null;
    }

    public final void setGameDetector(GameDetector value) {
        gameDetector = value;
    }

    public final PlayerRegistry getPlayerRegistry() {
        if (playerRegistry != null) {
            return playerRegistry;
        }

        Intrinsics.throwUninitializedPropertyAccessException("overlay");
        return null;
    }

    public final void setPlayerRegistry(PlayerRegistry value) {
        playerRegistry = value;
    }

    public final HitboxColorizer getHitboxColorizer() {
        if (hitboxColorizer != null) {
            return hitboxColorizer;
        }

        Intrinsics.throwUninitializedPropertyAccessException("hitboxes");
        return null;
    }

    public final void setHitboxColorizer(HitboxColorizer value) {
        hitboxColorizer = value;
    }

    public final MiscFeatures getMiscFeatures() {
        if (miscFeatures != null) {
            return miscFeatures;
        }

        Intrinsics.throwUninitializedPropertyAccessException("walter7Addons");
        return null;
    }

    public final void setMiscFeatures(MiscFeatures value) {
        miscFeatures = value;
    }

    public final long getTickCount() {
        return tickCount;
    }

    public final boolean isInitialized() {
        return initialized;
    }

    public final boolean isConfigScreenRequested() {
        return configScreenRequested;
    }

    public final void setConfigScreenRequested(boolean requested) {
        configScreenRequested = requested;
    }

    public final void initialize(Platform platform) {
        AccessorUtil.INSTANCE.init();
        MaterialIcons.load();
        Textures.load();
        Commands.registerCommands(platform.getCommandHandler());
        Object[] listeners = new Object[29];
        GameDetector gameDetector = new GameDetector();
        INSTANCE.setGameDetector(gameDetector);
        listeners[0] = gameDetector;
        PlayerRegistry playerRegistry = new PlayerRegistry();
        INSTANCE.setPlayerRegistry(playerRegistry);
        listeners[1] = playerRegistry;
        HitboxColorizer hitboxColorizer = new HitboxColorizer();
        INSTANCE.setHitboxColorizer(hitboxColorizer);
        listeners[2] = hitboxColorizer;
        MiscFeatures miscFeatures = new MiscFeatures();
        INSTANCE.setMiscFeatures(miscFeatures);
        listeners[3] = miscFeatures;
        Keybindings keybindings = new Keybindings();
        INSTANCE.setKeybindings(keybindings);
        listeners[4] = keybindings;
        listeners[5] = this;
        listeners[6] = new AntiCheatAlerts();
        listeners[7] = new AutoGG();
        listeners[8] = new TrapNotifier();
        listeners[9] = BedwarsTracker.INSTANCE;
        listeners[10] = PartyGameStats.INSTANCE;
        listeners[11] = BedwarsTeamStats.INSTANCE;
        listeners[12] = RequestPopup.INSTANCE;
        listeners[13] = MinemenUtils.INSTANCE;
        listeners[14] = new MagicMilkTimer();
        listeners[15] = MentionStats.INSTANCE;
        listeners[16] = new DuelsPerformance();
        listeners[17] = new TradeIndicator();
        listeners[18] = DuelsChatStatsTrigger.INSTANCE;
        listeners[19] = TabCompleteHandler.INSTANCE;
        listeners[20] = AutoWho.INSTANCE;
        listeners[21] = ShopTracker.INSTANCE;
        listeners[22] = NickSkinCape.INSTANCE;
        listeners[23] = PlayerCache.INSTANCE;
        listeners[24] = ChatCleaner.INSTANCE;
        listeners[25] = CustomRanks.INSTANCE;
        listeners[26] = SoundPlayer.INSTANCE;
        listeners[27] = PatPatHandler.INSTANCE;
        listeners[28] = PatPatRenderer.INSTANCE;
        EventBus bus = eventBus;

        for (Object listener : CollectionsKt.listOf(listeners)) {
            bus.register(listener);
        }

        initialized = true;
    }

    @Subscribe
    public final void onTick(TickEvent event) {
        tickCount++;
        if (configScreenRequested) {
            configScreenRequested = false;
            Utils.getMinecraft().displayGuiScreen(new ConfigScreen());
        }
    }

    @Subscribe
    public final void onGameStart(GameStartEvent event) {
        if (this.getConfig().isAutoWho()) {
            Utils.getMinecraft().thePlayer.sendChatMessage("/who");
        }
    }

    @Subscribe
    public final void onRenderEntity(RenderEntityEvent e) {
        if (Intrinsics.areEqual(e.getEntity(), Utils.getMinecraft().thePlayer) && this.getConfig().isHideHitboxForSelf()) {
            e.setHideDebugBox(true);
        }
    }

    @Subscribe
    public final void onPlaySound(PlaySoundEvent e) {
        if (this.getConfig().isMuteLobbySounds() && this.getGameDetector().getLobbyName() != null) {
            String resourcePath = e.getSound().getSoundLocation().getResourcePath();
            List<String> mutedSounds = MUTED_LOBBY_SOUNDS;
            boolean muted = false;
            if (!(mutedSounds instanceof Collection) || !mutedSounds.isEmpty()) {
                for (String prefix : mutedSounds) {
                    if (StringsKt.startsWith(resourcePath, prefix, false)) {
                        muted = true;
                        break;
                    }
                }
            }

            if (muted) {
                e.setCancelled(true);
            }
        }
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent e) {
        if (e.getWorld() == null) {
            EntityPlayerSP player = Utils.getMinecraft().thePlayer;
            NetworkManager networkManager = player != null && player.sendQueue != null ? player.sendQueue.getNetworkManager() : null;
            if (networkManager != null && !networkManager.isChannelOpen()) {
                eventBus.post(new DisconnectEvent());
            }
        }
    }

    static {
        eventBus = new EventBus(new LambdaInvokerFactory(), (exception, event) -> Loam.getLogger().error("Exception in event handler for " + event, exception), false);
    }
}
