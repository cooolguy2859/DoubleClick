# DoubleClick

A client-side Fabric mod for Minecraft Java 1.21.11.

## Behavior

When enabled, if you click a player who is actively blocking with a shield while holding an axe, the mod invokes the normal client attack action one additional time during that client tick.

- One extra attack attempt per qualifying click.
- Only activates when the crosshair target is a player actively using a shield.
- Only activates while the local player holds an axe.
- Press **H** to enable or disable the feature.
- Does not change attack reach, cooldowns, damage, or network packets.
- Server-side cooldowns and server rules still apply.

This is a client-side input helper. Check the rules of the server you play on before using it.

## Build

Requires JDK 21. From the project root run:

```bash
gradle build
```

The remapped mod JAR is written to `build/libs/DoubleClick-1.0.0.jar`.

GitHub Actions also builds the project on each push to `main`. Download the JAR from the **DoubleClick-Fabric-1.21.11** workflow artifact.
