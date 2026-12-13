# DoubleClick

Client-side Fabric mod for Minecraft Java 1.21.11 using Java 21.

## Behavior

- No keybind or toggle.
- When you swing an axe at a living entity that is actively blocking with a shield, DoubleClick queues one follow-up attack.
- The follow-up runs through Minecraft's normal client attack path two subsequent client ticks later.
- No additional mod cooldown is applied; each qualifying manual attack queues its own single follow-up.
- The follow-up is only sent if the same entity is still under the crosshair and the player is still holding an axe.
- Vanilla Minecraft attack handling and server-side rules still apply.

## Build

Requires JDK 21 and Gradle. Run:

```bash
gradle build
```

The remapped JAR is written to `build/libs/DoubleClick-1.0.0.jar`.

GitHub Actions also builds the mod on each pull request and push to main. Download the `DoubleClick-Fabric-1.21.11` artifact from the workflow run.
