package wtf.loam.mod.feature;

import net.minecraft.util.IChatComponent;
import wtf.loam.mod.event.RenderTabOverlayEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TabOverlayRenderedEvent;
import wtf.loam.mod.util.AccessorUtil;
import wtf.loam.mod.util.KotlinCompat;

/** Hides the header and footer of the tab list while it is drawn, then puts them back. */
public final class BetterTab {
    private Object heldHeader = NoHeldComponent.INSTANCE;
    private Object heldFooter = NoHeldComponent.INSTANCE;

    public final Object getHeldHeader() {
        return this.heldHeader;
    }

    public final void setHeldHeader(Object header) {
        this.heldHeader = header;
    }

    public final Object getHeldFooter() {
        return this.heldFooter;
    }

    public final void setHeldFooter(Object footer) {
        this.heldFooter = footer;
    }

    @Subscribe(priority = 1000)
    public final void onRenderTabOverlay(RenderTabOverlayEvent e) {
        try {
            if (FeatureContext.getConfig().isBetterTab()) {
                this.heldFooter = AccessorUtil.INSTANCE.getFooter().get(e.getOverlay());
                this.heldHeader = AccessorUtil.INSTANCE.getHeader().get(e.getOverlay());
                e.getOverlay().resetFooterHeader();
            }
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    @Subscribe
    public final void onTabOverlayRendered(TabOverlayRenderedEvent e) {
        if (this.heldHeader != NoHeldComponent.INSTANCE) {
            e.getOverlay().setHeader((IChatComponent)this.heldHeader);
            this.heldHeader = NoHeldComponent.INSTANCE;
        }

        if (this.heldFooter != NoHeldComponent.INSTANCE) {
            e.getOverlay().setFooter((IChatComponent)this.heldFooter);
            this.heldFooter = NoHeldComponent.INSTANCE;
        }
    }
}
