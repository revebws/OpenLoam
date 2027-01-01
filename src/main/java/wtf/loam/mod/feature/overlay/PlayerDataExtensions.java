package wtf.loam.mod.feature.overlay;

import java.util.Comparator;
import java.util.UUID;
import kotlin.NoWhenBranchMatchedException;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function1;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.util.EnumChatFormatting;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.BedwarsTracker;
import wtf.loam.mod.util.FetchDone;
import wtf.loam.mod.util.FetchError;
import wtf.loam.mod.util.FetchPending;
import wtf.loam.mod.util.FetchState;
import wtf.loam.mod.util.FetchStates;
import wtf.loam.mod.util.Utils;

/** Helpers on player data: name suffix, tab list presence and sorting. */
public final class PlayerDataExtensions {
    public static final String getNameSuffix(PlayerData playerData) {
        StringBuilder builder = new StringBuilder();
        if (playerData.isNicked()) {
            builder.append("" + EnumChatFormatting.YELLOW + 'Ⓝ');
        }

        if (playerData.isAutoblockFlagged()) {
            builder.append("" + EnumChatFormatting.RED + '⚑');
        }

        String respawnStatus = BedwarsTracker.INSTANCE.getPlayerTimer(playerData.getName());
        if (respawnStatus != null) {
            if (builder.length() > 0) {
                builder.append(' ');
            }

            builder.append(EnumChatFormatting.RED + respawnStatus);
        }

        if (builder.length() != 0) {
            builder.insert(0, " ");
        }

        return builder.toString();
    }

    public static final boolean isInTabList(PlayerData playerData) {
        UUID uuid = playerData.getInGameUuid();
        if (uuid == null) {
            return false;
        }

        NetHandlerPlayClient netHandler = Utils.getMinecraft().getNetHandler();
        return (netHandler != null ? netHandler.getPlayerInfo(uuid) : null) != null;
    }

    public static final Comparator<PlayerData> createDataComparator(Comparator<HypixelData> comparator) {
        final Function1<PlayerData, Integer> fetchStateOrder = p -> {
            if (p.isNicked()) {
                return 0;
            }

            FetchState<HypixelData> fetchState = p.getHypixelData();
            if (fetchState instanceof FetchDone) {
                ((FetchDone<HypixelData>)fetchState).getValue();
                return 1;
            } else if (fetchState instanceof FetchError) {
                ((FetchError)fetchState).getError();
                return 3;
            } else if (fetchState instanceof FetchPending) {
                return 2;
            } else {
                throw new NoWhenBranchMatchedException();
            }
        };
        final Comparator fetchStateComparator = new Comparator() {
            @Override
            public final int compare(Object left, Object right) {
                Function1 order = fetchStateOrder;
                return ComparisonsKt.compareValues((Comparable)order.invoke(left), (Comparable)order.invoke(right));
            }
        };
        final Comparator dataComparator = ComparisonsKt.nullsLast(comparator);
        return new Comparator() {
            @Override
            public final int compare(Object left, Object right) {
                int result = fetchStateComparator.compare(left, right);
                return result != 0
                    ? result
                    : dataComparator.compare(
                        FetchStates.valueOrNull(((PlayerData)left).getHypixelData()), FetchStates.valueOrNull(((PlayerData)right).getHypixelData())
                    );
            }
        };
    }
}
