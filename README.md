# stils client (Minecraft 1.21.11 / Fabric)

## Build
Requires JDK 21. Run `./gradlew build` (Linux/macOS) or `gradlew.bat build` (Windows). GitHub Actions also builds the project on every push to `main`.

The distributable mod JAR is written to `build/libs/`. Install it in `.minecraft/mods/` with Fabric Loader and Fabric API for Minecraft 1.21.11.

## Controls
- **Right Shift** — open/close the Liquid Glass ClickGUI.
- Left-click a module to select it; right-click to toggle it.
- Module settings and enabled states are saved to `config/stils-config.json` when the screen closes.
