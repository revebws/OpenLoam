package wtf.loam.mod.util;

import java.util.Comparator;
import java.util.List;
import kotlin.Result;
import kotlin.collections.CollectionsKt;
import kotlin.io.encoding.Base64;
import kotlin.text.StringsKt;

/**
 * Kotlin constructs that have no direct Java equivalent (inline classes and
 * default arguments that depend on another argument).
 */
public final class KotlinCompat {
    private KotlinCompat() {
    }

    /**
     * Rethrows any exception without declaring it, as Kotlin does.
     * Usage: {@code throw KotlinCompat.rethrow(e);}
     */
    public static RuntimeException rethrow(Throwable throwable) {
        throw KotlinCompat.<RuntimeException>unchecked(throwable);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Throwable> T unchecked(Throwable throwable) throws T {
        throw (T) throwable;
    }

    /** {@code Result.exceptionOrNull()} on an unboxed result. */
    public static Throwable exceptionOrNull(Object result) {
        return result instanceof Result.Failure ? ((Result.Failure) result).exception : null;
    }

    public static boolean isFailure(Object result) {
        return result instanceof Result.Failure;
    }

    public static boolean isSuccess(Object result) {
        return !(result instanceof Result.Failure);
    }

    public static int ubyteHashCode(byte value) {
        return Byte.hashCode(value);
    }

    public static String ubyteToString(byte value) {
        return String.valueOf(value & 0xFF);
    }

    public static int lastIndexOf(CharSequence text, String part) {
        return StringsKt.lastIndexOf(text, part, StringsKt.getLastIndex(text), false);
    }

    public static String substringAfterLast(String text, String delimiter) {
        return StringsKt.substringAfterLast(text, delimiter, text);
    }

    public static String substringBefore(String text, char delimiter) {
        return StringsKt.substringBefore(text, delimiter, text);
    }

    public static <T> int binarySearch(List<? extends T> list, T element, Comparator<? super T> comparator) {
        return CollectionsKt.binarySearch(list, element, comparator, 0, list.size());
    }

    public static byte[] decode(Base64 base64, CharSequence source) {
        return base64.decode(source, 0, source.length());
    }
}
