package wtf.loam.mod.platform;

import net.minecraft.command.CommandHandler;

/** What the mod needs from the client it runs on. */
public interface Platform {
    CommandHandler getCommandHandler();

    PlatformType getType();

    Void failInitialization(Throwable throwable);
}
