package wtf.loam.mod.event;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundEventAccessorComposite;

/** Posted before a sound is played; cancelling mutes it. */
public final class PlaySoundEvent extends CancellableEvent {
    private final ISound sound;
    private final SoundEventAccessorComposite accessor;

    public PlaySoundEvent(ISound sound, SoundEventAccessorComposite accessor) {
        super(false);
        this.sound = sound;
        this.accessor = accessor;
    }

    public final ISound getSound() {
        return this.sound;
    }

    public final SoundEventAccessorComposite getAccessor() {
        return this.accessor;
    }
}
