package wtf.loam.mod.event;

import kotlin.jvm.internal.Intrinsics;
import net.minecraft.entity.player.EntityPlayer;

/** Lets subscribers choose the color of the score shown below a nametag. */
public final class ScoreNametagColorOverrideEvent extends Event {
    private final EntityPlayer player;
    private final int score;
    private Integer color;

    public ScoreNametagColorOverrideEvent(EntityPlayer player, int score, Integer color) {
        super(false);
        this.player = player;
        this.score = score;
        this.color = color;
    }

    public final EntityPlayer getPlayer() {
        return this.player;
    }

    public final int getScore() {
        return this.score;
    }

    public final Integer getColor() {
        return this.color;
    }

    public final void setColor(Integer color) {
        this.color = color;
    }

    public final EntityPlayer component1() {
        return this.player;
    }

    public final int component2() {
        return this.score;
    }

    public final Integer component3() {
        return this.color;
    }

    public final ScoreNametagColorOverrideEvent copy(EntityPlayer player, int score, Integer color) {
        return new ScoreNametagColorOverrideEvent(player, score, color);
    }

    public static ScoreNametagColorOverrideEvent copyWithDefaults(
        ScoreNametagColorOverrideEvent event, EntityPlayer player, int score, Integer color, int mask, Object marker
    ) {
        if ((mask & 1) != 0) {
            player = event.player;
        }

        if ((mask & 2) != 0) {
            score = event.score;
        }

        if ((mask & 4) != 0) {
            color = event.color;
        }

        return event.copy(player, score, color);
    }

    @Override
    public String toString() {
        return "ScoreNametagColorOverrideEvent(player=" + this.player + ", score=" + this.score + ", color=" + this.color + ')';
    }

    @Override
    public int hashCode() {
        return (this.player.hashCode() * 31 + Integer.hashCode(this.score)) * 31 + (this.color == null ? 0 : this.color.hashCode());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof ScoreNametagColorOverrideEvent)) {
            return false;
        }

        ScoreNametagColorOverrideEvent other = (ScoreNametagColorOverrideEvent)obj;
        return Intrinsics.areEqual(this.player, other.player)
            && this.score == other.score
            && Intrinsics.areEqual(this.color, other.color);
    }
}
