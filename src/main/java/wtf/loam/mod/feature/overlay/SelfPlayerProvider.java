package wtf.loam.mod.feature.overlay;

import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.util.Utils;

/** Provides the data of the user's own account, cached until the username changes. */
final class SelfPlayerProvider {
    public final PlayerData getOrLoad() {
        String username = Utils.getMinecraft().getSession().getUsername();
        PlayerData cachedPlayer = OverlayPreview.getCachedPlayer();
        if (cachedPlayer != null && Intrinsics.areEqual(cachedPlayer.getName(), username)) {
            return cachedPlayer;
        }

        UUID uuid = Utils.getOwnUuid();
        PlayerIdentity identity = uuid != null ? new TrustedIdentity(uuid) : UnknownIdentity.INSTANCE;
        UUID ownUuid = Utils.getOwnUuid();
        NetHandlerPlayClient netHandler = ownUuid != null ? Utils.getMinecraft().getNetHandler() : null;
        NetworkPlayerInfo playerInfo = netHandler != null ? netHandler.getPlayerInfo(ownUuid) : null;
        InGamePlayerData inGamePlayerData = playerInfo != null
            ? new InGamePlayerData(playerInfo, LoamMod.INSTANCE.getPlayerRegistry().getSession(), null)
            : null;
        PlayerData playerData = LoamMod.INSTANCE.getPlayerRegistry().getPlayerDataLoader().load(username, identity, inGamePlayerData);
        OverlayPreview.getSelfPlayerProvider();
        OverlayPreview.setCachedPlayer(playerData);
        return playerData;
    }
}
