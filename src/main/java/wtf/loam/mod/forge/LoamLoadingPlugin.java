package wtf.loam.mod.forge;

import java.lang.reflect.Field;
import java.util.Map;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin.SortingIndex;

/** Forge core mod: registers the class transformer and lifts the JCE key size limit. */
@SortingIndex(1001)
public class LoamLoadingPlugin implements IFMLLoadingPlugin {
    @Override
    public String[] getASMTransformerClass() {
        return new String[]{"wtf.loam.mod.forge.LoamTransformer"};
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }

    static {
        try {
            // old Java 8 builds restrict the key size of encryption algorithms
            Field field = Class.forName("javax.crypto.JceSecurity").getDeclaredField("isRestricted");
            field.setAccessible(true);
            field.set(null, false);
        } catch (Exception ignored) {
        }
    }
}
