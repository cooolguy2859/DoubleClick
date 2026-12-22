# LSN+ Addon — Minecraft 26.3

Client-side Fabric visual timing tester.

## Included

- Configurable keybind to run a visual timing sequence (default: F8).
- Configurable keybind to open the settings screen (default: F9).
- A first action-bar pulse, followed by a second pulse exactly two client ticks later.
- Settings screen with toggles for debug messages and action-bar feedback.
- JSON configuration saved to `config/lsn-plus-addon.json`.

## Scope

This is a generic, non-combat visual timing demo. It does not inspect weapons, targets, shield states, attack input, or entities. It does not animate or execute attacks, deal damage, or send gameplay packets.

## Build

Minecraft 26.3, Java 25, Gradle 9.6.0, Fabric Loom 1.17.21, Fabric Loader 0.20.1, Fabric API 0.170.0+26.3.

```bash
gradle build
```

The JAR is written to `build/libs/LSNPlusAddon-1.0.0.jar`.
