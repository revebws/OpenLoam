package wtf.loam.mod.api;

import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import net.minecraft.util.EnumChatFormatting;

/** Tag of a guild and its colour. */
public final class GuildData {
    public static final GuildData.Companion Companion = new GuildData.Companion();
    private final String tag;
    private final EnumChatFormatting tagColor;
    private static final Lazy<KSerializer<Object>>[] childSerializers = new Lazy[]{
        null,
        LazyKt.lazy(
            LazyThreadSafetyMode.PUBLICATION, () -> EnumsKt.createSimpleEnumSerializer("net.minecraft.util.EnumChatFormatting", EnumChatFormatting.values())
        )
    };

    public GuildData(String tag, EnumChatFormatting tagColor) {
        this.tag = tag;
        this.tagColor = tagColor;
    }

    public final String getTag() {
        return this.tag;
    }

    public final EnumChatFormatting getTagColor() {
        return this.tagColor;
    }

    public final String component1() {
        return this.tag;
    }

    public final EnumChatFormatting component2() {
        return this.tagColor;
    }

    public final GuildData copy(String tag, EnumChatFormatting tagColor) {
        return new GuildData(tag, tagColor);
    }

    public static GuildData copyWithDefaults(GuildData guildData, String tag, EnumChatFormatting tagColor, int mask, Object marker) {
        if ((mask & 1) != 0) {
            tag = guildData.tag;
        }

        if ((mask & 2) != 0) {
            tagColor = guildData.tagColor;
        }

        return guildData.copy(tag, tagColor);
    }

    @Override
    public String toString() {
        return "GuildData(tag=" + this.tag + ", tagColor=" + this.tagColor + ')';
    }

    @Override
    public int hashCode() {
        return this.tag.hashCode() * 31 + this.tagColor.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof GuildData)) {
            return false;
        }

        GuildData guildData = (GuildData)other;
        return Intrinsics.areEqual(this.tag, guildData.tag) && this.tagColor == guildData.tagColor;
    }

    public static final void write$Self(GuildData guildData, CompositeEncoder output, SerialDescriptor descriptor) {
        output.encodeStringElement(descriptor, 0, guildData.tag);
        output.encodeSerializableElement(descriptor, 1, childSerializers[1].getValue(), guildData.tagColor);
    }

    public GuildData(int seenMask, String tag, EnumChatFormatting tagColor, SerializationConstructorMarker marker) {
        if (3 != (3 & seenMask)) {
            PluginExceptionsKt.throwMissingFieldException(seenMask, 3, GuildDataSerializer.INSTANCE.getDescriptor());
        }

        this.tag = tag;
        this.tagColor = tagColor;
    }

    public static final Lazy[] getChildSerializers() {
        return childSerializers;
    }

    public static final class Companion {
        Companion() {
        }

        public final KSerializer<GuildData> serializer() {
            return GuildDataSerializer.INSTANCE;
        }
    }
}
