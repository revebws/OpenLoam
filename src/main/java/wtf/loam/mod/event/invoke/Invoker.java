package wtf.loam.mod.event.invoke;

import wtf.loam.mod.event.Event;
import wtf.loam.mod.util.UsedByHook;

/** Calls an event handler. */
public interface Invoker {
    @UsedByHook
    void invoke(Event event);
}
