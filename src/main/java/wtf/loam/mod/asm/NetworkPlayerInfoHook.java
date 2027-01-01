package wtf.loam.mod.asm;

import kotlin.Unit;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.util.ResourceLocation;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.GetLocationCapeEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches NetworkPlayerInfo.getLocationCape: a {@link GetLocationCapeEvent} can replace the cape of a player. */
public final class NetworkPlayerInfoHook extends ClassHook {
    public static final NetworkPlayerInfoHook.Companion companion = new NetworkPlayerInfoHook.Companion();

    public NetworkPlayerInfoHook() {
        super("net/minecraft/client/network/NetworkPlayerInfo");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // getLocationCape
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_178861_h()Lnet/minecraft/util/ResourceLocation;"));
        AsmDsl.hookReturn(
            methodNode.instructions,
            asm -> {
                asm.aload(0);
                asm.swap();
                asm.invokeStatic(
                    this.getCallbackOwner(),
                    "onGetLocationCape",
                    "(Lnet/minecraft/client/network/NetworkPlayerInfo;Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/util/ResourceLocation;"
                );
                return Unit.INSTANCE;
            }
        );
    }

    public static final ResourceLocation onGetLocationCape(NetworkPlayerInfo playerInfo, ResourceLocation cape) {
        return companion.onGetLocationCape(playerInfo, cape);
    }

    public static final class Companion {
        Companion() {
        }

        public final ResourceLocation onGetLocationCape(NetworkPlayerInfo playerInfo, ResourceLocation cape) {
            GetLocationCapeEvent event = new GetLocationCapeEvent(playerInfo, cape);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.getLoc();
        }
    }
}
