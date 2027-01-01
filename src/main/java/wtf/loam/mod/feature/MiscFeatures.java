package wtf.loam.mod.feature;

import kotlin.collections.CollectionsKt;
import wtf.loam.mod.LoamMod;

/** Creates and registers the small standalone features. */
public final class MiscFeatures {
    private final BetterTab betterTab = new BetterTab();

    public MiscFeatures() {
        for (Object feature : CollectionsKt.listOf(
            new JumpBoostReminder(),
            new MiningFatigueNotifier(),
            new OutOfArrowsReminder(),
            new ParticleRemover(),
            new BowDropProtection(),
            new BowDistance(),
            this.betterTab,
            new OwnStepMuter(),
            new NickGenerator()
        )) {
            LoamMod.INSTANCE.getEventBus().register(feature);
        }
    }

    public final BetterTab getBetterTab() {
        return this.betterTab;
    }
}
