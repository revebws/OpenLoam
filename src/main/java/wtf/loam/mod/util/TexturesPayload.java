package wtf.loam.mod.util;

import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.SerializationConstructorMarker;

/** The part of the decoded "textures" profile property that the mod needs. */
final class TexturesPayload {
    public static final TexturesPayload.Companion Companion = new TexturesPayload.Companion();
    private final String profileName;

    public TexturesPayload(String profileName) {
        this.profileName = profileName;
    }

    public final String getProfileName() {
        return this.profileName;
    }

    public final String component1() {
        return this.profileName;
    }

    public final TexturesPayload copy(String profileName) {
        return new TexturesPayload(profileName);
    }

    public static TexturesPayload copyWithDefaults(TexturesPayload texturesPayload, String profileName, int mask, Object marker) {
        if ((mask & 1) != 0) {
            profileName = texturesPayload.profileName;
        }

        return texturesPayload.copy(profileName);
    }

    @Override
    public String toString() {
        return "TexturesPayload(profileName=" + this.profileName + ')';
    }

    @Override
    public int hashCode() {
        return this.profileName.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof TexturesPayload)) {
            return false;
        }

        return Intrinsics.areEqual(this.profileName, ((TexturesPayload)obj).profileName);
    }

    public static final void writeSelf(TexturesPayload texturesPayload, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
        compositeEncoder.encodeStringElement(serialDescriptor, 0, texturesPayload.profileName);
    }

    public TexturesPayload(int seenFields, String profileName, SerializationConstructorMarker marker) {
        if (1 != (1 & seenFields)) {
            PluginExceptionsKt.throwMissingFieldException(seenFields, 1, TexturesPayloadSerializer.INSTANCE.getDescriptor());
        }

        this.profileName = profileName;
    }

    public static final class Companion {
        Companion() {
        }

        public final KSerializer<TexturesPayload> serializer() {
            return TexturesPayloadSerializer.INSTANCE;
        }
    }
}
