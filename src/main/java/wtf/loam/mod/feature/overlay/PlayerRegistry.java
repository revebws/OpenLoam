package wtf.loam.mod.feature.overlay;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.BooleanRef;
import net.hypixel.data.type.GameType;
import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.config.ConfigExtensions;
import wtf.loam.mod.event.DisconnectEvent;
import wtf.loam.mod.event.LocationUpdateEvent;
import wtf.loam.mod.event.ModifyNametagEvent;
import wtf.loam.mod.event.RenderTabOverlayEvent;
import wtf.loam.mod.event.ScoreNametagColorOverrideEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.feature.overlay.mode.BedwarsOverlay;
import wtf.loam.mod.feature.overlay.mode.GameSession;
import wtf.loam.mod.feature.overlay.mode.IdleSession;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.feature.overlay.mode.OverlayModes;
import wtf.loam.mod.feature.overlay.mode.ReplaySession;
import wtf.loam.mod.util.KotlinFunctionAdapter;
import wtf.loam.mod.util.SkinTextures;
import wtf.loam.mod.util.Utils;

/** Keeps the players of the overlay and the current game session, and renders the overlay. */
public final class PlayerRegistry {
    private final OverlayRenderer overlayRenderer = new OverlayRenderer();
    private final PlayerDataLoader playerDataLoader = new PlayerDataLoader();
    public GameSession session;
    private final LinkedHashMap<String, PlayerData> players = new LinkedHashMap<>();
    private final LinkedHashMap<String, PlayerData> manualPlayers = new LinkedHashMap<>();
    private final LinkedHashMap<String, UUID> uuidRemaps = new LinkedHashMap<>();

    public PlayerRegistry() {
        startSessionWithDefaults(this, null, 1, null);
    }

    public final OverlayRenderer getOverlayRenderer() {
        return this.overlayRenderer;
    }

    public final PlayerDataLoader getPlayerDataLoader() {
        return this.playerDataLoader;
    }

    public final GameSession getSession() {
        if (this.session != null) {
            return this.session;
        }

        Intrinsics.throwUninitializedPropertyAccessException("session");
        return null;
    }

    public final void setSession(GameSession value) {
        this.session = value;
    }

    public final LinkedHashMap<String, PlayerData> getPlayers() {
        return this.players;
    }

    public final LinkedHashMap<String, PlayerData> getManualPlayers() {
        return this.manualPlayers;
    }

    public final LinkedHashMap<String, UUID> getUuidRemaps() {
        return this.uuidRemaps;
    }

    public final OverlayMode getCurrentMode() {
        OverlayMode mode = this.getSession().getOverlayMode();
        return mode != null ? mode : BedwarsOverlay.INSTANCE;
    }

    public final boolean addManualPlayer(String name, UUID id) {
        String key = name.toLowerCase(Locale.ROOT);
        final BooleanRef added = new BooleanRef();
        Function1<Object, Object> loader = new Function1<Object, Object>() {
            @Override
            public final Object invoke(Object it) {
                added.element = true;
                return PlayerRegistry.this.getPlayerDataLoader().load(name, new TrustedIdentity(id), null);
            }
        };
        this.manualPlayers.computeIfAbsent(key, new KotlinFunctionAdapter(loader));
        return added.element;
    }

    public final boolean hasManualPlayer(String name) {
        return this.manualPlayers.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public final PlayerData removeManualPlayer(String name) {
        return this.manualPlayers.remove(name.toLowerCase(Locale.ROOT));
    }

    public final List<String> getManualPlayerNames() {
        Collection<PlayerData> players = this.manualPlayers.values();
        List<String> names = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(players, 10));

        for (PlayerData playerData : players) {
            names.add(playerData.getName());
        }

        return names;
    }

    public final int clearManualPlayers() {
        int size = this.manualPlayers.size();
        this.manualPlayers.clear();
        return size;
    }

    public final void updatePlayer(String name, InGamePlayerData inGamePlayerData) {
        String key = name.toLowerCase(Locale.ROOT);
        PlayerData playerData = this.players.get(key);
        if (playerData == null) {
            Pair<String, PlayerIdentity> resolved = this.resolveIdentity(name, inGamePlayerData != null ? inGamePlayerData.getInfo() : null);
            this.players.put(key, this.playerDataLoader.load(resolved.component1(), resolved.component2(), inGamePlayerData));
            return;
        }

        if (playerData.getInGameData() == null && inGamePlayerData != null) {
            Pair<String, PlayerIdentity> resolved = this.resolveIdentity(name, inGamePlayerData.getInfo());
            this.players.put(key, this.playerDataLoader.load(resolved.component1(), resolved.component2(), inGamePlayerData));
        }

        if (playerData.getInGameData() != null && inGamePlayerData != null && !PlayerDataExtensions.isInTabList(playerData)) {
            playerData.setInGameData(inGamePlayerData);
        }

        if (playerData.getInGameData() != null
            && inGamePlayerData != null
            && !Intrinsics.areEqual(playerData.getInGameData(), inGamePlayerData)
            && PlayerDataExtensions.isInTabList(playerData)) {
            InGamePlayerData currentData = playerData.getInGameData();
            if ((currentData != null ? currentData.getMode() : null) != null && inGamePlayerData.getMode() != null) {
                InGamePlayerData previousData = playerData.getInGameData();
                if (!Intrinsics.areEqual(previousData != null ? previousData.getMode() : null, inGamePlayerData.getMode())) {
                    Pair<String, PlayerIdentity> resolved = this.resolveIdentity(name, inGamePlayerData.getInfo());
                    this.players.put(key, this.playerDataLoader.load(resolved.component1(), resolved.component2(), inGamePlayerData));
                }
            }
        }
    }

    public final boolean hasPlayer(String name) {
        return this.players.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public final void clearPlayers() {
        this.players.clear();
    }

    public final void addUuidRemap(String name, UUID uuid) {
        this.uuidRemaps.put(name.toLowerCase(Locale.ROOT), uuid);
    }

    public final boolean hasUuidRemap(String name) {
        return this.uuidRemaps.containsKey(name.toLowerCase(Locale.ROOT));
    }

    public final void removeUuidRemap(String name) {
        this.uuidRemaps.remove(name.toLowerCase(Locale.ROOT));
    }

    public final UUID getRemappedUuid(String name) {
        return this.uuidRemaps.get(name.toLowerCase(Locale.ROOT));
    }

    public final void clearUuidRemaps() {
        this.uuidRemaps.clear();
    }

    public final boolean flagAutoblock(String name) {
        PlayerData playerData = this.players.get(name.toLowerCase(Locale.ROOT));
        if (playerData == null) {
            return false;
        }

        playerData.setAutoblockFlagged(true);
        return true;
    }

    public final void startSession(Function0<GameSession> newSession) {
        if (this.session != null) {
            this.players.clear();
            this.manualPlayers.clear();
            LoamMod.INSTANCE.getEventBus().unregister(this.getSession());
        }

        this.setSession(newSession.invoke());
        LoamMod.INSTANCE.getEventBus().register(this.getSession());
    }

    public static void startSessionWithDefaults(PlayerRegistry playerRegistry, Function0<GameSession> newSession, int mask, Object unused) {
        if ((mask & 1) != 0) {
            newSession = () -> new IdleSession(null);
        }

        playerRegistry.startSession(newSession);
    }

    @Subscribe
    public final void onLocationUpdate(LocationUpdateEvent e) {
        OverlayMode overlayMode = OverlayModes.INSTANCE.findByServerType(LoamMod.INSTANCE.getGameDetector().getServerType());
        if (LoamMod.INSTANCE.getGameDetector().getLobbyName() != null) {
            this.startSession(() -> new IdleSession(overlayMode));
        } else if (LoamMod.INSTANCE.getGameDetector().getServerType() == GameType.REPLAY) {
            this.startSession(ReplaySession::new);
        } else {
            this.startSession(() -> {
                GameSession session = overlayMode != null ? overlayMode.createSession(LoamMod.INSTANCE.getGameDetector().getMode()) : null;
                return session != null ? session : new IdleSession(null);
            });
        }
    }

    @Subscribe
    public final void onDisconnect(DisconnectEvent e) {
        startSessionWithDefaults(this, null, 1, null);
    }

    @Subscribe
    public final void onModifyNametag(ModifyNametagEvent e) {
        if (this.isOverlayActive()) {
            PlayerData playerData = this.players.get(e.getPlayer().getGameProfile().getName().toLowerCase(Locale.ROOT));
            if (playerData == null) {
                return;
            }

            e.setSuffix(e.getSuffix() + PlayerDataExtensions.getNameSuffix(playerData));
        }
    }

    @Subscribe
    public final void onScoreNametagColorOverride(ScoreNametagColorOverrideEvent e) {
        if (this.isOverlayActive()) {
            e.setColor(ConfigExtensions.getColorFor(StatColors.INSTANCE.getHealthColors(), e.getScore()));
        }
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (this.getCurrentMode().getSettings().isEnabled()) {
            RegistryPlayerCollector collector = new RegistryPlayerCollector(this);
            this.getSession().collectPlayers(collector);
        }
    }

    public final boolean isOverlayActive() {
        return this.getCurrentMode().getSettings().isEnabled() && (!this.players.isEmpty() || this.getSession().isInGame());
    }

    public final boolean shouldRenderOverlay() {
        return this.isOverlayActive() || !this.manualPlayers.isEmpty();
    }

    @Subscribe
    public final void onRenderTabOverlay(RenderTabOverlayEvent e) {
        if (this.shouldRenderOverlay()) {
            e.setCancelled(true);
            OverlayConfig overlayConfig = this.getSession().configureOverlay(this.getCurrentMode().getOverlayConfig());
            this.overlayRenderer
                .renderOverlay(e.getWidth(), this.getDisplayedPlayers(), this.getCurrentMode().getSettings().isCompactMode(), overlayConfig, this.getCurrentMode());
        }
    }

    private final List<PlayerData> getDisplayedPlayers() {
        if (!this.getCurrentMode().getSettings().isEnabled()) {
            return CollectionsKt.toList(this.manualPlayers.values());
        }

        Collection<PlayerData> players = this.players.values();
        List<PlayerData> visiblePlayers = new ArrayList<>(this.players.size());
        GameSession session = this.getSession();

        for (PlayerData playerData : players) {
            if (session.shouldShow(playerData)) {
                visiblePlayers.add(playerData);
            }
        }

        Comparator<PlayerData> comparator = this.getCurrentMode().getComparator();
        if (comparator != null) {
            CollectionsKt.sortWith(visiblePlayers, comparator);
        }

        return CollectionsKt.plus(visiblePlayers, this.manualPlayers.values());
    }

    private final Pair<String, PlayerIdentity> resolveIdentity(String name, NetworkPlayerInfo networkPlayerInfo) {
        if (networkPlayerInfo == null) {
            return TuplesKt.to(name, UnknownIdentity.INSTANCE);
        }

        if (Intrinsics.areEqual(networkPlayerInfo.getGameProfile().getId(), Utils.getOwnUuid())) {
            String username = Utils.getMinecraft().getSession().getUsername();
            return TuplesKt.to(username, new TrustedIdentity(Utils.getOwnUuid()));
        }

        // version 4 UUIDs belong to real accounts
        if (networkPlayerInfo.getGameProfile().getId().version() == 4) {
            return TuplesKt.to(name, new TrustedIdentity(networkPlayerInfo.getGameProfile().getId()));
        }

        if (networkPlayerInfo.getGameProfile().getId().version() == 2) {
            OverlayMode mode = this.getSession().getOverlayMode();
            if (mode != null && mode.resolvesV2UuidsByName()) {
                return TuplesKt.to(name, UnknownIdentity.INSTANCE);
            }
        }

        if (this.hasUuidRemap(networkPlayerInfo.getGameProfile().getName())) {
            UUID uuid = this.getRemappedUuid(networkPlayerInfo.getGameProfile().getName());
            Pair<String, PlayerIdentity> remapped = uuid != null ? TuplesKt.to(networkPlayerInfo.getGameProfile().getName(), new TrustedIdentity(uuid)) : null;
            if (remapped != null) {
                return remapped;
            }
        }

        Pair<Boolean, String> skinOwner = SkinTextures.INSTANCE.findSkinOwner(networkPlayerInfo.getGameProfile());
        boolean nicked = skinOwner.component1();
        String realName = skinOwner.component2();
        if (realName != null) {
            return TuplesKt.to(realName, UnknownIdentity.INSTANCE);
        }

        return nicked ? TuplesKt.to(name, NickedIdentity.INSTANCE) : TuplesKt.to(name, UnknownIdentity.INSTANCE);
    }
}
