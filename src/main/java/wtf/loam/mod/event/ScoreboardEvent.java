package wtf.loam.mod.event;

import java.util.ArrayList;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;

/** Posted before the sidebar is drawn; its lines can be replaced. */
public final class ScoreboardEvent extends Event {
    private final Scoreboard scoreboard;
    private final ScoreObjective objective;
    private ArrayList<Score> lines;

    public ScoreboardEvent(Scoreboard scoreboard, ScoreObjective objective, ArrayList<Score> lines) {
        super(false);
        this.scoreboard = scoreboard;
        this.objective = objective;
        this.lines = lines;
    }

    public final Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    public final ScoreObjective getObjective() {
        return this.objective;
    }

    public final ArrayList<Score> getLines() {
        return this.lines;
    }

    public final void setLines(ArrayList<Score> value) {
        this.lines = value;
    }
}
