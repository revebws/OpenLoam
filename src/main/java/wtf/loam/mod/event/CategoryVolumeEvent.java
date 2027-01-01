package wtf.loam.mod.event;

/** Lets subscribers change the volume of the sound category Minecraft is asking for. */
public final class CategoryVolumeEvent extends Event {
    private float volume;

    public CategoryVolumeEvent(float volume) {
        super(false);
        this.volume = volume;
    }

    public final float getVolume() {
        return this.volume;
    }

    public final void setVolume(float volume) {
        this.volume = volume;
    }
}
