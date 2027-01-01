package wtf.loam.mod.forge;

import net.minecraft.launchwrapper.IClassTransformer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wtf.loam.mod.asm.ClassTransformer;
import wtf.loam.mod.forge.asm.VanillaHudHook;
import wtf.loam.mod.platform.PlatformType;

/** Applies the class hooks when Forge loads a class. */
public class LoamTransformer extends ClassTransformer implements IClassTransformer {
    private static final Logger logger = LogManager.getLogger(LoamTransformer.class);

    public LoamTransformer() {
        super(PlatformType.Forge);
        this.registerHook(new VanillaHudHook());
    }

    public byte[] transform(String name, String transformedName, byte[] classBytes) {
        try {
            if (classBytes == null) {
                return null;
            }

            byte[] transformedBytes = super.transformClass(transformedName.replace('.', '/'), classBytes);
            return transformedBytes != null ? transformedBytes : classBytes;
        } catch (Throwable throwable) {
            logger.fatal("failed to transform {}", new Object[]{transformedName, throwable});
            FMLCommonHandler.instance().exitJava(1, false);
            return classBytes;
        }
    }
}
