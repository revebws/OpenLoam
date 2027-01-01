package wtf.loam.mod.asm;

import java.util.NoSuchElementException;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.Packet;
import net.minecraft.network.play.INetHandlerPlayClient;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.ReceivePacketEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.Utils;

/**
 * Patches processPacket of every packet sent by the server in game: posts a cancellable {@link SendPacketEvent}, then a
 * {@link ReceivePacketEvent} which can also replace the packet.
 */
public final class PacketHook extends ClassHook {
    public static final PacketHook.Companion companion = new PacketHook.Companion();

    public PacketHook() {
        super(
            "net/minecraft/network/play/server/S00PacketKeepAlive",
            "net/minecraft/network/play/server/S01PacketJoinGame",
            "net/minecraft/network/play/server/S02PacketChat",
            "net/minecraft/network/play/server/S03PacketTimeUpdate",
            "net/minecraft/network/play/server/S04PacketEntityEquipment",
            "net/minecraft/network/play/server/S05PacketSpawnPosition",
            "net/minecraft/network/play/server/S06PacketUpdateHealth",
            "net/minecraft/network/play/server/S07PacketRespawn",
            "net/minecraft/network/play/server/S08PacketPlayerPosLook",
            "net/minecraft/network/play/server/S09PacketHeldItemChange",
            "net/minecraft/network/play/server/S0APacketUseBed",
            "net/minecraft/network/play/server/S0BPacketAnimation",
            "net/minecraft/network/play/server/S0CPacketSpawnPlayer",
            "net/minecraft/network/play/server/S0DPacketCollectItem",
            "net/minecraft/network/play/server/S0EPacketSpawnObject",
            "net/minecraft/network/play/server/S0FPacketSpawnMob",
            "net/minecraft/network/play/server/S10PacketSpawnPainting",
            "net/minecraft/network/play/server/S11PacketSpawnExperienceOrb",
            "net/minecraft/network/play/server/S12PacketEntityVelocity",
            "net/minecraft/network/play/server/S13PacketDestroyEntities",
            "net/minecraft/network/play/server/S14PacketEntity",
            "net/minecraft/network/play/server/S18PacketEntityTeleport",
            "net/minecraft/network/play/server/S19PacketEntityHeadLook",
            "net/minecraft/network/play/server/S19PacketEntityStatus",
            "net/minecraft/network/play/server/S1BPacketEntityAttach",
            "net/minecraft/network/play/server/S1CPacketEntityMetadata",
            "net/minecraft/network/play/server/S1DPacketEntityEffect",
            "net/minecraft/network/play/server/S1EPacketRemoveEntityEffect",
            "net/minecraft/network/play/server/S1FPacketSetExperience",
            "net/minecraft/network/play/server/S20PacketEntityProperties",
            "net/minecraft/network/play/server/S21PacketChunkData",
            "net/minecraft/network/play/server/S22PacketMultiBlockChange",
            "net/minecraft/network/play/server/S23PacketBlockChange",
            "net/minecraft/network/play/server/S24PacketBlockAction",
            "net/minecraft/network/play/server/S25PacketBlockBreakAnim",
            "net/minecraft/network/play/server/S26PacketMapChunkBulk",
            "net/minecraft/network/play/server/S27PacketExplosion",
            "net/minecraft/network/play/server/S28PacketEffect",
            "net/minecraft/network/play/server/S29PacketSoundEffect",
            "net/minecraft/network/play/server/S2APacketParticles",
            "net/minecraft/network/play/server/S2BPacketChangeGameState",
            "net/minecraft/network/play/server/S2CPacketSpawnGlobalEntity",
            "net/minecraft/network/play/server/S2DPacketOpenWindow",
            "net/minecraft/network/play/server/S2EPacketCloseWindow",
            "net/minecraft/network/play/server/S2FPacketSetSlot",
            "net/minecraft/network/play/server/S30PacketWindowItems",
            "net/minecraft/network/play/server/S31PacketWindowProperty",
            "net/minecraft/network/play/server/S32PacketConfirmTransaction",
            "net/minecraft/network/play/server/S33PacketUpdateSign",
            "net/minecraft/network/play/server/S34PacketMaps",
            "net/minecraft/network/play/server/S35PacketUpdateTileEntity",
            "net/minecraft/network/play/server/S36PacketSignEditorOpen",
            "net/minecraft/network/play/server/S37PacketStatistics",
            "net/minecraft/network/play/server/S38PacketPlayerListItem",
            "net/minecraft/network/play/server/S39PacketPlayerAbilities",
            "net/minecraft/network/play/server/S3APacketTabComplete",
            "net/minecraft/network/play/server/S3BPacketScoreboardObjective",
            "net/minecraft/network/play/server/S3CPacketUpdateScore",
            "net/minecraft/network/play/server/S3DPacketDisplayScoreboard",
            "net/minecraft/network/play/server/S3EPacketTeams",
            "net/minecraft/network/play/server/S3FPacketCustomPayload",
            "net/minecraft/network/play/server/S40PacketDisconnect",
            "net/minecraft/network/play/server/S41PacketServerDifficulty",
            "net/minecraft/network/play/server/S42PacketCombatEvent",
            "net/minecraft/network/play/server/S43PacketCamera",
            "net/minecraft/network/play/server/S44PacketWorldBorder",
            "net/minecraft/network/play/server/S45PacketTitle",
            "net/minecraft/network/play/server/S46PacketSetCompressionLevel",
            "net/minecraft/network/play/server/S47PacketPlayerListHeaderFooter",
            "net/minecraft/network/play/server/S48PacketResourcePackSend",
            "net/minecraft/network/play/server/S49PacketUpdateEntityNBT"
        );
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        MethodNode processPacket = null;
        boolean found = false;

        for (MethodNode methodNode : cn.methods) {
            if (Intrinsics.areEqual(methodNode.desc, "(Lnet/minecraft/network/play/INetHandlerPlayClient;)V")) {
                if (found) {
                    throw new IllegalArgumentException("Collection contains more than one matching element.");
                }

                processPacket = methodNode;
                found = true;
            }
        }

        if (!found) {
            throw new NoSuchElementException("Collection contains no element matching the predicate.");
        }

        processPacket.instructions
            .insert(
                AsmDsl.buildInsns(
                    asm -> {
                        // packet = onProcessPacket(handler, this); if (packet == null) return; this = (ThisPacket)packet;
                        asm.aload(1);
                        asm.aload(0);
                        asm.invokeStatic(
                            Type.getInternalName(PacketHook.class),
                            "onProcessPacket",
                            "(Lnet/minecraft/network/play/INetHandlerPlayClient;Lnet/minecraft/network/Packet;)Lnet/minecraft/network/Packet;"
                        );
                        asm.dup();
                        LabelNode notCancelled = new LabelNode();
                        asm.ifnonnull(notCancelled);
                        asm.pop();
                        asm.returnVoid();
                        asm.addInsn(notCancelled);
                        asm.frameSame1("net/minecraft/network/Packet");
                        asm.checkCast(cn.name);
                        asm.astore(0);
                        return Unit.INSTANCE;
                    }
                )
            );
    }

    public static final Packet<?> onProcessPacket(INetHandlerPlayClient handler, Packet<?> packet) {
        return companion.onProcessPacket(handler, packet);
    }

    public static final class Companion {
        Companion() {
        }

        public final Packet<?> onProcessPacket(INetHandlerPlayClient handler, Packet<?> packet) {
            if (Utils.getMinecraft().isCallingFromMinecraftThread()) {
                PreReceivePacketEvent cancelEvent = new PreReceivePacketEvent((NetHandlerPlayClient)handler, packet);
                LoamMod.INSTANCE.getEventBus().post(cancelEvent);
                if (cancelEvent.isCancelled()) {
                    return null;
                }

                ReceivePacketEvent replaceEvent = new ReceivePacketEvent((NetHandlerPlayClient)handler, packet);
                LoamMod.INSTANCE.getEventBus().post(replaceEvent);
                return replaceEvent.isCancelled() ? null : replaceEvent.getPacket();
            } else {
                return packet;
            }
        }
    }
}
