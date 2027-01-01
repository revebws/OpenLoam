package wtf.loam.mod.util;

import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

/** Extension functions of {@link FetchState}. */
public final class FetchStates {
    public static final <T> T valueOrElse(FetchState<T> receiver, Function0<T> fallback) {
        return receiver instanceof FetchDone ? ((FetchDone<T>)receiver).getValue() : fallback.invoke();
    }

    public static final <T, R> FetchState<R> map(FetchState<T> receiver, Function1<T, R> transform) {
        if (receiver instanceof FetchDone) {
            return new FetchDone<>(transform.invoke(((FetchDone<T>)receiver).getValue()));
        }

        if (receiver instanceof FetchPending) {
            return FetchPending.INSTANCE;
        }

        if (!(receiver instanceof FetchError)) {
            throw new NoWhenBranchMatchedException();
        }

        return new FetchError(((FetchError)receiver).getError());
    }

    public static final <T> T valueOrNull(FetchState<T> receiver) {
        FetchDone<T> done = receiver instanceof FetchDone ? (FetchDone<T>)receiver : null;
        return done != null ? done.getValue() : null;
    }

    public static final <T> T valueOrDefault(FetchState<T> receiver, T fallback) {
        return receiver instanceof FetchDone ? ((FetchDone<T>)receiver).getValue() : fallback;
    }

    public static final <T, R> R fold(FetchState<T> receiver, Function1<T, R> onDone, Function1<Throwable, R> onError, Function0<R> onFetching) {
        if (receiver instanceof FetchDone) {
            return onDone.invoke(((FetchDone<T>)receiver).getValue());
        }

        if (receiver instanceof FetchError) {
            return onError.invoke(((FetchError)receiver).getError());
        }

        if (!(receiver instanceof FetchPending)) {
            throw new NoWhenBranchMatchedException();
        }

        return onFetching.invoke();
    }

    /** {@code result} is an unboxed Kotlin {@code Result}: the value itself or a {@code Result.Failure}. */
    public static final <T> FetchState<T> fromResult(Object result) {
        Throwable throwable = KotlinCompat.exceptionOrNull(result);
        return throwable == null ? new FetchDone<>((T)result) : new FetchError(throwable);
    }

    public static final <T> boolean isDoneAnd(FetchState<T> receiver, Function1<T, Boolean> predicate) {
        return receiver instanceof FetchDone && predicate.invoke(((FetchDone<T>)receiver).getValue());
    }

    public static final <T> boolean isErrorAnd(FetchState<T> receiver, Function1<Throwable, Boolean> predicate) {
        return receiver instanceof FetchError && predicate.invoke(((FetchError)receiver).getError());
    }
}
