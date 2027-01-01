package wtf.loam.mod.config.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.LineMetrics;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.io.CloseableKt;
import net.minecraft.client.renderer.texture.TextureUtil;
import wtf.loam.mod.Loam;
import wtf.loam.mod.render.MaterialIcons;
import wtf.loam.mod.util.KotlinCompat;

/** Material Design icons rasterized to one texture per name and size. */
final class IconFont {
    public static final IconFont INSTANCE = new IconFont();
    private static final Font font;
    private static final HashMap<Pair<String, Integer>, Integer> textures;

    private IconFont() {
    }

    public final Integer getTexture(String name, int size) {
        Pair<String, Integer> key = TuplesKt.to(name, size);
        Integer texture = textures.get(key);
        if (texture == null) {
            texture = INSTANCE.createTexture(name, size);
            textures.put(key, texture);
        }

        return texture;
    }

    private final Integer createTexture(String name, int size) {
        String glyph = MaterialIcons.getGlyph(name).orElse(null);
        if (glyph == null) {
            return null;
        }

        if (font != null) {
            Font sizedFont = font.deriveFont((float)size);
            if (sizedFont != null) {
                BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = image.createGraphics();
                graphics.setFont(sizedFont);
                graphics.setColor(Color.WHITE);
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
                float advance = sizedFont.createGlyphVector(graphics.getFontRenderContext(), glyph).getGlyphMetrics(0).getAdvance();
                LineMetrics metrics = sizedFont.getLineMetrics(glyph, graphics.getFontRenderContext());
                graphics.drawString(
                    glyph, (size - advance) / 2.0F, (size - metrics.getAscent() - metrics.getDescent()) / 2.0F + metrics.getAscent()
                );
                graphics.dispose();
                int texture = TextureUtil.glGenTextures();
                TextureUtil.uploadTextureImageAllocate(texture, image, false, true);
                return texture;
            }
        }

        return null;
    }

    static {
        Object result;
        try {
            InputStream inputStream = UiRenderer.class.getResourceAsStream("/assets/loam/materialdesignicons-webfont.ttf");
            Throwable cause = null;

            Font loadedFont;
            try {
                loadedFont = Font.createFont(Font.TRUETYPE_FONT, inputStream);
            } catch (Throwable e) {
                cause = e;
                throw e;
            } finally {
                CloseableKt.closeFinally(inputStream, cause);
            }

            result = loadedFont;
        } catch (Throwable e) {
            result = ResultKt.createFailure(e);
        }

        Throwable failure = KotlinCompat.exceptionOrNull(result);
        if (failure != null) {
            Loam.getLogger().error("Could not load icon font", failure);
        }

        font = (Font)(KotlinCompat.isFailure(result) ? null : result);
        textures = new HashMap<>();
    }
}
