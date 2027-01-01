package wtf.loam.mod.feature;

import wtf.loam.mod.util.TeamColor;

/** Combined stats of a Bedwars team; ws is the best winstreak, known and nicked are player counts. */
final class TeamStats {
    private final TeamColor team;
    private final int stars;
    private final double fkdr;
    private final int ws;
    private final int known;
    private final int nicked;

    public TeamStats(TeamColor team, int stars, double fkdr, int ws, int known, int nicked) {
        this.team = team;
        this.stars = stars;
        this.fkdr = fkdr;
        this.ws = ws;
        this.known = known;
        this.nicked = nicked;
    }

    public final TeamColor getTeam() {
        return this.team;
    }

    public final int getStars() {
        return this.stars;
    }

    public final double getFkdr() {
        return this.fkdr;
    }

    public final int getWs() {
        return this.ws;
    }

    public final int getKnown() {
        return this.known;
    }

    public final int getNicked() {
        return this.nicked;
    }

    public final TeamColor component1() {
        return this.team;
    }

    public final int component2() {
        return this.stars;
    }

    public final double component3() {
        return this.fkdr;
    }

    public final int component4() {
        return this.ws;
    }

    public final int component5() {
        return this.known;
    }

    public final int component6() {
        return this.nicked;
    }

    public final TeamStats copy(TeamColor team, int stars, double fkdr, int ws, int known, int nicked) {
        return new TeamStats(team, stars, fkdr, ws, known, nicked);
    }

    public static TeamStats copyWithDefaults(
        TeamStats teamStats, TeamColor team, int stars, double fkdr, int ws, int known, int nicked, int mask, Object unused
    ) {
        if ((mask & 1) != 0) {
            team = teamStats.team;
        }

        if ((mask & 2) != 0) {
            stars = teamStats.stars;
        }

        if ((mask & 4) != 0) {
            fkdr = teamStats.fkdr;
        }

        if ((mask & 8) != 0) {
            ws = teamStats.ws;
        }

        if ((mask & 16) != 0) {
            known = teamStats.known;
        }

        if ((mask & 32) != 0) {
            nicked = teamStats.nicked;
        }

        return teamStats.copy(team, stars, fkdr, ws, known, nicked);
    }

    @Override
    public String toString() {
        return "TeamStats(team="
            + this.team
            + ", stars="
            + this.stars
            + ", fkdr="
            + this.fkdr
            + ", ws="
            + this.ws
            + ", known="
            + this.known
            + ", nicked="
            + this.nicked
            + ')';
    }

    @Override
    public int hashCode() {
        int result = this.team.hashCode();
        result = result * 31 + Integer.hashCode(this.stars);
        result = result * 31 + Double.hashCode(this.fkdr);
        result = result * 31 + Integer.hashCode(this.ws);
        result = result * 31 + Integer.hashCode(this.known);
        return result * 31 + Integer.hashCode(this.nicked);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof TeamStats)) {
            return false;
        }

        TeamStats teamStats = (TeamStats)other;
        return this.team == teamStats.team
            && this.stars == teamStats.stars
            && Double.compare(this.fkdr, teamStats.fkdr) == 0
            && this.ws == teamStats.ws
            && this.known == teamStats.known
            && this.nicked == teamStats.nicked;
    }
}
