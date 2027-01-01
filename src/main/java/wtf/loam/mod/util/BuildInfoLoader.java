package wtf.loam.mod.util;

import java.io.InputStream;
import java.util.Properties;
import kotlin.io.CloseableKt;
import kotlin.text.StringsKt;

/** Reads {@link BuildInfo} from the resources. */
public final class BuildInfoLoader {
    private static final BuildInfo buildInfo;

    public static final BuildInfo getBuildInfo() {
        return buildInfo;
    }

    static {
        try {
            Properties properties = new Properties();
            InputStream inputStream = BuildInfo.class.getResourceAsStream("/assets/loam/build-info.properties");
            if (inputStream != null) {
                Throwable throwable = null;

                try {
                    properties.load(inputStream);
                } catch (Throwable exception) {
                    throwable = exception;
                    throw exception;
                } finally {
                    CloseableKt.closeFinally(inputStream, throwable);
                }

                String debug = properties.getProperty("debug");
                Boolean develop = debug != null ? StringsKt.toBooleanStrictOrNull(debug) : null;
                buildInfo = new BuildInfo(develop != null ? develop : false, properties.getProperty("version"));
            } else {
                throw new IllegalStateException("build-info.properties not found".toString());
            }
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }
}
