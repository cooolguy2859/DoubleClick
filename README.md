# DoubleClick

Client-side Fabric mod for Minecraft Java 1.21.11 (Java 21).

## Behavior

- No keybind or manual activation toggle.
- When the player starts a normal attack while holding an axe and the crosshair target is a living entity actively blocking with a shield, the mod queues one follow-up.
- The follow-up invokes Minecraft's normal client attack path exactly 2 client ticks later.
- There is no mod-added cooldown. Each qualifying manual axe attack can queue its own single follow-up.
- The same target must still be under the crosshair when the queued follow-up runs.
- It does not change reach, damage values, attack packets, or the server's own cooldown and protection rules.

Check the rules of the server you play on before using client-side combat automation.

## Build

Requires JDK 21 and Gradle 9.2 or newer:

```bash
gradle build
```

The remapped mod JAR is written to `build/libs/DoubleClick-1.0.0.jar`.

GitHub Actions builds the project on pushes and pull requests. The workflow artifact is named **DoubleClick-Fabric-1.21.11**.
