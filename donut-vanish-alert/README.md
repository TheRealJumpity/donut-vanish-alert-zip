# Donut Vanish Alert (Fabric 26.2, client-side)

Plays the elder guardian curse sound, shows a red title "<Name> is watching you.",
and a full-screen elder-guardian-style overlay with that player's actual face
whenever a vanished (tab-hidden) or spectator-mode player appears within radius.

## Build

You already have gradlew, so either:

**Option A (keep your wrapper):** copy `gradlew`, `gradlew.bat` and
`gradle/wrapper/gradle-wrapper.jar` from your existing 26.2 project into this
folder, then run:

    ./gradlew build

**Option B:** run `gradle wrapper --gradle-version 8.14.3` once (needs Gradle
installed), then `./gradlew build`.

The jar lands in `build/libs/`. Drop it in your `mods` folder (Fabric Loader +
Fabric API installed) - NOT the plugins folder, it is a client mod.

## Setup notes

1. Fill `gradle.properties` with the exact 26.2 versions from
   https://fabricmc.net/develop (mine are best-guess placeholders).
2. Three spots are version-sensitive in 26.2 Yarn mappings, marked `[26.2]` in
   the code: `getSkinTextures()`, `RenderPipelines.GUI_TEXTURED`, and the
   `drawTexture(...)` overload. If the build errors on one, open the class in
   your IDE and swap the equivalent - the logic stays the same.
3. Press **K** in game to test the full effect before a real detection.
4. Config: `.minecraft/config/donut_vanish_alert.json` (radius, per-player
   cooldown, ignore list for NPC names, toggle invis-flag alerts).
5. If legit invis-potion players false-positive, set `alertOnInvisibleFlag: false`
   - spectator + tab-leak detection still works.
6. Check DonutSMP rules; vanish detectors are a gray area on most servers.
