package wtf.loam.mod.asm;

import java.util.Arrays;
import java.util.List;

/** The hooks installed on every client. */
public class HookRegistry {
    public static final List<ClassHook> hooks = Arrays.asList(
        new MinecraftHook(),
        new ItemStackHook(),
        new EffectRendererHook(),
        new EntityPlayerSPHook(),
        new ItemBowHook(),
        new SoundHook(),
        new KeyBindingHook(),
        new RenderManagerHook(),
        new RenderGlobalHook(),
        new PacketHook(),
        new BadlionHitboxesHook(),
        new NetworkPlayerInfoHook(),
        new PlayerControllerHook(),
        new RenderEntityItemHook(),
        new NametagHook(),
        new RendererLivingEntityHook(),
        new RenderPlayerScoreHook(),
        new NetHandlerPlayClientHook()
    );
}
