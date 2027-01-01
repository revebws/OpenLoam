package wtf.loam.mod.util;

import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.ContinuationKt;
import kotlin.jvm.functions.Function2;

/** Creates chat filters from coroutines. */
public final class ChatFilters {
    public static final ChatFilter createChatFilter(Function2<ChatFilterScope, Continuation<Unit>, Object> f) {
        ChatFilterCoroutine chatFilterCoroutine = new ChatFilterCoroutine();
        chatFilterCoroutine.setContinuation(ContinuationKt.createCoroutine((Function2)f, chatFilterCoroutine, chatFilterCoroutine));
        return chatFilterCoroutine;
    }
}
