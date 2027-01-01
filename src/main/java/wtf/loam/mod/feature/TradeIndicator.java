package wtf.loam.mod.feature;

import java.util.Arrays;
import java.util.UUID;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C02PacketUseEntity.Action;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.PreSendPacketEvent;
import wtf.loam.mod.event.RenderOverlayEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.util.Utils;

/** Shows next to the crosshair how much more health the user has than the player he last hit. */
public final class TradeIndicator {
    private UUID targetId;
    private float healthDifference;
    private int lastHitTick;
    private int ticks;

    @Subscribe
    public final void onWorldChange(WorldChangeEvent e) {
        this.targetId = null;
        this.healthDifference = 0.0F;
    }

    @Subscribe
    public final void onPreSendPacket(PreSendPacketEvent e) {
        if (LoamMod.INSTANCE.getConfig().isTradeIndicator()) {
            Packet packet = e.getPacket();
            C02PacketUseEntity useEntityPacket = packet instanceof C02PacketUseEntity ? (C02PacketUseEntity)packet : null;
            if (useEntityPacket != null && useEntityPacket.getAction() == Action.ATTACK) {
                Entity entity = useEntityPacket.getEntityFromWorld(Utils.getMinecraft().theWorld);
                EntityPlayer target = entity instanceof EntityPlayer ? (EntityPlayer)entity : null;
                if (target != null) {
                    this.targetId = target.getUniqueID();
                    this.lastHitTick = this.ticks;
                }
            }
        }
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        if (LoamMod.INSTANCE.getConfig().isTradeIndicator()) {
            this.ticks++;
            if (this.ticks - this.lastHitTick > 60) {
                this.targetId = null;
            } else if (this.targetId != null) {
                UUID targetId = this.targetId;
                EntityPlayer self = Utils.getMinecraft().thePlayer;
                if (self != null) {
                    WorldClient world = Utils.getMinecraft().theWorld;
                    if (world != null) {
                        EntityPlayer target = world.getPlayerEntityByUUID(targetId);
                        if (target != null) {
                            float ownHealth = self.getHealth() + self.getAbsorptionAmount();
                            float targetHealth = target.getHealth() + target.getAbsorptionAmount();
                            if (targetHealth <= 0.0F) {
                                this.targetId = null;
                                return;
                            }

                            this.healthDifference = ownHealth - targetHealth;
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onRenderOverlay(RenderOverlayEvent e) {
        if (LoamMod.INSTANCE.getConfig().isTradeIndicator()
            && this.targetId != null
            && this.healthDifference != 0.0F
            && Utils.getMinecraft().thePlayer != null
            && Utils.getMinecraft().currentScreen == null) {
            ScaledResolution scaledResolution = new ScaledResolution(Utils.getMinecraft());
            int centerX = scaledResolution.getScaledWidth() / 2;
            int y = scaledResolution.getScaledHeight() / 2 + 12;
            String sign = this.healthDifference > 0.0F ? "+" : "";
            StringBuilder builder = new StringBuilder().append(sign);
            Object[] formatArgs = new Object[]{this.healthDifference};
            String label = builder.append(String.format("%.1f", Arrays.copyOf(formatArgs, formatArgs.length))).toString();
            int color = this.healthDifference > 0.0F ? 0xFF55FF55 : 0xFFFF5555;
            int textWidth = Utils.getMinecraft().fontRendererObj.getStringWidth(label);
            Utils.getMinecraft().fontRendererObj.drawStringWithShadow(label, centerX - textWidth / 2, y, color);
        }
    }
}
