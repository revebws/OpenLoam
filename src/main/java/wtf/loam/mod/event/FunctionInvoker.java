package wtf.loam.mod.event;

import kotlin.Function;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionAdapter;
import kotlin.jvm.internal.Intrinsics;
import wtf.loam.mod.event.invoke.Invoker;

/** Adapts a Kotlin function to {@link Invoker}. */
final class FunctionInvoker implements Invoker, FunctionAdapter {
    private final Function1 function;

    FunctionInvoker(Function1 function) {
        this.function = function;
    }

    @Override
    public final void invoke(Event event) {
        this.function.invoke(event);
    }

    @Override
    public final Function<?> getFunctionDelegate() {
        return this.function;
    }

    @Override
    public final boolean equals(Object obj) {

        return obj instanceof Invoker && obj instanceof FunctionAdapter && Intrinsics.areEqual(this.getFunctionDelegate(), ((FunctionAdapter)obj).getFunctionDelegate());
    }

    @Override
    public final int hashCode() {
        return this.getFunctionDelegate().hashCode();
    }
}
