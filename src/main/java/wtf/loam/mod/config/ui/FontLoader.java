package wtf.loam.mod.config.ui;

import java.awt.Font;
import java.io.InputStream;
import kotlin.ResultKt;
import kotlin.io.CloseableKt;
import wtf.loam.mod.Loam;
import wtf.loam.mod.util.KotlinCompat;

/** Loads a bundled font, or a system font when that fails. */
final class FontLoader {
    public final Font loadFont(String resource) {
        Object result;
        try {
            InputStream inputStream = UiFont.class.getResourceAsStream(resource);
            Throwable cause = null;

            Font font;
            try {
                font = Font.createFont(Font.TRUETYPE_FONT, inputStream);
            } catch (Throwable e) {
                cause = e;
                throw e;
            } finally {
                CloseableKt.closeFinally(inputStream, cause);
            }

            result = font;
        } catch (Throwable e) {
            result = ResultKt.createFailure(e);
        }

        Throwable failure = KotlinCompat.exceptionOrNull(result);
        if (failure == null) {
            return (Font)result;
        }

        Loam.getLogger().error("Could not load font " + resource + ", falling back to SansSerif", failure);
        return new Font("SansSerif", Font.PLAIN, 12);
    }
}
