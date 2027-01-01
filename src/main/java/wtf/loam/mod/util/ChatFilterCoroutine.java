package wtf.loam.mod.util;

import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;
import kotlin.coroutines.SafeContinuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.DebugProbesKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.util.IChatComponent;

/** Runs a chat filter written as a coroutine, resumed once for each message. */
final class ChatFilterCoroutine implements ChatFilterScope, ChatFilter, Continuation<Unit> {
    public String unformatted;
    public IChatComponent component;
    private Continuation<Unit> continuation;
    private boolean hidden;

    public ChatFilterCoroutine() {
    }

    @Override
    public String getUnformatted() {
        if (this.unformatted != null) {
            return this.unformatted;
        }

        Intrinsics.throwUninitializedPropertyAccessException("unformatted");
        return null;
    }

    public void setUnformatted(String value) {
        this.unformatted = value;
    }

    @Override
    public IChatComponent getComponent() {
        if (this.component != null) {
            return this.component;
        }

        Intrinsics.throwUninitializedPropertyAccessException("component");
        return null;
    }

    public void setComponent(IChatComponent value) {
        this.component = value;
    }

    public final Continuation<Unit> getContinuation() {
        return this.continuation;
    }

    public final void setContinuation(Continuation<Unit> continuation) {
        this.continuation = continuation;
    }

    public final boolean isHidden() {
        return this.hidden;
    }

    public final void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    @Override
    public boolean shouldHide(IChatComponent comp, String unformatted) {
        this.setUnformatted(unformatted);
        this.setComponent(comp);
        Continuation<Unit> continuation = this.continuation;
        this.continuation = null;
        continuation.resumeWith(Unit.INSTANCE);
        return this.hidden;
    }

    @Override
    public Object hide(Continuation<Unit> continuation) {
        Object result = this.awaitNextMessage(true, continuation);
        return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
    }

    @Override
    public Object show(Continuation<Unit> continuation) {
        Object result = this.awaitNextMessage(false, continuation);
        return result == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? result : Unit.INSTANCE;
    }

    public final Object awaitNextMessage(boolean hidden, Continuation<Unit> continuation) {
        this.hidden = hidden;
        SafeContinuation safeContinuation = new SafeContinuation(IntrinsicsKt.intercepted(continuation));
        this.continuation = safeContinuation;
        Object orThrow = safeContinuation.getOrThrow();
        if (orThrow == IntrinsicsKt.getCOROUTINE_SUSPENDED()) {
            DebugProbesKt.probeCoroutineSuspended(continuation);
        }

        return orThrow == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? orThrow : Unit.INSTANCE;
    }

    @Override
    public void resumeWith(Object result) {
        throw new IllegalStateException("coroutine filter should not return".toString());
    }

    @Override
    public CoroutineContext getContext() {
        return EmptyCoroutineContext.INSTANCE;
    }
}
