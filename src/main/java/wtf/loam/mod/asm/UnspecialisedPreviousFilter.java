package wtf.loam.mod.asm;

import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/** Type filter of an inline function; never specialised, it accepts any object. */
public final class UnspecialisedPreviousFilter implements Function1<Object, Boolean> {
    public static final UnspecialisedPreviousFilter INSTANCE = new UnspecialisedPreviousFilter();

    public final Boolean invoke(Object value) {
        Intrinsics.reifiedOperationMarker(3, "T");
        return value instanceof Object;
    }
}
