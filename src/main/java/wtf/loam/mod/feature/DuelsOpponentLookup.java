package wtf.loam.mod.feature;

import com.mojang.authlib.GameProfile;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.HypixelDataFetcher;
import wtf.loam.mod.api.PlayerCache;
import wtf.loam.mod.util.Utils;

/** Prints the Duels stats of every opponent, once, as soon as the tab list shows them. */
final class DuelsOpponentLookup {
    private final String mode;
    private boolean done;

    public DuelsOpponentLookup(String mode) {
        this.mode = mode;
    }

    public final void tick() {
        if (!this.done && !StringsKt.isBlank(LoamMod.INSTANCE.getConfig().getHypixelApiKey())) {
            EntityPlayerSP player = Utils.getMinecraft().thePlayer;
            if (player != null) {
                GameProfile gameProfile = player.getGameProfile();
                if (gameProfile != null) {
                    List<NetworkPlayerInfo> opponents = SequencesKt.toList(
                        SequencesKt.filterNot(
                            SequencesKt.filter(
                                Utils.withoutNpcs(Utils.getTabPlayers(Utils.getMinecraft())), it -> !Intrinsics.areEqual(it.getGameProfile(), gameProfile)
                            ),
                            it -> Utils.isTeammate(Utils.stripColors(it.getGameProfile().getName()))
                        )
                    );
                    if (opponents.isEmpty()) {
                        return;
                    }

                    this.done = true;

                    for (NetworkPlayerInfo playerInfo : opponents) {
                        String name = Utils.stripColors(playerInfo.getGameProfile().getName());
                        if (Utils.isNicked(playerInfo)) {
                            EntityPlayerSP self = Utils.getMinecraft().thePlayer;
                            if (self != null) {
                                self.addChatMessage(DuelsChatStats.INSTANCE.buildNickedMessage(name));
                            }
                        } else {
                            Utils.logErrors(
                                Utils.thenAcceptOnMainThread(PlayerCache.INSTANCE.get(playerInfo.getGameProfile().getId(), HypixelDataFetcher.INSTANCE), data -> {
                                    EntityPlayerSP self = Utils.getMinecraft().thePlayer;
                                    if (self != null) {
                                        self.addChatMessage(DuelsChatStats.INSTANCE.buildStatsMessage(name, data, this.mode));
                                    }

                                    return Unit.INSTANCE;
                                })
                            );
                        }
                    }
                }
            }
        }
    }
}
