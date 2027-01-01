package wtf.loam.mod.util;

import net.minecraft.util.IChatComponent;

/** Decides which chat messages are hidden. */
public interface ChatFilter {
    boolean shouldHide(IChatComponent component, String unformatted);
}
