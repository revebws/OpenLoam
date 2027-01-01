package wtf.loam.mod.api;

import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.SerializationConstructorMarker;

/** Answer of the Hypixel guild endpoint. */
public final class GuildResponse {
    public static final GuildResponse.Companion Companion = new GuildResponse.Companion();
    private final GuildData guild;

    public GuildResponse(GuildData guild) {
        this.guild = guild;
    }

    public final GuildData getGuild() {
        return this.guild;
    }

    public final GuildData component1() {
        return this.guild;
    }

    public final GuildResponse copy(GuildData guild) {
        return new GuildResponse(guild);
    }

    public static GuildResponse copyWithDefaults(GuildResponse guildResponse, GuildData guild, int mask, Object marker) {
        if ((mask & 1) != 0) {
            guild = guildResponse.guild;
        }

        return guildResponse.copy(guild);
    }

    @Override
    public String toString() {
        return "GuildResponse(guild=" + this.guild + ')';
    }

    @Override
    public int hashCode() {
        return this.guild == null ? 0 : this.guild.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof GuildResponse)) {
            return false;
        }

        return Intrinsics.areEqual(this.guild, ((GuildResponse)other).guild);
    }

    public static final void write$Self(GuildResponse guildResponse, CompositeEncoder output, SerialDescriptor descriptor) {
        if (output.shouldEncodeElementDefault(descriptor, 0) || guildResponse.guild != null) {
            output.encodeNullableSerializableElement(descriptor, 0, GuildDataSerializer.INSTANCE, guildResponse.guild);
        }
    }

    public GuildResponse(int seenMask, GuildData guild, SerializationConstructorMarker marker) {
        if ((0 & seenMask) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seenMask, 0, GuildResponseSerializer.INSTANCE.getDescriptor());
        }

        this.guild = (seenMask & 1) == 0 ? null : guild;
    }

    public GuildResponse() {
        this(null);
    }

    public static final class Companion {
        Companion() {
        }

        public final KSerializer<GuildResponse> serializer() {
            return GuildResponseSerializer.INSTANCE;
        }
    }
}
