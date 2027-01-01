package wtf.loam.mod.config;

/** The ways a notifier alerts the player. */
public final class NotifierMode {
    private final boolean sound;
    private final boolean title;
    private final boolean message;

    public NotifierMode(boolean sound, boolean title, boolean message) {
        this.sound = sound;
        this.title = title;
        this.message = message;
    }

    public final boolean isSound() {
        return this.sound;
    }

    public final boolean isTitle() {
        return this.title;
    }

    public final boolean isMessage() {
        return this.message;
    }

    public final boolean component1() {
        return this.sound;
    }

    public final boolean component2() {
        return this.title;
    }

    public final boolean component3() {
        return this.message;
    }

    public final NotifierMode copy(boolean sound, boolean title, boolean message) {
        return new NotifierMode(sound, title, message);
    }

    public static NotifierMode copyWithDefaults(NotifierMode notifierMode, boolean sound, boolean title, boolean message, int mask, Object marker) {
        if ((mask & 1) != 0) {
            sound = notifierMode.sound;
        }

        if ((mask & 2) != 0) {
            title = notifierMode.title;
        }

        if ((mask & 4) != 0) {
            message = notifierMode.message;
        }

        return notifierMode.copy(sound, title, message);
    }

    @Override
    public String toString() {
        return "NotifierMode(sound=" + this.sound + ", title=" + this.title + ", message=" + this.message + ')';
    }

    @Override
    public int hashCode() {
        return (Boolean.hashCode(this.sound) * 31 + Boolean.hashCode(this.title)) * 31 + Boolean.hashCode(this.message);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof NotifierMode)) {
            return false;
        }

        NotifierMode notifierMode = (NotifierMode)other;
        return this.sound == notifierMode.sound
            && this.title == notifierMode.title
            && this.message == notifierMode.message;
    }
}
