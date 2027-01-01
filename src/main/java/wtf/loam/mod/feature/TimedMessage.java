package wtf.loam.mod.feature;

import kotlin.jvm.functions.Function0;

/** A chat message to send at a given time; the text is computed when it is sent. */
final class TimedMessage {
    private final long sendAt;
    private final Function0<String> message;

    public TimedMessage(long sendAt, Function0<String> message) {
        this.sendAt = sendAt;
        this.message = message;
    }

    public final long getSendAt() {
        return this.sendAt;
    }

    public final Function0<String> getMessage() {
        return this.message;
    }
}
