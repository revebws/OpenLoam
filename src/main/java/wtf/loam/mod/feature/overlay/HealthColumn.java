package wtf.loam.mod.feature.overlay;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.rule.NumericColumn;
import wtf.loam.mod.util.Utils;

/** Column showing the health that the server displays in the tab list. */
public final class HealthColumn implements OverlayColumn, NumericColumn {
    @Override
    public String getLabel() {
        return "HP";
    }

    private final int getHealth(NetworkPlayerInfo networkPlayerInfo) {
        WorldClient world = Utils.getMinecraft().theWorld;
        Scoreboard scoreboard = world != null ? world.getScoreboard() : null;
        // display slot 0 is the tab list
        ScoreObjective scoreObjective = scoreboard != null ? scoreboard.getObjectiveInDisplaySlot(0) : null;
        if (scoreObjective == null) {
            return 20;
        }

        return scoreboard.getValueFromObjective(networkPlayerInfo.getGameProfile().getName(), scoreObjective).getScorePoints();
    }

    @Override
    public Double getNumericValue(PlayerData p) {
        InGamePlayerData inGamePlayerData = p.getInGameData();
        return inGamePlayerData != null && inGamePlayerData.getSession().showsHealth() ? (double)this.getHealth(inGamePlayerData.getInfo()) : null;
    }

    @Override
    public OverlayElement createElement(PlayerData data, OverlayMode mode) {
        Double health = this.getNumericValue(data);
        if (health == null) {
            return new Spacer(0);
        }

        return NumberTextFactory.createWithDefaults(TextElement.numbers, health.doubleValue(), StatColors.INSTANCE.getHealthColors(), null, 4, null);
    }
}
