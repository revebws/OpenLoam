package wtf.loam.mod.util;

import kotlin.jvm.internal.Intrinsics;

/** A sound played one or more times by {@link SoundPlayer}. */
final class Sound {
    private final String name;
    private final float volume;
    private final float pitch;
    private final int between;
    private int plays;
    private int counter;

    public Sound(String name, float volume, float pitch, int between, int plays, int counter) {
        this.name = name;
        this.volume = volume;
        this.pitch = pitch;
        this.between = between;
        this.plays = plays;
        this.counter = counter;
    }

    public static Sound withDefaults(String name, float volume, float pitch, int between, int plays, int counter, int mask) {
        if ((mask & 32) != 0) {
            counter = between;
        }

        return new Sound(name, volume, pitch, between, plays, counter);
    }

    public final String getName() {
        return this.name;
    }

    public final float getVolume() {
        return this.volume;
    }

    public final float getPitch() {
        return this.pitch;
    }

    public final int getBetween() {
        return this.between;
    }

    public final int getPlays() {
        return this.plays;
    }

    public final void setPlays(int plays) {
        this.plays = plays;
    }

    public final int getCounter() {
        return this.counter;
    }

    public final void setCounter(int counter) {
        this.counter = counter;
    }

    public final String component1() {
        return this.name;
    }

    public final float component2() {
        return this.volume;
    }

    public final float component3() {
        return this.pitch;
    }

    public final int component4() {
        return this.between;
    }

    public final int component5() {
        return this.plays;
    }

    public final int component6() {
        return this.counter;
    }

    public final Sound copy(String name, float volume, float pitch, int between, int plays, int counter) {
        return new Sound(name, volume, pitch, between, plays, counter);
    }

    public static Sound copyWithDefaults(
        Sound sound, String name, float volume, float pitch, int between, int plays, int counter, int mask, Object marker
    ) {
        if ((mask & 1) != 0) {
            name = sound.name;
        }

        if ((mask & 2) != 0) {
            volume = sound.volume;
        }

        if ((mask & 4) != 0) {
            pitch = sound.pitch;
        }

        if ((mask & 8) != 0) {
            between = sound.between;
        }

        if ((mask & 16) != 0) {
            plays = sound.plays;
        }

        if ((mask & 32) != 0) {
            counter = sound.counter;
        }

        return sound.copy(name, volume, pitch, between, plays, counter);
    }

    @Override
    public String toString() {
        return "Sound(name="
            + this.name
            + ", volume="
            + this.volume
            + ", pitch="
            + this.pitch
            + ", between="
            + this.between
            + ", plays="
            + this.plays
            + ", counter="
            + this.counter
            + ')';
    }

    @Override
    public int hashCode() {
        return ((((this.name.hashCode() * 31 + Float.hashCode(this.volume)) * 31 + Float.hashCode(this.pitch)) * 31 + Integer.hashCode(this.between)) * 31 + Integer.hashCode(this.plays)) * 31 + Integer.hashCode(this.counter);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Sound)) {
            return false;
        }

        Sound other = (Sound)obj;
        return Intrinsics.areEqual(this.name, other.name)
            && Float.compare(this.volume, other.volume) == 0
            && Float.compare(this.pitch, other.pitch) == 0
            && this.between == other.between
            && this.plays == other.plays
            && this.counter == other.counter;
    }
}
