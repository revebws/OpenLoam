package wtf.loam.mod.api;

import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;

/** Tag shown next to a player in the overlay, as sent by a Cubelify-compatible API. */
public final class CubelifyTag {
    public static final CubelifyTag.Companion Companion = new CubelifyTag.Companion();
    private final String icon;
    private final String text;
    private final int color;

    public CubelifyTag(String icon, String text, int color) {
        this.icon = icon;
        this.text = text;
        this.color = color;
    }

    public final String getIcon() {
        return this.icon;
    }

    public final String getText() {
        return this.text;
    }

    public final int getColor() {
        return this.color;
    }

    public final String component1() {
        return this.icon;
    }

    public final String component2() {
        return this.text;
    }

    public final int component3() {
        return this.color;
    }

    public final CubelifyTag copy(String icon, String text, int color) {
        return new CubelifyTag(icon, text, color);
    }

    public static CubelifyTag copyWithDefaults(CubelifyTag cubelifyTag, String icon, String text, int color, int mask, Object marker) {
        if ((mask & 1) != 0) {
            icon = cubelifyTag.icon;
        }

        if ((mask & 2) != 0) {
            text = cubelifyTag.text;
        }

        if ((mask & 4) != 0) {
            color = cubelifyTag.color;
        }

        return cubelifyTag.copy(icon, text, color);
    }

    @Override
    public String toString() {
        return "CubelifyTag(icon=" + this.icon + ", text=" + this.text + ", color=" + this.color + ')';
    }

    @Override
    public int hashCode() {
        return ((this.icon == null ? 0 : this.icon.hashCode()) * 31 + (this.text == null ? 0 : this.text.hashCode())) * 31 + Integer.hashCode(this.color);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        } else if (!(other instanceof CubelifyTag)) {
            return false;
        } else {
            CubelifyTag cubelifyTag = (CubelifyTag)other;
            return Intrinsics.areEqual(this.icon, cubelifyTag.icon) && Intrinsics.areEqual(this.text, cubelifyTag.text) && this.color == cubelifyTag.color;
        }
    }

    public static final void write$Self(CubelifyTag cubelifyTag, CompositeEncoder output, SerialDescriptor descriptor) {
        if (output.shouldEncodeElementDefault(descriptor, 0) || cubelifyTag.icon != null) {
            output.encodeNullableSerializableElement(descriptor, 0, StringSerializer.INSTANCE, cubelifyTag.icon);
        }

        if (output.shouldEncodeElementDefault(descriptor, 1) || cubelifyTag.text != null) {
            output.encodeNullableSerializableElement(descriptor, 1, StringSerializer.INSTANCE, cubelifyTag.text);
        }

        if (output.shouldEncodeElementDefault(descriptor, 2) || cubelifyTag.color != -1) {
            output.encodeIntElement(descriptor, 2, cubelifyTag.color);
        }
    }

    public CubelifyTag(int seenMask, String icon, String text, int color, SerializationConstructorMarker marker) {
        if ((0 & seenMask) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seenMask, 0, CubelifyTagSerializer.INSTANCE.getDescriptor());
        }

        this.icon = (seenMask & 1) == 0 ? null : icon;
        this.text = (seenMask & 2) == 0 ? null : text;
        this.color = (seenMask & 4) == 0 ? -1 : color;
    }

    public CubelifyTag() {
        this(null, null, -1);
    }

    public static final class Companion {
        Companion() {
        }

        public final KSerializer<CubelifyTag> serializer() {
            return CubelifyTagSerializer.INSTANCE;
        }
    }
}
