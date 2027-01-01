package wtf.loam.mod.feature;

import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.util.ChatFilterScope;
import wtf.loam.mod.util.Utils;

/**
 * Chat filter hiding the "Slumber Items Gained" block, which is framed by two rulers.
 * It was a Kotlin suspend lambda; this is the same state machine written by hand.
 */
final class SlumberItemsFilter extends RestrictedSuspendLambda implements Function2<ChatFilterScope, Continuation<? super Unit>, Object> {
    private static final int START = 0;
    /** Letting messages through until the opening ruler. */
    private static final int WAIT_RULER = 1;
    /** Holding back blank lines until the title shows whether this is the block to hide. */
    private static final int READ_TITLE = 2;
    /** Hiding the block up to its closing ruler. */
    private static final int HIDE_BODY = 3;
    /** Hiding any ruler that directly follows the closing one. */
    private static final int HIDE_TAIL = 4;

    private int state = START;
    private String ruler;
    private List<IChatComponent> held;
    private ChatFilterScope chat;

    SlumberItemsFilter(Continuation<?> continuation) {
        super(2, (Continuation)continuation);
    }

    @Override
    public final Object invokeSuspend(Object result) {
        ResultKt.throwOnFailure(result);
        Object suspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
        Continuation<Unit> self = (Continuation)this;

        while (true) {
            boolean hide;
            switch (this.state) {
                case START:
                    this.ruler = StringsKt.repeat("?", 64);
                    this.state = WAIT_RULER;
                    continue;
                case WAIT_RULER:
                    if (this.isRuler()) {
                        this.held = CollectionsKt.mutableListOf(this.chat.getComponent());
                        this.state = READ_TITLE;
                        hide = true;
                    } else {
                        hide = false;
                    }
                    break;
                case READ_TITLE:
                    if (StringsKt.isBlank(this.chat.getUnformatted())) {
                        this.held.add(this.chat.getComponent());
                        hide = true;
                    } else if (!StringsKt.contains(this.chat.getUnformatted(), "Slumber Items Gained", false)) {
                        this.showHeldMessages();
                        this.state = WAIT_RULER;
                        hide = false;
                    } else {
                        this.state = HIDE_BODY;
                        hide = true;
                    }
                    break;
                case HIDE_BODY:
                    if (this.isRuler()) {
                        this.state = HIDE_TAIL;
                    }

                    hide = true;
                    break;
                case HIDE_TAIL:
                    if (!this.isRuler()) {
                        this.state = WAIT_RULER;
                        continue;
                    }

                    hide = true;
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            if ((hide ? this.chat.hide(self) : this.chat.show(self)) == suspended) {
                return suspended;
            }
        }
    }

    private boolean isRuler() {
        return Intrinsics.areEqual(this.chat.getUnformatted(), this.ruler);
    }

    private void showHeldMessages() {
        for (IChatComponent message : this.held) {
            EntityPlayerSP player = Utils.getMinecraft().thePlayer;
            if (player != null) {
                player.addChatMessage(message);
            }
        }
    }

    @Override
    public final Continuation<Unit> create(Object chat, Continuation<?> continuation) {
        SlumberItemsFilter copy = new SlumberItemsFilter(continuation);
        copy.chat = (ChatFilterScope)chat;
        return (Continuation)copy;
    }

    @Override
    public final Object invoke(ChatFilterScope chat, Continuation<? super Unit> continuation) {
        return ((SlumberItemsFilter)(Object)this.create(chat, continuation)).invokeSuspend(Unit.INSTANCE);
    }
}
