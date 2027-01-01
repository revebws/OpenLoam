package wtf.loam.mod.feature;

import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.API;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.api.HypixelDataFetcher;
import wtf.loam.mod.api.PlayerCache;
import wtf.loam.mod.command.StatsCommand;
import wtf.loam.mod.config.LegacyConfig;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.util.ChatBuilder;
import wtf.loam.mod.util.ChatBuilders;
import wtf.loam.mod.util.GameDetector;
import wtf.loam.mod.util.SkinTextures;
import wtf.loam.mod.util.Utils;

/** Announces the nicked players of a game and, when their skin gives it away, their real name and stats. */
public final class Denicker {
    private final HashSet<UUID> checkedPlayers = new HashSet<>();
    private Object worldToken = new Object();
    private int ticks;

    public final HashSet<UUID> getCheckedPlayers() {
        return this.checkedPlayers;
    }

    private final GameDetector getGameDetector() {
        return LoamMod.INSTANCE.getGameDetector();
    }

    private final LegacyConfig getConfig() {
        return LoamMod.INSTANCE.getConfig();
    }

    @Subscribe
    public final void onWorldChange(WorldChangeEvent e) {
        this.checkedPlayers.clear();
        this.worldToken = new Object();
        this.ticks = 0;
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if ((this.ticks++) % 10 == 0) {
            if (this.getGameDetector().isOnHypixel() && this.getGameDetector().isInGame()) {
                for (NetworkPlayerInfo playerInfo : Utils.getTabPlayers(Utils.getMinecraft())) {
                    UUID uuid = playerInfo.getGameProfile().getId();
                    if (!Intrinsics.areEqual(playerInfo.getGameProfile().getId(), Utils.getMinecraft().thePlayer.getUniqueID())
                        && playerInfo.getPlayerTeam() != null
                        && this.checkedPlayers.add(uuid)) {
                        String playerName = Utils.getMinecraft().ingameGUI.getTabList().getPlayerName(playerInfo);
                        Object currentWorldToken = this.worldToken;
                        if (Utils.isNicked(playerInfo) && !Utils.isTeammate(playerInfo.getGameProfile().getName())) {
                            String realName = SkinTextures.INSTANCE.findSkinOwner(playerInfo.getGameProfile()).component2();
                            Utils.printMessage(
                                "Nicked player in game: "
                                    + playerName
                                    + (
                                        realName != null
                                            ? "§r" + LoamMod.INSTANCE.getConfig().getPrimaryColor() + " -> " + EnumChatFormatting.YELLOW + realName
                                            : ""
                                    )
                            );
                            if (realName != null) {
                                CompletableFuture uuidFuture = Utils.logErrors(Utils.supplyAsync(LoamMod.INSTANCE, () -> {
                                    Pair<?, ?> nameAndUuid = API.INSTANCE.fetchUuid(realName);
                                    if (nameAndUuid != null) {
                                        UUID realUuid = (UUID)nameAndUuid.getSecond();
                                        if (realUuid != null) {
                                            return realUuid;
                                        }
                                    }

                                    throw new IllegalStateException(("Failed to fetch uuid for denicked player " + realName).toString());
                                }));
                                Function1<UUID, CompletionStage> fetchStats = realUuid -> PlayerCache.INSTANCE.get(realUuid, HypixelDataFetcher.INSTANCE);
                                Utils.thenAcceptOnMainThread(uuidFuture.thenCompose(realUuid -> fetchStats.invoke((UUID)realUuid)), hypixelData -> {
                                    if (!Intrinsics.areEqual(currentWorldToken, this.worldToken)) {
                                        return Unit.INSTANCE;
                                    }

                                    IChatComponent component = StatsCommand.INSTANCE.buildStatsMessage(realName, (HypixelData)hypixelData, LoamMod.INSTANCE.getGameDetector().getServerType());
                                    if (component == null) {
                                        component = ChatBuilders.buildChat(chat -> {
                                            ChatBuilder.textWithDefaults(chat, ((HypixelData)hypixelData).getRankPrefix() + realName, null, null, 6, null);
                                            return Unit.INSTANCE;
                                        });
                                    }

                                    Utils.printComponent(component);
                                    return Unit.INSTANCE;
                                });
                            }
                        }
                    }
                }
            }
        }
    }
}
