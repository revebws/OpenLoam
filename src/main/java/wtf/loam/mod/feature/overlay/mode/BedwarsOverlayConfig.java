package wtf.loam.mod.feature.overlay.mode;

import java.util.List;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.HypixelData;
import wtf.loam.mod.feature.overlay.OverlayColumn;
import wtf.loam.mod.feature.overlay.OverlayConfig;
import wtf.loam.mod.feature.overlay.OverlayElement;
import wtf.loam.mod.feature.overlay.PlayerData;
import wtf.loam.mod.feature.overlay.TextElement;
import wtf.loam.mod.util.AccessorUtil;
import wtf.loam.mod.util.GeneratorState;
import wtf.loam.mod.util.GeneratorTimers;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** Bed Wars overlay config that adds generator timers and the first line of the tab footer. */
public final class BedwarsOverlayConfig implements OverlayConfig {
    private final OverlayConfig modeConfig;
    final BedwarsSession session;

    BedwarsOverlayConfig(OverlayConfig modeConfig, BedwarsSession session) {
        this.session = session;
        this.modeConfig = modeConfig;
    }

    @Override
    public List<OverlayElement> getHeader() {
        if (!LoamMod.INSTANCE.getConfig().isShowTimers()) {
            return CollectionsKt.emptyList();
        }

        if (this.session.game == null) {
            return CollectionsKt.emptyList();
        }

        GeneratorTimers generatorTimers = this.session.getGame().getTimers();
        if (generatorTimers == null) {
            return CollectionsKt.emptyList();
        }

        GeneratorState generatorState = GeneratorTimers.getStateWithDefaults(generatorTimers, 0L, 1, null);
        String timersText = LoamMod.INSTANCE.getConfig().isCompactTimers()
            ? "§aE(§f"
                + generatorState.getEmeraldCount()
                + "§a): §7"
                + generatorState.getEmeraldTimer()
                + " §bD(§f"
                + generatorState.getDiamondCount()
                + "§b): §7"
                + generatorState.getDiamondTimer()
            : "§aEmeralds (§f"
                + generatorState.getEmeraldCount()
                + "§a): §7"
                + generatorState.getEmeraldTimer()
                + "  §bDiamonds (§f"
                + generatorState.getDiamondCount()
                + "§b): §7"
                + generatorState.getDiamondTimer();
        return CollectionsKt.listOf(new TextElement(timersText, -1));
    }

    @Override
    public List<OverlayElement> getFooter() {
        if (this.session.game == null) {
            return CollectionsKt.emptyList();
        }

        IChatComponent footer;
        if (LoamMod.INSTANCE.getConfig().isBetterTab()) {
            Object betterTabFooter = LoamMod.INSTANCE.getMiscFeatures().getBetterTab().getHeldFooter();
            footer = betterTabFooter instanceof IChatComponent ? (IChatComponent)betterTabFooter : null;
        } else {
            Object result;
            try {
                Object vanillaFooter = AccessorUtil.INSTANCE.getFooter().get(Utils.getMinecraft().ingameGUI.getTabList());
                result = vanillaFooter instanceof IChatComponent ? vanillaFooter : null;
            } catch (Throwable throwable) {
                result = ResultKt.createFailure(throwable);
            }

            footer = (IChatComponent)(KotlinCompat.isFailure(result) ? null : result);
        }

        String formattedText = footer != null ? footer.getFormattedText() : null;
        String firstLine = formattedText != null ? KotlinCompat.substringBefore(formattedText, '\n') : null;
        return firstLine == null || firstLine.length() == 0 ? CollectionsKt.emptyList() : CollectionsKt.listOf(new TextElement(firstLine, -1));
    }

    @Override
    public List<OverlayElement> getCompactHeader() {
        return this.getHeader();
    }

    @Override
    public List<OverlayColumn> getColumns() {
        return this.modeConfig.getColumns();
    }

    @Override
    public List<OverlayElement> getCompactFooter() {
        return this.modeConfig.getCompactFooter();
    }

    @Override
    public String getNamePrefix(HypixelData hypixel) {
        return this.modeConfig.getNamePrefix(hypixel);
    }

    @Override
    public OverlayElement getCompactStat(PlayerData p) {
        return this.modeConfig.getCompactStat(p);
    }

    @Override
    public OverlayElement getCompactSuffix(PlayerData p, OverlayMode mode) {
        return this.modeConfig.getCompactSuffix(p, mode);
    }
}
