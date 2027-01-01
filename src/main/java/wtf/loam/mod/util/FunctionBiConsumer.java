package wtf.loam.mod.util;

import java.util.function.BiConsumer;
import kotlin.jvm.functions.Function2;

/** Adapts a Kotlin function to {@link BiConsumer}. */
public final class FunctionBiConsumer implements BiConsumer {
    private final Function2 function;

    public FunctionBiConsumer(Function2 function) {
        this.function = function;
    }

    @Override
    public final void accept(Object first, Object second) {
        this.function.invoke(first, second);
    }
}
