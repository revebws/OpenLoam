package wtf.loam.mod.feature.overlay.mode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import kotlin.collections.CollectionsKt;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import wtf.loam.mod.util.Utils;

/** Reads the visible lines of the sidebar scoreboard. */
public final class SidebarReader {
    private static final List<String> readLines() {
        WorldClient world = Utils.getMinecraft().theWorld;
        Scoreboard scoreboard = world != null ? world.getScoreboard() : null;
        // display slot 1 is the sidebar
        ScoreObjective scoreObjective = scoreboard != null ? scoreboard.getObjectiveInDisplaySlot(1) : null;
        if (scoreObjective == null) {
            return CollectionsKt.emptyList();
        }

        Collection<Score> sortedScores = scoreboard.getSortedScores(scoreObjective);
        List<String> lines = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(sortedScores, 10));

        for (Score score : sortedScores) {
            ScorePlayerTeam scorePlayerTeam = scoreboard.getPlayersTeam(score.getPlayerName());
            CharSequence text = Utils.stripColors(ScorePlayerTeam.formatPlayerName(scorePlayerTeam, score.getPlayerName()));
            StringBuilder visibleText = new StringBuilder();
            int index = 0;

            for (int length = text.length(); index < length; index++) {
                char character = text.charAt(index);
                if (Utils.getMinecraft().fontRendererObj.getCharWidth(character) != 0) {
                    visibleText.append(character);
                }
            }

            lines.add(visibleText.toString());
        }

        return lines;
    }

    public static final List<String> getLines() {
        return readLines();
    }
}
