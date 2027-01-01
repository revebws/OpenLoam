package wtf.loam.mod.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundRegistry;
import net.minecraft.util.ResourceLocation;
import wtf.loam.mod.Loam;

/** Lists and plays the sounds of the game. */
public final class SoundNames {
    public static final SoundNames INSTANCE = new SoundNames();

    private SoundNames() {
    }

    public final List<String> getSoundNames() {
        Object failure;
        try {
            failure = AccessorUtil.INSTANCE.getSoundRegistry().get(Utils.getMinecraft().getSoundHandler());
        } catch (Throwable exception) {
            failure = ResultKt.createFailure(exception);
        }

        Throwable throwable = KotlinCompat.exceptionOrNull(failure);
        if (throwable != null) {
            Loam.getLogger().error("Could not read the sound registry", throwable);
        }

        SoundRegistry soundRegistry = (SoundRegistry)(KotlinCompat.isFailure(failure) ? null : failure);
        if (soundRegistry == null) {
            return CollectionsKt.emptyList();
        }

        Set<ResourceLocation> sounds = soundRegistry.getKeys();
        List<String> names = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(sounds, 10));

        for (ResourceLocation sound : sounds) {
            names.add(this.toSoundName(sound));
        }

        return CollectionsKt.sorted(names);
    }

    public final void play(String name) {
        Utils.getMinecraft().getSoundHandler().playSound(PositionedSoundRecord.create(new ResourceLocation(name), 1.0F));
    }

    private final String toSoundName(ResourceLocation resourceLocation) {
        return Intrinsics.areEqual(resourceLocation.getResourceDomain(), "minecraft") ? resourceLocation.getResourcePath() : resourceLocation.toString();
    }
}
