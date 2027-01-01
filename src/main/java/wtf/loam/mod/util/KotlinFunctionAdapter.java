package wtf.loam.mod.util;

import java.util.function.Function;
import kotlin.jvm.functions.Function1;

/** Adapts a Kotlin function to {@link Function}. */
public final class KotlinFunctionAdapter implements Function {
    private final Function1 function;

    public KotlinFunctionAdapter(Function1 function) {
        this.function = function;
    }

    @Override
    public final Object apply(Object value) {
        return this.function.invoke(value);
    }
}
