package wtf.loam.mod.feature.overlay;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import wtf.loam.mod.api.CubelifyTag;
import wtf.loam.mod.api.GuildData;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.BedwarsTracker;
import wtf.loam.mod.util.FetchError;
import wtf.loam.mod.util.FetchState;
import wtf.loam.mod.util.FetchStates;

/** Everything known about one player of the overlay. */
public final class PlayerData {
    private final String name;
    private FetchState<UUID> uuid;
    private FetchState<HypixelData> hypixelData;
    private FetchState<GuildData> guildData;
    private final ArrayList<CubelifyTag> customTags;
    private InGamePlayerData inGameData;
    private ResourceLocation skin;
    private boolean autoblockFlagged;

    public PlayerData(
        String name,
        FetchState<UUID> uuid,
        FetchState<HypixelData> hypixelData,
        FetchState<GuildData> guildData,
        ArrayList<CubelifyTag> customTags,
        InGamePlayerData inGameData,
        ResourceLocation skin,
        boolean autoblockFlagged
    ) {
        this.name = name;
        this.uuid = uuid;
        this.hypixelData = hypixelData;
        this.guildData = guildData;
        this.customTags = customTags;
        this.inGameData = inGameData;
        this.skin = skin;
        this.autoblockFlagged = autoblockFlagged;
    }

    public final String getName() {
        return this.name;
    }

    public final FetchState<UUID> getUuid() {
        return this.uuid;
    }

    public final void setUuid(FetchState<UUID> value) {
        this.uuid = value;
    }

    public final FetchState<HypixelData> getHypixelData() {
        return this.hypixelData;
    }

    public final void setHypixelData(FetchState<HypixelData> value) {
        this.hypixelData = value;
    }

    public final FetchState<GuildData> getGuildData() {
        return this.guildData;
    }

    public final void setGuildData(FetchState<GuildData> value) {
        this.guildData = value;
    }

    public final ArrayList<CubelifyTag> getCustomTags() {
        return this.customTags;
    }

    public final InGamePlayerData getInGameData() {
        return this.inGameData;
    }

    public final void setInGameData(InGamePlayerData inGameData) {
        this.inGameData = inGameData;
    }

    public final ResourceLocation getSkin() {
        return this.skin;
    }

    public final void setSkin(ResourceLocation skin) {
        this.skin = skin;
    }

    public final boolean isAutoblockFlagged() {
        return this.autoblockFlagged;
    }

    public final void setAutoblockFlagged(boolean autoblockFlagged) {
        this.autoblockFlagged = autoblockFlagged;
    }

    public final boolean isNicked() {
        if (!(this.uuid instanceof FetchError)) {
            return false;
        }

        Throwable cause = ((FetchError)this.uuid).getError();
        return cause instanceof NickedPlayerException || cause instanceof UnknownUuidException && this.inGameData == null;
    }

    public final String getDisplayName() {
        StringBuilder builder = new StringBuilder();
        ModePlayerData modeData = this.inGameData != null ? this.inGameData.getMode() : null;
        String coloredName;
        if (modeData instanceof BedwarsPlayerData) {
            coloredName = ((BedwarsPlayerData)modeData).getTeam().getGamePrefix()
                + (BedwarsTracker.INSTANCE.isDisconnected(this.name) ? EnumChatFormatting.STRIKETHROUGH + this.name + EnumChatFormatting.RESET : this.name);
        } else {
            if (modeData != null) {
                throw new NoWhenBranchMatchedException();
            }

            StringBuilder nameBuilder = new StringBuilder();
            HypixelData hypixelData = FetchStates.valueOrNull(this.hypixelData);
            String rankColor = hypixelData != null ? hypixelData.getRankPrefix() : null;
            coloredName = nameBuilder.append(rankColor != null ? rankColor : "§7").append(this.name).toString();
        }

        return builder.append(coloredName).append(PlayerDataExtensions.getNameSuffix(this)).toString();
    }

    public final UUID getInGameUuid() {
        NetworkPlayerInfo playerInfo = this.inGameData != null ? this.inGameData.getInfo() : null;
        GameProfile gameProfile = playerInfo != null ? playerInfo.getGameProfile() : null;
        return gameProfile != null ? gameProfile.getId() : null;
    }

    public final String getInGameName() {
        NetworkPlayerInfo playerInfo = this.inGameData != null ? this.inGameData.getInfo() : null;
        GameProfile gameProfile = playerInfo != null ? playerInfo.getGameProfile() : null;
        return gameProfile != null ? gameProfile.getName() : null;
    }

    public final String component1() {
        return this.name;
    }

    public final FetchState<UUID> component2() {
        return this.uuid;
    }

    public final FetchState<HypixelData> component3() {
        return this.hypixelData;
    }

    public final FetchState<GuildData> component4() {
        return this.guildData;
    }

    public final ArrayList<CubelifyTag> component5() {
        return this.customTags;
    }

    public final InGamePlayerData component6() {
        return this.inGameData;
    }

    public final ResourceLocation component7() {
        return this.skin;
    }

    public final boolean component8() {
        return this.autoblockFlagged;
    }

    public final PlayerData copy(
        String name,
        FetchState<UUID> uuid,
        FetchState<HypixelData> hypixelData,
        FetchState<GuildData> guildData,
        ArrayList<CubelifyTag> customTags,
        InGamePlayerData inGameData,
        ResourceLocation skin,
        boolean autoblockFlagged
    ) {
        return new PlayerData(name, uuid, hypixelData, guildData, customTags, inGameData, skin, autoblockFlagged);
    }

    public static PlayerData copyWithDefaults(
        PlayerData playerData,
        String name,
        FetchState<UUID> uuid,
        FetchState<HypixelData> hypixelData,
        FetchState<GuildData> guildData,
        ArrayList<CubelifyTag> customTags,
        InGamePlayerData inGameData,
        ResourceLocation skin,
        boolean autoblockFlagged,
        int mask,
        Object unused
    ) {
        if ((mask & 1) != 0) {
            name = playerData.name;
        }

        if ((mask & 2) != 0) {
            uuid = playerData.uuid;
        }

        if ((mask & 4) != 0) {
            hypixelData = playerData.hypixelData;
        }

        if ((mask & 8) != 0) {
            guildData = playerData.guildData;
        }

        if ((mask & 16) != 0) {
            customTags = playerData.customTags;
        }

        if ((mask & 32) != 0) {
            inGameData = playerData.inGameData;
        }

        if ((mask & 64) != 0) {
            skin = playerData.skin;
        }

        if ((mask & 128) != 0) {
            autoblockFlagged = playerData.autoblockFlagged;
        }

        return playerData.copy(name, uuid, hypixelData, guildData, customTags, inGameData, skin, autoblockFlagged);
    }

    @Override
    public String toString() {
        return "PlayerData(name="
            + this.name
            + ", uuid="
            + this.uuid
            + ", hypixelData="
            + this.hypixelData
            + ", guildData="
            + this.guildData
            + ", customTags="
            + this.customTags
            + ", inGameData="
            + this.inGameData
            + ", skin="
            + this.skin
            + ", autoblockFlagged="
            + this.autoblockFlagged
            + ')';
    }

    @Override
    public int hashCode() {
        int result = this.name.hashCode();
        result = result * 31 + this.uuid.hashCode();
        result = result * 31 + this.hypixelData.hashCode();
        result = result * 31 + this.guildData.hashCode();
        result = result * 31 + this.customTags.hashCode();
        result = result * 31 + (this.inGameData == null ? 0 : this.inGameData.hashCode());
        result = result * 31 + (this.skin == null ? 0 : this.skin.hashCode());
        return result * 31 + Boolean.hashCode(this.autoblockFlagged);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof PlayerData)) {
            return false;
        }

        PlayerData playerData = (PlayerData)other;
        return Intrinsics.areEqual(this.name, playerData.name)
            && Intrinsics.areEqual(this.uuid, playerData.uuid)
            && Intrinsics.areEqual(this.hypixelData, playerData.hypixelData)
            && Intrinsics.areEqual(this.guildData, playerData.guildData)
            && Intrinsics.areEqual(this.customTags, playerData.customTags)
            && Intrinsics.areEqual(this.inGameData, playerData.inGameData)
            && Intrinsics.areEqual(this.skin, playerData.skin)
            && this.autoblockFlagged == playerData.autoblockFlagged;
    }
}
