package wtf.loam.mod.api;

import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.jvm.internal.Intrinsics;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.SerializationConstructorMarker;

/** Answer of a Cubelify-compatible API. */
final class CubelifyResponse {
    public static final CubelifyResponse.Companion Companion = new CubelifyResponse.Companion();
    private final List<CubelifyTag> tags;
    private static final Lazy<KSerializer<Object>>[] childSerializers = new Lazy[]{
        LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, () -> new ArrayListSerializer<>(CubelifyTagSerializer.INSTANCE))
    };

    public CubelifyResponse(List<CubelifyTag> tags) {
        this.tags = tags;
    }

    public final List<CubelifyTag> getTags() {
        return this.tags;
    }

    public final List<CubelifyTag> component1() {
        return this.tags;
    }

    public final CubelifyResponse copy(List<CubelifyTag> tags) {
        return new CubelifyResponse(tags);
    }

    public static CubelifyResponse copyWithDefaults(CubelifyResponse cubelifyResponse, List<CubelifyTag> tags, int mask, Object marker) {
        if ((mask & 1) != 0) {
            tags = cubelifyResponse.tags;
        }

        return cubelifyResponse.copy(tags);
    }

    @Override
    public String toString() {
        return "CubelifyResponse(tags=" + this.tags + ')';
    }

    @Override
    public int hashCode() {
        return this.tags == null ? 0 : this.tags.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof CubelifyResponse)) {
            return false;
        }

        return Intrinsics.areEqual(this.tags, ((CubelifyResponse)other).tags);
    }

    public static final void write$Self(CubelifyResponse cubelifyResponse, CompositeEncoder output, SerialDescriptor descriptor) {
        if (output.shouldEncodeElementDefault(descriptor, 0) || cubelifyResponse.tags != null) {
            output.encodeNullableSerializableElement(descriptor, 0, childSerializers[0].getValue(), cubelifyResponse.tags);
        }
    }

    public CubelifyResponse(int seenMask, List<CubelifyTag> tags, SerializationConstructorMarker marker) {
        if ((0 & seenMask) != 0) {
            PluginExceptionsKt.throwMissingFieldException(seenMask, 0, CubelifyResponseSerializer.INSTANCE.getDescriptor());
        }

        this.tags = (seenMask & 1) == 0 ? null : tags;
    }

    public CubelifyResponse() {
        this(null);
    }

    public static final Lazy[] getChildSerializers() {
        return childSerializers;
    }

    public static final class Companion {
        Companion() {
        }

        public final KSerializer<CubelifyResponse> serializer() {
            return CubelifyResponseSerializer.INSTANCE;
        }
    }
}
