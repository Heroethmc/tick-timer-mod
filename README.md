# Tick Timer (Fabric, Minecraft Java 1.21.11)

Client-side and display only: it shows timings and never presses, delays or changes an input.

- **Pearl Catch**: ticks from throwing an ender pearl to using a wind charge.
- **Lunge Swap**: ticks from switching to a spear with Lunge to the moment you actually lunge. 0 = same tick.
  Green 0, yellow 1, red 2+. If your first click was too late to lunge it shows that click in red, for example
  `1 tick (no lunge)`, until a later click does lunge.
  Jabs that cannot lunge (too hungry, in water, riding, gliding) also count as no lunge.

## Build the jar (once)

1. Install JDK 25 (for example from adoptium.net).
2. Open a terminal in this folder and run `gradlew.bat build` (Windows) or `sh gradlew build` (Mac/Linux).
3. Take `build/libs/tick-timer-1.0.0.jar`, not the one ending in `-sources`.

Or push the folder to a GitHub repository: the included workflow builds it, and the jar is under Actions > Artifacts.

## Install

Install Fabric Loader for 1.21.11, then put the jar and Fabric API in `.minecraft/mods`.

Settings: `config/ticktimer.properties` (position, colours, how long results stay). Restart after editing.
Show/hide key: Options > Controls > Key Binds > Tick Timer (unbound by default).
