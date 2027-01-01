package wtf.loam.mod;

import kotlin.KotlinNothingValueException;
import kotlin.ResultKt;
import kotlin.Unit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wtf.loam.mod.config.ConfigManager;
import wtf.loam.mod.platform.Platform;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** Logger and start-up of the mod. */
public final class Loam {
    private static final Logger logger;

    public static final Logger getLogger() {
        return logger;
    }

    public static final void initialize(Platform platform) {
        Utils.getMinecraft().addScheduledTask(() -> {
            Object result;
            try {
                ConfigManager.INSTANCE.loadConfig();
                LoamMod.INSTANCE.initialize(platform);
                result = Unit.INSTANCE;
            } catch (Throwable e) {
                result = ResultKt.createFailure(e);
            }

            Throwable failure = KotlinCompat.exceptionOrNull(result);
            if (failure != null) {
                platform.failInitialization(failure);
                throw new KotlinNothingValueException();
            }
        });
    }

    static {
        logger = LogManager.getLogger("Loam");
    }
}
