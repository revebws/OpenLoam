package wtf.loam.mod.util;

import kotlin.Unit;
import kotlin.coroutines.Continuation;
import net.minecraft.util.IChatComponent;

/** What a coroutine chat filter can use: the current message, and hide or show it and wait for the next. */
public interface ChatFilterScope {
    String getUnformatted();

    IChatComponent getComponent();

    Object hide(Continuation<Unit> continuation);

    Object show(Continuation<Unit> continuation);
}
