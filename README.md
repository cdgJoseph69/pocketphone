# Pocket Phone (Fabric, Minecraft 26.3)

A craftable phone. Right-click it to open a home screen with six apps:

| App | What it does |
| --- | --- |
| Messages | Conversation list and chat bubbles. Sends with the vanilla `/msg` command and records whispers you send and receive. |
| Contacts | Everyone else online. Tap a name to start a chat. |
| Camera | "Photo mode": hides the HUD so you can press F2 for a clean screenshot. The HUD returns after the shot. |
| Notes | Saved notes (config/pocketphone/notes.txt). |
| Clock | Real-world time and date, plus a stopwatch. |
| Settings | Wallpaper (5 gradients) and 12/24-hour clock. |

**Recipe:** iron ingots around the edge, a glass pane on top and a redstone dust in the middle:

```
I G I
I R I
I I I
```

Messages and Contacts need other players, so they are empty in single-player.
The item has to exist on the server too, so for multiplayer the server needs the mod.

## Build without installing anything (GitHub)

`.github/workflows/build.yml` tells GitHub to build the mod for you. Put the project in a free GitHub repository, open the **Actions** tab, wait for the "Build mod" run to finish, and download the `pocketphone-jar` file from the bottom of that run's page. (`github-build-workflow.yml` is a visible copy of the same file, in case your computer hides the `.github` folder.)

## Build and run

You need **Java 25** and (for the IDE) **IntelliJ IDEA 2025.3 or newer**.

1. Get the Gradle wrapper files. This folder only has `gradle-wrapper.properties` (Gradle 9.6.0). Either
   - run `gradle wrapper --gradle-version 9.6.0` if you have Gradle installed, or
   - copy `gradlew`, `gradlew.bat` and `gradle/wrapper/gradle-wrapper.jar` from Fabric's example mod
     (github.com/FabricMC/fabric-example-mod) into this folder.
2. Set `mod_author` in `gradle.properties`.
3. `./gradlew runClient` starts Minecraft 26.3 with the mod loaded (use `gradlew.bat` on Windows).
4. `./gradlew build` produces `build/libs/pocketphone-1.0.0+mc26.3.jar`. Put it in your `mods` folder next to Fabric API for 26.3.
5. In-game: `/give @s pocketphone:phone` or craft it.

Versions used (from Fabric's 26.3 post and a published 26.3 mod): Loader 0.19.5, Loom 1.17, Gradle 9.6.0, Fabric API 0.163.0+26.3. Newer 26.3 builds of Fabric API should also work.

To publish on Modrinth, follow `PUBLISHING.md`; the page text is in `modrinth/`.

## If it does not compile

This was written without being able to compile it. Likely trouble spots, in order:

1. `ChatCapture`: delete the file and the `ChatCapture.register()` line in `PocketPhoneClient`. Sending still works; only history is lost.
2. `PhoneData.onlinePlayers`: `getProfile().name()` may be `getName()` on your build.
3. `PhoneCamera`: `options.hideGui` / `options.keyScreenshot` moved or renamed.
4. `PhoneScreen.extractBackground` or `extractRenderState`: "does not override" means that signature differs. Send me the error.

## Layout

```
src/main/java/com/example/pocketphone/
  PocketPhone.java      mod entrypoint
  ModItems.java         registers the item + creative tab entry
  PhoneItem.java        right-click opens the screen (client only)
  client/
    PhoneScreen.java    the phone UI: all pages and drawing
    PhoneData.java      message threads, contacts, stopwatch
    PhoneStorage.java   notes + settings on disk
    PhoneCamera.java    photo mode
    ChatCapture.java    reads whisper messages for the history
    Wallpapers.java     wallpaper gradients
modrinth/               summary, description and changelog text for the Modrinth page
```
