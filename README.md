# DoubleClick Visual Test

A client-side Fabric mod for Minecraft Java 1.21.11 (Java 21).

## Behavior

- No keybind.
- When a world is entered, the mod displays a first action-bar pulse.
- A second action-bar pulse appears exactly two client ticks later.
- The test runs once each time a world is entered.
- It does not read attack input, inspect entities, use items, send packets, or cause damage.

## Build

Requires JDK 21 and Gradle 9.2 or newer:

```bash
gradle build
```

The remapped mod JAR is written to `build/libs/DoubleClick-1.0.0.jar`.
