package wtf.loam.mod.event.invoke;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import wtf.loam.mod.util.KotlinCompat;

/** Ways to get a method handle lookup with private access, by Java version. */
public enum JavaVersion {
    JAVA_8 {
        @Override
        public Function1<Class<?>, Lookup> createLookupProvider() {
            try {
                Field field = Lookup.class.getDeclaredField("allowedModes");
                field.setAccessible(true);
                return it -> {
                    try {
                        Lookup lookup = MethodHandles.lookup();
                        field.setInt(lookup, -1);
                        return lookup.in(it);
                    } catch (Exception checked) {
                        throw KotlinCompat.rethrow(checked);
                    }
                };
            } catch (Exception checked) {
                throw KotlinCompat.rethrow(checked);
            }
        }
    },
    JAVA_9 {
        @Override
        public Function1<Class<?>, Lookup> createLookupProvider() {
            try {
                Lookup lookup = MethodHandles.lookup();
                MethodType methodType = MethodType.methodType(Lookup.class, Class.class, Lookup.class);
                MethodHandle methodHandle = lookup.findStatic(MethodHandles.class, "privateLookupIn", methodType);
                return it -> {
                    try {
                        return (Lookup)methodHandle.invokeExact(it, lookup);
                    } catch (Throwable checked) {
                        throw KotlinCompat.rethrow(checked);
                    }
                };
            } catch (Throwable checked) {
                throw KotlinCompat.rethrow(checked);
            }
        }
    };

    private static final JavaVersion[] values = createValues();
    private static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(values);

    public abstract Function1<Class<?>, Lookup> createLookupProvider();

    public static EnumEntries<JavaVersion> getEnumEntries() {
        return enumEntries;
    }

    private static final JavaVersion[] createValues() {
        return new JavaVersion[]{JAVA_8, JAVA_9};
    }
}
