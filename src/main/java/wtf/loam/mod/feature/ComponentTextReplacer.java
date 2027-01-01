package wtf.loam.mod.feature;

import java.util.List;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent.Action;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

/** Copies a chat component tree with new texts, given in depth-first order, and replaces the ranks in the hover texts. */
final class ComponentTextReplacer {
    private final List<String> texts;
    private boolean changed;
    private int nextIndex;

    public ComponentTextReplacer(List<String> texts, boolean changed) {
        this.texts = texts;
        this.changed = changed;
    }

    public final boolean isChanged() {
        return this.changed;
    }

    public final void setChanged(boolean changed) {
        this.changed = changed;
    }

    public final IChatComponent replace(IChatComponent component) {
        String newText = this.texts.get(this.nextIndex++);
        IChatComponent copy;
        if (component instanceof ChatComponentText) {
            copy = new ChatComponentText(newText);
        } else {
            copy = component.createCopy();
            copy.getSiblings().clear();
        }

        copy.setChatStyle(component.getChatStyle().createShallowCopy());
        HoverEvent hoverEvent = component.getChatStyle().getChatHoverEvent();
        if ((hoverEvent != null ? hoverEvent.getAction() : null) == Action.SHOW_TEXT) {
            IChatComponent newHoverText = CustomRanks.replaceRanks(CustomRanks.INSTANCE, hoverEvent.getValue());
            if (newHoverText != null) {
                copy.getChatStyle().setChatHoverEvent(new HoverEvent(hoverEvent.getAction(), newHoverText));
                this.changed = true;
            }
        }

        for (IChatComponent sibling : component.getSiblings()) {
            copy.appendSibling(this.replace(sibling));
        }

        return copy;
    }
}
