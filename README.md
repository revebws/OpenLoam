# OpenLoam

Source code of **Loam**, a Forge 1.8.9 mod for Hypixel (stats overlay, custom ranks, chat filters, reminders...),
reconstructed from `loam.jar` 1.0.1-stable.

## Building

Gradle must run on a JDK 17 (`JAVA_HOME`). It compiles the mod with a JDK 8.

    ./gradlew build        ->  build/libs/loam-1.0.1-stable.jar   (goes into mods/)
    ./gradlew runClient    ->  development client

The `-dev` and `-all-dev` jars are intermediate steps: do not distribute them.
The version is set in `gradle.properties`.

`./gradlew runClient -PtestHome=<dir>` starts without reading the real `~/.loam`.

## Code overview

| Package (`wtf.loam.mod`) | Contents |
| --- | --- |
| `forge` | Forge entry point, coremod |
| `asm` | hooks: changes to the Minecraft bytecode |
| `api` | Hypixel, Mojang and Loam APIs (`api.loam.wtf/ranks`: custom ranks) |
| `config`, `config.ui` | options and configuration screen |
| `feature`, `feature.overlay` | features of the mod, stats overlay |
| `command`, `event`, `rule`, `render`, `util` | commands, event bus, colour rules, rendering, helpers |

- The original was mostly written in Kotlin. These sources are equivalent Java, which still uses the Kotlin library.
- The original names are lost. The current ones were chosen from what the code does and can be refined.
- The `xxxWithDefaults` methods come from Kotlin default parameters: each bit of the mask marks an omitted argument.
- Do not rename methods that are quoted in the hooks: the injected bytecode calls them by name.
- Hooks refer to Minecraft by its SRG names (`func_...`), passed through `SrgNames.map` so that `runClient` works.
- Hook code must compile against ASM 5 (the version of Forge). The final jar bundles ASM 9.8, relocated.
- `src/lunarStubs`: signatures of Lunar Client classes, for compilation only.

## Difference from the original

The token check at startup (`LoamAuth`, `api.loam.wtf/me`) was removed: the mod starts without a Loam account.

## Probable bugs of the original, kept as they are

Found by reading the code, not confirmed in game.

- `NoSlowCheck`: `lastX` and `lastZ` are never updated, so almost any player sprinting while using an item is flagged.
- `TowerCheck` reads counters of `CheatTracker` that always stay at 0; `ConsumeSwingCheck` is never called.
- `SlumberItemsFilter` looks for a line of 64 `?` (probably `▬`, lost to an encoding problem): the filter never triggers.
- `ChatCleaner` expects "You will respawn in 1 seconds!" (the real message is probably "1 second!").
- `SkywarsOverlay`: the winstreak column uses the colour thresholds of the wins.
- `MurderMysteryOverlay` does not show up in replays.
- `DuelsTitles`: in the third table, "Ascended" starts at 50,000 wins but its level II at 110,000.
- `FontRendererColorHook` and `FontRendererHexHook` are not registered: no score colour, no `<#rrggbb>` codes.
- `RemapCommand` never suggests player names on tab completion.
- `ConfigStore`: collapsed sidebar sections are expanded again after a restart.
- `MiningFatigueNotifier` and `JumpBoostReminder` only warn if the remaining duration is exactly 10 or 30 ticks.
- Colour rules: an unknown column is accepted when typed, then causes an error when displayed.
