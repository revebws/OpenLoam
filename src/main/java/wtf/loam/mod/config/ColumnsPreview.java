package wtf.loam.mod.config;

import java.util.List;
import kotlin.Pair;

/** Draws a preview of the selected columns in the config screen. */
public interface ColumnsPreview {
    Pair<Integer, Integer> getSize(List<String> columns);

    void render(List<String> columns);
}
