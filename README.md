# DoubleClick

A client-side Fabric mod for Minecraft Java 1.21.11.

## Behavior

This is an automatic, visual-only timing demo.

- No keybind or manual activation is required.
- The first cosmetic particle ring appears as soon as you enter a world.
- A second ring appears exactly 2 client ticks later.
- The sequence restarts immediately after the second ring; there is no cooldown.
- It uses End Rod particles around the local player.
- It does not inspect targets, detect shields or axe swings, invoke attacks, deal damage, or send combat packets.

## Build

Requires JDK 21 and Gradle 9.2 or newer. From the project root run:

```bash
gradle build
```

The remapped mod JAR is written to `build/libs/DoubleClick-1.0.0.jar`.

GitHub Actions builds the project on pull requests and pushes to `main`. Download the JAR from the **DoubleClick-Fabric-1.21.11** workflow artifact.
