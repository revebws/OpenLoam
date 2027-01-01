package wtf.loam.mod.util;

import java.util.Set;
import kotlin.jvm.internal.Intrinsics;

/** Output of {@link TemplateRenderer}: the text and the keys that were replaced. */
public final class RenderResult {
    private final String result;
    private final Set<String> usedKeys;

    public RenderResult(String result, Set<String> usedKeys) {
        this.result = result;
        this.usedKeys = usedKeys;
    }

    public final String getResult() {
        return this.result;
    }

    public final Set<String> getUsedKeys() {
        return this.usedKeys;
    }

    public final String component1() {
        return this.result;
    }

    public final Set<String> component2() {
        return this.usedKeys;
    }

    public final RenderResult copy(String result, Set<String> usedKeys) {
        return new RenderResult(result, usedKeys);
    }

    public static RenderResult copyWithDefaults(RenderResult renderResult, String result, Set usedKeys, int mask, Object marker) {
        if ((mask & 1) != 0) {
            result = renderResult.result;
        }

        if ((mask & 2) != 0) {
            usedKeys = renderResult.usedKeys;
        }

        return renderResult.copy(result, usedKeys);
    }

    @Override
    public String toString() {
        return "RenderResult(result=" + this.result + ", usedKeys=" + this.usedKeys + ')';
    }

    @Override
    public int hashCode() {
        return this.result.hashCode() * 31 + this.usedKeys.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof RenderResult)) {
            return false;
        }

        RenderResult other = (RenderResult)obj;
        return Intrinsics.areEqual(this.result, other.result)
            && Intrinsics.areEqual(this.usedKeys, other.usedKeys);
    }
}
