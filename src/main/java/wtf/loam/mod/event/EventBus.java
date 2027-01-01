package wtf.loam.mod.event;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.TypeIntrinsics;
import wtf.loam.mod.event.error.ExceptionHandler;
import wtf.loam.mod.event.error.ThrowingExceptionHandler;
import wtf.loam.mod.event.invoke.Invoker;
import wtf.loam.mod.event.invoke.InvokerFactory;
import wtf.loam.mod.event.invoke.LambdaInvokerFactory;
import wtf.loam.mod.util.KotlinCompat;

/** Delivers events to the methods annotated with {@link Subscribe} and to registered functions, by descending priority. */
public final class EventBus {
    private final InvokerFactory invokerFactory;
    private final ExceptionHandler exceptionHandler;
    private final boolean threadSafe;
    private final AbstractMap<Class<?>, List<SubscriberBase>> subscribers;

    public EventBus(InvokerFactory invokerFactory, ExceptionHandler exceptionHandler, boolean threadSafe) {
        this.invokerFactory = invokerFactory;
        this.exceptionHandler = exceptionHandler;
        this.threadSafe = threadSafe;
        this.subscribers = this.threadSafe ? new ConcurrentHashMap<>() : new HashMap<>();
    }

    public final void register(Object listener) {
        for (Method method : listener.getClass().getDeclaredMethods()) {
            Subscribe subscribe = method.getAnnotation(Subscribe.class);
            if (subscribe != null) {
                Class<?> eventType = ArraysKt.singleOrNull(method.getParameterTypes());
                if (eventType == null) {
                    throw new IllegalArgumentException("Subscribed method must only have one parameter.");
                }

                if (!Event.class.isAssignableFrom(eventType)) {
                    throw new IllegalArgumentException("Cannot subscribe method to an object that is not an instance of Event");
                }

                Invoker invoker = this.invokerFactory.create(listener, method, eventType);
                this.addSubscriber(eventType, new MethodSubscriber(listener, subscribe.priority(), invoker));
            }
        }
    }

    public final void unregister(Object listener) {
        for (List<SubscriberBase> eventSubscribers : this.subscribers.values()) {
            Function1<SubscriberBase, Boolean> belongsToListener = it -> it instanceof MethodSubscriber && Intrinsics.areEqual(((MethodSubscriber)it).getListener(), listener);
            eventSubscribers.removeIf(it -> belongsToListener.invoke(it));
        }
    }

    public final <T extends Event> Function0<Unit> subscribe(Class<T> eventType, int priority, Function1<T, Unit> handler) {
        if ((eventType.getModifiers() & (Modifier.INTERFACE | Modifier.ABSTRACT)) != 0) {
            throw new IllegalArgumentException("Cannot subscribe method to a polymorphic class.");
        }

        Invoker invoker = new FunctionInvoker((Function1)TypeIntrinsics.beforeCheckcastToFunctionOfArity(handler, 1));
        FunctionSubscriber subscriber = new FunctionSubscriber(priority, invoker);
        this.addSubscriber(eventType, subscriber);
        return () -> {
            List<SubscriberBase> eventSubscribers = this.subscribers.get(eventType);
            if (eventSubscribers != null) {
                eventSubscribers.remove(subscriber);
            }

            return Unit.INSTANCE;
        };
    }

    public static Function0 subscribeWithDefaults(EventBus eventBus, Class eventType, int priority, Function1 handler, int mask, Object marker) {
        if ((mask & 2) != 0) {
            priority = 0;
        }

        return eventBus.subscribe(eventType, priority, handler);
    }

    public final void post(Event event) {
        List<SubscriberBase> eventSubscribers = this.subscribers.get(event.getClass());
        if (eventSubscribers != null) {
            for (SubscriberBase subscriber : eventSubscribers) {
                try {
                    if (event.isPropagationStopped()) {
                        break;
                    }

                    subscriber.getInvoker().invoke(event);
                } catch (Exception exception) {
                    this.exceptionHandler.handle(exception, event);
                }
            }
        }
    }

    private final void addSubscriber(Class<?> eventType, SubscriberBase subscriber) {
        List<SubscriberBase> eventSubscribers = this.subscribers.computeIfAbsent(eventType, key -> this.threadSafe ? new CopyOnWriteArrayList<>() : new ArrayList<>());
        if (this.threadSafe) {
            synchronized (eventSubscribers) {
                this.insertByPriority(eventSubscribers, subscriber);
            }
        } else {
            this.insertByPriority(eventSubscribers, subscriber);
        }
    }

    /** Keeps the list sorted by descending priority. */
    private final void insertByPriority(List<SubscriberBase> eventSubscribers, SubscriberBase subscriber) {
        if (eventSubscribers.isEmpty()) {
            eventSubscribers.add(subscriber);
        } else {
            int index = KotlinCompat.binarySearch(eventSubscribers, subscriber, new Comparator() {
                @Override
                public final int compare(Object first, Object second) {
                    return ComparisonsKt.compareValues(((SubscriberBase)second).getPriority(), ((SubscriberBase)first).getPriority());
                }
            });
            // binarySearch returns -(insertion point + 1) when there is no subscriber with the same priority
            if (index < 0) {
                index = -(index + 1);
            }

            eventSubscribers.add(index, subscriber);
        }
    }

    public EventBus() {
        this(new LambdaInvokerFactory(), ThrowingExceptionHandler.INSTANCE, true);
    }
}
