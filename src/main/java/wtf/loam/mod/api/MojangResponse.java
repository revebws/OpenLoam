package wtf.loam.mod.api;

import kotlin.jvm.internal.Intrinsics;
import kotlin.uuid.Uuid;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.UuidSerializer;

/** Answer of the Mojang profile endpoints. */
public final class MojangResponse {
    public static final MojangResponse.Companion Companion = new MojangResponse.Companion();
    private final String name;
    private final Uuid id;

    public MojangResponse(String name, Uuid id) {
        this.name = name;
        this.id = id;
    }

    public final String getName() {
        return this.name;
    }

    public final Uuid getId() {
        return this.id;
    }

    public final String component1() {
        return this.name;
    }

    public final Uuid component2() {
        return this.id;
    }

    public final MojangResponse copy(String name, Uuid id) {
        return new MojangResponse(name, id);
    }

    public static MojangResponse copyWithDefaults(MojangResponse mojangResponse, String name, Uuid id, int mask, Object marker) {
        if ((mask & 1) != 0) {
            name = mojangResponse.name;
        }

        if ((mask & 2) != 0) {
            id = mojangResponse.id;
        }

        return mojangResponse.copy(name, id);
    }

    @Override
    public String toString() {
        return "MojangResponse(name=" + this.name + ", id=" + this.id + ')';
    }

    @Override
    public int hashCode() {
        return this.name.hashCode() * 31 + this.id.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof MojangResponse)) {
            return false;
        }

        MojangResponse mojangResponse = (MojangResponse)other;
        return Intrinsics.areEqual(this.name, mojangResponse.name) && Intrinsics.areEqual(this.id, mojangResponse.id);
    }

    public static final void write$Self(MojangResponse mojangResponse, CompositeEncoder output, SerialDescriptor descriptor) {
        output.encodeStringElement(descriptor, 0, mojangResponse.name);
        output.encodeSerializableElement(descriptor, 1, UuidSerializer.INSTANCE, mojangResponse.id);
    }

    public MojangResponse(int seenMask, String name, Uuid id, SerializationConstructorMarker marker) {
        if (3 != (3 & seenMask)) {
            PluginExceptionsKt.throwMissingFieldException(seenMask, 3, MojangResponseSerializer.INSTANCE.getDescriptor());
        }

        this.name = name;
        this.id = id;
    }

    public static final class Companion {
        Companion() {
        }

        public final KSerializer<MojangResponse> serializer() {
            return MojangResponseSerializer.INSTANCE;
        }
    }
}
