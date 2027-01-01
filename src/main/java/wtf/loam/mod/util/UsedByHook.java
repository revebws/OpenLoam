package wtf.loam.mod.util;

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

/** Marks what is only used from injected bytecode or by reflection. */
@Target({ElementType.TYPE, ElementType.CONSTRUCTOR, ElementType.FIELD, ElementType.METHOD})
public @interface UsedByHook {
}
