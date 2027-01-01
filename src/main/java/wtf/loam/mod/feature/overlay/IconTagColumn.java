package wtf.loam.mod.feature.overlay;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import kotlin.collections.CollectionsKt;
import kotlin.text.StringsKt;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.CubelifyTag;
import wtf.loam.mod.feature.overlay.mode.OverlayMode;
import wtf.loam.mod.render.MaterialIcons;

/** Column showing the custom Cubelify tags of a player. */
public final class IconTagColumn implements OverlayColumn {
    private final String label;

    public IconTagColumn(String label) {
        this.label = label;
    }

    @Override
    public String getLabel() {
        return this.label;
    }

    private final Tag createTag(CubelifyTag cubelifyTag) {
        Integer iconTexture = null;
        if (LoamMod.INSTANCE.getConfig().isMdiIconRendering()) {
            String icon = cubelifyTag.getIcon();
            String iconName = icon != null ? StringsKt.removePrefix(icon, "mdi-") : null;
            Optional<Integer> texture = iconName != null ? MaterialIcons.getTexture(iconName) : null;
            iconTexture = texture != null ? texture.orElse(null) : null;
        }

        int color = cubelifyTag.getColor() | 0xFF000000;
        return new Tag(iconTexture, cubelifyTag.getText(), color);
    }

    public TagsElement createElement(PlayerData data, OverlayMode mode) {
        List<CubelifyTag> customTags = data.getCustomTags();
        List<Tag> tags = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(customTags, 10));

        for (CubelifyTag cubelifyTag : customTags) {
            tags.add(this.createTag(cubelifyTag));
        }

        return new TagsElement(tags);
    }
}
