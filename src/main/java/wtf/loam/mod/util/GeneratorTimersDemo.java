package wtf.loam.mod.util;

import kotlin.text.Regex;

/** Development tool that prints generator timers to the console. */
public final class GeneratorTimersDemo {
    public static final void run() {
        try {
            GeneratorTimers generatorTimers = GeneratorTimers.companion.forMode("BEDWARS_TWO_ONE_DUELS");

            while (true) {
                GeneratorState generatorState = generatorTimers.getState(System.currentTimeMillis() + 1440000L);
                CharSequence line = "§aEmeralds (§f"
                    + generatorState.getEmeraldCount()
                    + "§a): §7"
                    + generatorState.getEmeraldTimer()
                    + "  §bDiamonds (§f"
                    + generatorState.getDiamondCount()
                    + "§b): §7"
                    + generatorState.getDiamondTimer();
                String uncolored = new Regex("§[0-9a-f]").replace(line, "");
                System.out.println((Object)uncolored);
                Thread.sleep(50L);
            }
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    public static void main(String[] args) {
        run();
    }
}
