package wtf.loam.mod.feature.overlay;

import kotlin.jvm.internal.Intrinsics;
import wtf.loam.mod.util.Utils;

/** A small label with an optional icon. */
public final class Tag {
    private final Integer texture;
    private final String label;
    private final int color;

    public Tag(Integer texture, String label, int color) {
        this.texture = texture;
        this.label = label;
        this.color = color;
    }

    public final Integer getTexture() {
        return this.texture;
    }

    public final String getLabel() {
        return this.label;
    }

    public final int getColor() {
        return this.color;
    }

    public final int getWidth() {
        int width = 0;
        if (this.texture != null) {
            width += 8;
        }

        if (this.label != null) {
            width += Utils.getMinecraft().fontRendererObj.getStringWidth(this.label);
        }

        if (this.texture != null && this.label != null) {
            width++;
        }

        return width;
    }

    public final Integer component1() {
        return this.texture;
    }

    public final String component2() {
        return this.label;
    }

    public final int component3() {
        return this.color;
    }

    public final Tag copy(Integer texture, String label, int color) {
        return new Tag(texture, label, color);
    }

    public static Tag copyWithDefaults(Tag tag, Integer texture, String label, int color, int mask, Object unused) {
        if ((mask & 1) != 0) {
            texture = tag.texture;
        }

        if ((mask & 2) != 0) {
            label = tag.label;
        }

        if ((mask & 4) != 0) {
            color = tag.color;
        }

        return tag.copy(texture, label, color);
    }

    @Override
    public String toString() {
        return "Tag(texture=" + this.texture + ", label=" + this.label + ", color=" + this.color + ')';
    }

    @Override
    public int hashCode() {
        return ((this.texture == null ? 0 : this.texture.hashCode()) * 31 + (this.label == null ? 0 : this.label.hashCode())) * 31 + Integer.hashCode(this.color);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof Tag)) {
            return false;
        }

        Tag tag = (Tag)other;
        return Intrinsics.areEqual(this.texture, tag.texture) && Intrinsics.areEqual(this.label, tag.label) && this.color == tag.color;
    }
}
