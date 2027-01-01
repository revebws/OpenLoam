package wtf.loam.mod.feature.overlay;

import java.util.UUID;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.util.ResourceLocation;
import wtf.loam.mod.util.FetchStates;
import wtf.loam.mod.util.Utils;

/** Draws the face of a player, hat layer included. */
public final class HeadElement implements OverlayElement {
    public static final HeadElement.Companion companion = new HeadElement.Companion();
    private final ResourceLocation skin;
    private final UUID uuid;
    private final String name;

    public HeadElement(ResourceLocation skin, UUID uuid, String name) {
        this.skin = skin;
        this.uuid = uuid;
        this.name = name;
    }

    public final ResourceLocation getSkin() {
        return this.skin;
    }

    public final UUID getUuid() {
        return this.uuid;
    }

    public final String getName() {
        return this.name;
    }

    @Override
    public int getWidth() {
        return 9;
    }

    @Override
    public void render(float x, float y, int width) {
        TextRenderState.setupTextRendering();
        EntityPlayer entityPlayer = this.uuid != null ? Utils.getMinecraft().theWorld.getPlayerEntityByUUID(this.uuid) : null;

        boolean upsideDown = entityPlayer != null
            && entityPlayer.isWearing(EnumPlayerModelParts.CAPE)
            && (Intrinsics.areEqual(this.name, "Dinnerbone") || Intrinsics.areEqual(this.name, "Grumm"));
        Utils.getMinecraft().getTextureManager().bindTexture(this.skin);
        Gui.drawScaledCustomSizeModalRect((int)x, (int)y, 8.0F, 8 + (upsideDown ? 8 : 0), 8, 8 * (upsideDown ? -1 : 1), 8, 8, 64.0F, 64.0F);
        if (entityPlayer == null || entityPlayer.isWearing(EnumPlayerModelParts.HAT)) {
            Gui.drawScaledCustomSizeModalRect((int)x, (int)y, 40.0F, 8 + (upsideDown ? 8 : 0), 8, 8 * (upsideDown ? -1 : 1), 8, 8, 64.0F, 64.0F);
        }
    }

    public static final class Companion {
        Companion() {
        }

        public final HeadElement create(PlayerData data) {
            UUID uuid = data.getInGameUuid();
            if (uuid == null) {
                uuid = FetchStates.valueOrNull(data.getUuid());
            }

            InGamePlayerData inGamePlayerData = data.getInGameData();
            NetworkPlayerInfo playerInfo = inGamePlayerData != null ? inGamePlayerData.getInfo() : null;
            ResourceLocation skin = playerInfo != null ? playerInfo.getLocationSkin() : null;
            if (skin == null) {
                skin = data.getSkin();
                if (skin == null) {
                    skin = uuid != null ? DefaultPlayerSkin.getDefaultSkin(uuid) : null;
                    if (skin == null) {
                        skin = DefaultPlayerSkin.getDefaultSkinLegacy();
                    }
                }
            }

            String name = data.getInGameName();
            if (name == null) {
                name = data.getName();
            }

            return new HeadElement(skin, uuid, name);
        }
    }
}
