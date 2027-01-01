package wtf.loam.mod.util;

import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.functions.Function1;
import wtf.loam.mod.event.CategoryVolumeEvent;
import wtf.loam.mod.event.PlaySoundEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEndEvent;

/** Plays the sounds of the mod at full volume, without going through the sound events of the mod. */
public final class SoundPlayer {
    public static final SoundPlayer INSTANCE = new SoundPlayer();
    private static final List<Sound> sounds = new ArrayList<>();
    private static boolean playing;

    private SoundPlayer() {
    }

    @Subscribe
    public final void onTickEnd(TickEndEvent e) {
        if (!sounds.isEmpty()) {
            playing = true;
            Function1<Sound, Boolean> playNext = it -> {
                if (it.getPlays() <= 0) {
                    return true;
                }

                it.setCounter(it.getCounter() + 1);
                if (it.getCounter() >= it.getBetween()) {
                    it.setPlays(it.getPlays() - 1);
                    it.setCounter(0);
                    Utils.getMinecraft().thePlayer.playSound(it.getName(), it.getVolume(), it.getPitch());
                }

                return false;
            };
            sounds.removeIf(it -> playNext.invoke(it));
            playing = false;
        }
    }

    public final void play(String sound, float volume, float pitch) {
        sounds.add(new Sound(sound, volume, pitch, 1, 1, 1));
    }

    public static void playWithDefaults(SoundPlayer soundPlayer, String sound, float volume, float pitch, int mask, Object marker) {
        if ((mask & 2) != 0) {
            volume = 1.0F;
        }

        if ((mask & 4) != 0) {
            pitch = 1.0F;
        }

        soundPlayer.play(sound, volume, pitch);
    }

    public final void playRepeatedly(String sound, int plays, int between, float volume, float pitch) {
        sounds.add(Sound.withDefaults(sound, volume, pitch, between, plays, 0, 32));
    }

    public static void playRepeatedlyWithDefaults(
        SoundPlayer soundPlayer, String sound, int plays, int between, float volume, float pitch, int mask, Object marker
    ) {
        if ((mask & 2) != 0) {
            plays = 1;
        }

        if ((mask & 4) != 0) {
            between = 1;
        }

        if ((mask & 8) != 0) {
            volume = 1.0F;
        }

        if ((mask & 16) != 0) {
            pitch = 1.0F;
        }

        soundPlayer.playRepeatedly(sound, plays, between, volume, pitch);
    }

    @Subscribe(priority = 10000)
    public final void onCategoryVolume(CategoryVolumeEvent e) {
        if (playing) {
            e.setVolume(1.0F);
        }
    }

    @Subscribe(priority = 10000)
    public final void onPlaySound(PlaySoundEvent e) {
        if (playing) {
            e.setPropagationStopped(true);
        }
    }
}
