package wtf.loam.mod.feature.overlay;

import java.util.List;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import wtf.loam.mod.util.Utils;

/** Draws a list of tags on one line. */
public final class TagsElement implements OverlayElement {
    public static final TagsElementCompanion companion = new TagsElementCompanion();
    private final List<Tag> tags;
    private final int width;
    public static final int TAG_GAP = 3;
    public static final int ICON_GAP = 1;

    public TagsElement(List<Tag> tags) {
        this.tags = tags;
        int tagsWidth = 0;

        for (Tag tag : this.tags) {
            tagsWidth += tag.getWidth();
        }

        this.width = tagsWidth + RangesKt.coerceAtLeast((this.tags.size() - 1) * TAG_GAP, 0);
    }

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public void render(float x, float y, int width) {
        TextRenderState.setupTextRendering();
        float tagX = x;

        for (Tag tag : this.tags) {
            if (tag.getTexture() != null) {
                GlStateManager.color(
                    (tag.getColor() >> 16 & 0xFF) / 255.0F,
                    (tag.getColor() >> 8 & 0xFF) / 255.0F,
                    (tag.getColor() & 0xFF) / 255.0F,
                    (tag.getColor() >> 24 & 0xFF) / 255.0F
                );
                GlStateManager.bindTexture(tag.getTexture());
                Gui.drawScaledCustomSizeModalRect((int)tagX, (int)y, 0.0F, 0.0F, 1, 1, 8, 8, 1.0F, 1.0F);
                tagX += 8;
                if (tag.getLabel() != null) {
                    tagX += ICON_GAP;
                }
            }

            if (tag.getLabel() != null) {
                Utils.getMinecraft().fontRendererObj.drawStringWithShadow(tag.getLabel(), tagX, y, tag.getColor());
                tagX += Utils.getMinecraft().fontRendererObj.getStringWidth(tag.getLabel());
            }

            tagX += TAG_GAP;
        }
    }
}
