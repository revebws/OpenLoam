package wtf.loam.mod.util;

/** An error with a message meant for the player. */
public final class LoamException extends RuntimeException {
    private final String msg;

    public LoamException(String msg) {
        super(msg);
        this.msg = msg;
    }

    public final String getMsg() {
        return this.msg;
    }
}
