package wtf.loam.mod.util;

import java.util.concurrent.Executor;
import net.minecraft.client.Minecraft;

/** Runs tasks on the Minecraft main thread. */
public final class MinecraftExecutor implements Executor {
    final Minecraft minecraft;

    public MinecraftExecutor(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public final void execute(Runnable runnable) {
        this.minecraft.addScheduledTask(runnable);
    }
}
