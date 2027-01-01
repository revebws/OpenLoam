package wtf.loam.mod.asm;

import kotlin.Unit;
import net.minecraft.network.Packet;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.PreSendPacketEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches NetHandlerPlayClient.addToSendQueue: posts a {@link PacketSentEvent} for each packet to the server, which is not sent when cancelled. */
public final class NetHandlerPlayClientHook extends ClassHook {
    public static final NetHandlerPlayClientHook.Companion companion = new NetHandlerPlayClientHook.Companion();

    public NetHandlerPlayClientHook() {
        super("net/minecraft/client/network/NetHandlerPlayClient");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // addToSendQueue
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_147297_a(Lnet/minecraft/network/Packet;)V"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.aload(1);
            asm.invokeStatic(this.getCallbackOwner(), "onSendPacket", "(Lnet/minecraft/network/Packet;)Z");
            LabelNode notCancelled = new LabelNode();
            asm.ifeq(notCancelled);
            asm.returnVoid();
            asm.addInsn(notCancelled);
            asm.frameSame();
            return Unit.INSTANCE;
        }));
    }

    public static final boolean onSendPacket(Packet<?> packet) {
        return companion.onSendPacket(packet);
    }

    public static final class Companion {
        Companion() {
        }

        public final boolean onSendPacket(Packet<?> packet) {
            PreSendPacketEvent event = new PreSendPacketEvent(packet);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.isCancelled();
        }
    }
}
