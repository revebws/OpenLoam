package wtf.loam.mod.forge;

import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Post;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import wtf.loam.mod.Loam;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.RenderOverlayEvent;
import wtf.loam.mod.event.RenderTabOverlayEvent;
import wtf.loam.mod.event.TabOverlayRenderedEvent;

/** Forge entry point: starts Loam and forwards the overlay events to its event bus. */
@Mod(modid = "loam", useMetadata = true)
public class LoamForgeMod {
    public static LoamForgeMod INSTANCE;

    @EventHandler
    public void onInitialization(FMLInitializationEvent event) {
        try {
            Loam.initialize(ForgePlatform.INSTANCE);
            MinecraftForge.EVENT_BUS.register(this);
        } catch (Throwable throwable) {
            throw throwable;
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent event) {
        if (event.type == ElementType.PLAYER_LIST) {
            Scoreboard scoreboard = Minecraft.getMinecraft().theWorld.getScoreboard();
            RenderTabOverlayEvent tabOverlayEvent = new RenderTabOverlayEvent(
                event.resolution.getScaledWidth(),
                scoreboard,
                scoreboard.getObjectiveInDisplaySlot(0),
                Minecraft.getMinecraft().ingameGUI.getTabList()
            );
            LoamMod.INSTANCE.getEventBus().post(tabOverlayEvent);
            if (tabOverlayEvent.isCancelled()) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onRenderOverlayPost(Post event) {
        if (event.type == ElementType.ALL) {
            LoamMod.INSTANCE.getEventBus().post(new TabOverlayRenderedEvent(Minecraft.getMinecraft().ingameGUI.getTabList()));
            LoamMod.INSTANCE.getEventBus().post(new RenderOverlayEvent());
        }
    }
}
