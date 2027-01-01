package wtf.loam.mod.event;

import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;

/** Posted before the vanilla tab list is drawn; cancelling hides it. */
public final class RenderTabOverlayEvent extends CancellableEvent {
    private final int width;
    private final Scoreboard scoreboard;
    private final ScoreObjective objective;
    private final GuiPlayerTabOverlay overlay;

    public RenderTabOverlayEvent(int width, Scoreboard scoreboard, ScoreObjective objective, GuiPlayerTabOverlay overlay) {
        super(false);
        this.width = width;
        this.scoreboard = scoreboard;
        this.objective = objective;
        this.overlay = overlay;
    }

    public final int getWidth() {
        return this.width;
    }

    public final Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    public final ScoreObjective getObjective() {
        return this.objective;
    }

    public final GuiPlayerTabOverlay getOverlay() {
        return this.overlay;
    }
}
