package wtf.loam.mod.feature;

import java.util.List;
import kotlin.collections.CollectionsKt;

/** Particles and dropped items hidden by the Duels performance option. */
public final class DuelsHiddenEffects {
    private static final List<String> hiddenParticles = CollectionsKt.listOf(
        "splash",
        "spell",
        "mobSpell",
        "mobSpellAmbient",
        "witchMagic",
        "note",
        "lava",
        "heart",
        "reddust",
        "slime",
        "heart",
        "largesmoke",
        "explode",
        "flame",
        "happyVillager"
    );
    private static final List<String> hiddenItems = CollectionsKt.listOf(
        "tile.blockDiamond",
        "tile.blockIron",
        "tile.blockGold",
        "tile.blockRedstone",
        "tile.blockCoal",
        "item.bone",
        "item.diamond",
        "item.ingotGold",
        "item.goldNugget",
        "item.slimeball",
        "item.pumpkinPie",
        "tile.blockLapis"
    );

    public static final List<String> getHiddenItems() {
        return hiddenItems;
    }

    public static final List<String> getHiddenParticles() {
        return hiddenParticles;
    }
}
