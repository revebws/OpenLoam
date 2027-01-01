package wtf.loam.mod.feature;

import wtf.loam.mod.util.TeamColor;

/** A Bedwars player who left the game and can still come back until the given time. */
final class DisconnectedPlayer {
    private final String name;
    private TeamColor team;
    private final long expiresAt;
    private boolean reconnected;

    public DisconnectedPlayer(String name, TeamColor team, long expiresAt, boolean reconnected) {
        this.name = name;
        this.team = team;
        this.expiresAt = expiresAt;
        this.reconnected = reconnected;
    }

    public final String getName() {
        return this.name;
    }

    public final TeamColor getTeam() {
        return this.team;
    }

    public final void setTeam(TeamColor team) {
        this.team = team;
    }

    public final long getExpiresAt() {
        return this.expiresAt;
    }

    public final boolean isReconnected() {
        return this.reconnected;
    }

    public final void setReconnected(boolean reconnected) {
        this.reconnected = reconnected;
    }
}
