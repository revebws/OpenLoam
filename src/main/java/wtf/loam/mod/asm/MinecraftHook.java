package wtf.loam.mod.asm;

import kotlin.Unit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.DisplayGuiScreenEvent;
import wtf.loam.mod.event.TickEndEvent;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches Minecraft: posts events at the start and end of runTick, when a world is unloaded and when a screen is opened (cancellable). */
public final class MinecraftHook extends ClassHook {
    public static final MinecraftHook.Companion companion = new MinecraftHook.Companion();

    public MinecraftHook() {
        super("net/minecraft/client/Minecraft");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // runTick
        MethodNode runTick = AsmDsl.findMethod(cn, SrgNames.map("func_71407_l()V"));
        runTick.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.invokeStatic(this.getCallbackOwner(), "onTick", "()V");
            return Unit.INSTANCE;
        }));
        AsmDsl.hookLastReturn(runTick.instructions, asm -> {
            asm.invokeStatic(this.getCallbackOwner(), "onTickPost", "()V");
            return Unit.INSTANCE;
        });
        // loadWorld
        MethodNode loadWorld = AsmDsl.findMethod(cn, SrgNames.map("func_71353_a(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"));
        loadWorld.instructions.insert(AsmDsl.buildInsns(asm -> {
            LabelNode noWorld = new LabelNode();
            asm.aload(0);
            // theWorld
            asm.getField(cn.name, SrgNames.map("field_71441_e"), "Lnet/minecraft/client/multiplayer/WorldClient;");
            asm.ifnull(noWorld);
            asm.aload(1);
            asm.invokeStatic(this.getCallbackOwner(), "onWorldUnload", "(Lnet/minecraft/client/multiplayer/WorldClient;)V");
            asm.addInsn(noWorld);
            asm.frameSame();
            return Unit.INSTANCE;
        }));
        // displayGuiScreen
        MethodNode displayGuiScreen = AsmDsl.findMethod(cn, SrgNames.map("func_147108_a(Lnet/minecraft/client/gui/GuiScreen;)V"));
        displayGuiScreen.instructions.insert(AsmDsl.buildInsns(asm -> {
            LabelNode notCancelled = new LabelNode();
            asm.aload(0);
            asm.aload(1);
            asm.invokeStatic(this.getCallbackOwner(), "onDisplayGuiScreen", "(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/GuiScreen;)Z");
            asm.ifeq(notCancelled);
            asm.returnVoid();
            asm.addInsn(notCancelled);
            asm.frameSame();
            return Unit.INSTANCE;
        }));
    }

    public static final void onTick() {
        companion.onTick();
    }

    public static final void onTickPost() {
        companion.onTickPost();
    }

    public static final void onWorldUnload(WorldClient newWorld) {
        companion.onWorldUnload(newWorld);
    }

    public static final boolean onDisplayGuiScreen(Minecraft mc, GuiScreen newScreen) {
        return companion.onDisplayGuiScreen(mc, newScreen);
    }

    public static final class Companion {
        Companion() {
        }

        public final void onTick() {
            LoamMod.INSTANCE.getEventBus().post(new TickEvent());
        }

        public final void onTickPost() {
            LoamMod.INSTANCE.getEventBus().post(new TickEndEvent());
        }

        public final void onWorldUnload(WorldClient newWorld) {
            LoamMod.INSTANCE.getEventBus().post(new WorldChangeEvent(newWorld));
        }

        public final boolean onDisplayGuiScreen(Minecraft mc, GuiScreen newScreen) {
            DisplayGuiScreenEvent event = new DisplayGuiScreenEvent(mc.currentScreen, newScreen);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.isCancelled();
        }
    }
}
