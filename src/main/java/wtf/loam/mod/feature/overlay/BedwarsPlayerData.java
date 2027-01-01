package wtf.loam.mod.feature.overlay;

import wtf.loam.mod.util.TeamColor;

/** Bedwars-specific data of a player: the team they play in. */
public final class BedwarsPlayerData implements ModePlayerData {
    private final TeamColor team;

    public BedwarsPlayerData(TeamColor team) {
        this.team = team;
    }

    public final TeamColor getTeam() {
        return this.team;
    }

    public final TeamColor component1() {
        return this.team;
    }

    public final BedwarsPlayerData copy(TeamColor team) {
        return new BedwarsPlayerData(team);
    }

    public static BedwarsPlayerData copyWithDefaults(BedwarsPlayerData bedwarsSession, TeamColor teamColor, int mask, Object unused) {
        if ((mask & 1) != 0) {
            teamColor = bedwarsSession.team;
        }

        return bedwarsSession.copy(teamColor);
    }

    @Override
    public String toString() {
        return "Bedwars(team=" + this.team + ')';
    }

    @Override
    public int hashCode() {
        return this.team.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof BedwarsPlayerData)) {
            return false;
        }

        return this.team == ((BedwarsPlayerData)other).team;
    }
}
