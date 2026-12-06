# Donut Vanish Alert 1.0.3

Fabric client mod for Minecraft 26.2.

## Features

- Press **K** to open the settings menu.
- Nearby player list, configurable detection radius, and alert duration.
- Invisible-player flag alerts, chat announcements, ignored players in the config file.
- Custom alert title, subtitle, and chat templates using `{player}` and `{reason}`.
- Custom alert text and accent colours using `#RRGGBB`.
- **Purple sky and purple fog rendering**, with independent toggles, separate hex colours, and an intensity control.
- The purple effect is applied to Minecraft's sampled environment colours, not drawn as a full-screen overlay. Changes take effect immediately while in a world.

## Build on Windows

1. Install a Java 25 JDK and make sure `java -version` reports 25.
2. Open this folder in Command Prompt or PowerShell.
3. Run `gradlew.bat build`.
4. The mod JAR will be in `build/libs/`.

The launcher downloads **Gradle 9.5.1**. Loom 1.17.11 requires Gradle plugin API 9.5.0 or newer; Gradle 9.2.1 is too old for this project.

## Build on Linux/macOS

Install Java 25, then run `./gradlew build`. The launcher downloads Gradle 9.5.1 if it is not already present in your Gradle user directory.

## Config

The file is `.minecraft/config/donut_vanish_alert.json`. Visual defaults are purple sky `#9254D1`, purple fog `#694187`, and 60% tint strength. You can edit these values in the K menu.

## Detection limitation

This is client-side. It can only inspect player entities the client receives. It cannot locate a player whose entity is completely removed from the client world by server-side vanish, and it cannot reliably detect a hidden spectator from coordinates alone. An invisibility flag is not proof that a player is using server vanish.
