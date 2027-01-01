package wtf.loam.mod.feature;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.util.TeamColor;
import wtf.loam.mod.util.Utils;

/** Colours the hitbox of a Bed Wars player like his team. */
public final class TeamHitboxColor {
    public static final TeamHitboxColor INSTANCE = new TeamHitboxColor();

    private TeamHitboxColor() {
    }

    public final Integer getTeamColor(EntityPlayer player) {
        if (LoamMod.INSTANCE.getGameDetector().isGameStarted() && LoamMod.INSTANCE.getConfig().isBedwarsHitboxes()) {
            WorldClient world = Utils.getMinecraft().theWorld;
            if (world != null) {
                Scoreboard scoreboard = world.getScoreboard();
                if (scoreboard != null) {
                    ScorePlayerTeam team = scoreboard.getPlayersTeam(player.getName());
                    if (team == null) {
                        return null;
                    }

                    TeamColor teamColor = TeamColor.Companion.fromGamePrefix(team);
                    if (teamColor == null) {
                        return null;
                    }

                    return teamColor.getRgb() | 0xFF000000;
                }
            }

            return null;
        } else {
            return null;
        }
    }
}
