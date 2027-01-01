package wtf.loam.mod.render;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.client.renderer.texture.TextureUtil;

/** Material Design icons by name, as font characters and as 24x24 textures. */
public final class MaterialIcons {
    private static final HashMap<String, String> glyphs = new HashMap<>();
    private static final HashMap<String, Integer> textures = new HashMap<>();
    private static Font font;

    public static void load() {
        loadGlyphs();

        try {
            try (InputStream inputStream = MaterialIcons.class.getResourceAsStream("/assets/loam/materialdesignicons-webfont.ttf")) {
                Objects.requireNonNull(inputStream, "materialdesignicons-webfont.ttf not found in resources");
                font = Font.createFont(Font.TRUETYPE_FONT, inputStream).deriveFont(24.0F);
            }
        } catch (IOException ioException) {
            throw new UncheckedIOException(ioException);
        } catch (FontFormatException fontFormatException) {
            throw new RuntimeException(fontFormatException);
        }
    }

    public static Optional<String> getGlyph(String name) {
        return Optional.ofNullable(glyphs.get(name));
    }

    public static Optional<Integer> getTexture(String name) {
        Integer cached = textures.get(name);
        if (cached != null) {
            return Optional.of(cached);
        }

        String glyph = glyphs.get(name);
        if (glyph == null) {
            return Optional.empty();
        }

        BufferedImage image = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setFont(font);
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        graphics.drawString(glyph, 0, graphics.getFontMetrics().getAscent());
        int texture = TextureUtil.glGenTextures();
        TextureUtil.uploadTextureImage(texture, image);
        textures.put(name, texture);
        return Optional.of(texture);
    }

    private static void loadGlyphs() {
        try (InputStream inputStream = MaterialIcons.class.getResourceAsStream("/assets/loam/materialdesignicons.txt")) {
            Objects.requireNonNull(inputStream, "materialdesignicons.txt not found in resources");

            try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = bufferedReader.readLine()) != null) {
                    String[] nameAndGlyph = line.split("=");
                    glyphs.put(nameAndGlyph[0], nameAndGlyph[1]);
                }
            }
        } catch (IOException ioException) {
            throw new UncheckedIOException(ioException);
        }
    }

    private MaterialIcons() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
