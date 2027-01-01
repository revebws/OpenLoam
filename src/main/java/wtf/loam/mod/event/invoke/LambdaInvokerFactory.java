package wtf.loam.mod.event.invoke;

import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandles.Lookup;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import kotlin.jvm.functions.Function1;
import wtf.loam.mod.event.Event;
import wtf.loam.mod.util.KotlinCompat;

/** Creates invokers as generated lambdas, which are faster than reflection. */
public final class LambdaInvokerFactory implements InvokerFactory {
    private final Function1<Class<?>, Lookup> lookupProvider;

    public LambdaInvokerFactory() {
        Function1<Class<?>, Lookup> lookupProvider;
        try {
            lookupProvider = JavaVersion.JAVA_9.createLookupProvider();
        } catch (Throwable throwable) {
            lookupProvider = JavaVersion.JAVA_8.createLookupProvider();
        }

        this.lookupProvider = lookupProvider;
    }

    @Override
    public Invoker create(Object listener, Method method, Class<?> eventType) {
        try {
            method.setAccessible(true);
            Lookup lookup = this.lookupProvider.invoke(listener.getClass());
            CallSite callSite = LambdaMetafactory.metafactory(
                lookup,
                "invoke",
                MethodType.methodType(Invoker.class, listener.getClass()),
                MethodType.methodType(void.class, Event.class),
                lookup.unreflect(method),
                MethodType.methodType(void.class, eventType)
            );
            return (Invoker)callSite.getTarget().bindTo(listener).invokeExact();
        } catch (Throwable checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }
}
