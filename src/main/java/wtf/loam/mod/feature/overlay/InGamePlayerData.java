package wtf.loam.mod.feature.overlay;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.network.NetworkPlayerInfo;
import wtf.loam.mod.feature.overlay.mode.GameSession;

/** What the current game session knows about a player of the tab list. */
public final class InGamePlayerData {
    private final NetworkPlayerInfo info;
    private final GameSession session;
    private final ModePlayerData mode;

    public InGamePlayerData(NetworkPlayerInfo info, GameSession session, ModePlayerData mode) {
        this.info = info;
        this.session = session;
        this.mode = mode;
    }

    public final NetworkPlayerInfo getInfo() {
        return this.info;
    }

    public final GameSession getSession() {
        return this.session;
    }

    public final ModePlayerData getMode() {
        return this.mode;
    }

    public final NetworkPlayerInfo component1() {
        return this.info;
    }

    public final GameSession component2() {
        return this.session;
    }

    public final ModePlayerData component3() {
        return this.mode;
    }

    public final InGamePlayerData copy(NetworkPlayerInfo info, GameSession session, ModePlayerData mode) {
        return new InGamePlayerData(info, session, mode);
    }

    public static InGamePlayerData copyWithDefaults(
        InGamePlayerData inGamePlayerData,
        NetworkPlayerInfo networkPlayerInfo,
        GameSession session,
        ModePlayerData mode,
        int mask,
        Object unused
    ) {
        if ((mask & 1) != 0) {
            networkPlayerInfo = inGamePlayerData.info;
        }

        if ((mask & 2) != 0) {
            session = inGamePlayerData.session;
        }

        if ((mask & 4) != 0) {
            mode = inGamePlayerData.mode;
        }

        return inGamePlayerData.copy(networkPlayerInfo, session, mode);
    }

    @Override
    public String toString() {
        return "InGamePlayerData(info=" + this.info + ", session=" + this.session + ", mode=" + this.mode + ')';
    }

    @Override
    public int hashCode() {
        return (this.info.hashCode() * 31 + this.session.hashCode()) * 31 + (this.mode == null ? 0 : this.mode.hashCode());
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof InGamePlayerData)) {
            return false;
        }

        InGamePlayerData inGamePlayerData = (InGamePlayerData)other;
        return Intrinsics.areEqual(this.info, inGamePlayerData.info)
            && Intrinsics.areEqual(this.session, inGamePlayerData.session)
            && Intrinsics.areEqual(this.mode, inGamePlayerData.mode);
    }
}
