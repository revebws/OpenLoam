package wtf.loam.mod.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Objects;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureUtil;

/** Texture loaded from an image of the mod jar. */
public class ResourceTexture {
    private final int textureId = TextureUtil.glGenTextures();

    public ResourceTexture(String resource) {
        try {
            try (InputStream inputStream = Textures.class.getResourceAsStream(resource)) {
                Objects.requireNonNull(inputStream, "Texture not found: " + resource);
                BufferedImage bufferedImage = TextureUtil.readBufferedImage(inputStream);
                TextureUtil.uploadTextureImage(this.textureId, bufferedImage);
            }
        } catch (IOException ioException) {
            throw new UncheckedIOException(ioException);
        }
    }

    public void bind() {
        GlStateManager.bindTexture(this.textureId);
    }

    public int getTextureId() {
        return this.textureId;
    }
}
