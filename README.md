# My Girlfriend's Mod (MGM)

A personal Fabric mod for Minecraft Java 26.4. Design notes are in [DESIGN.md](DESIGN.md).

**New to the team? Start with [CONTRIBUTING.md](CONTRIBUTING.md).**

**Got an idea? Add it to [IDEAS.md](IDEAS.md).**

**Crafting recipes:** see [docs/RECIPES.md](docs/RECIPES.md).

**Baking & cooking design:** see [docs/BAKING_AND_COOKING.md](docs/BAKING_AND_COOKING.md).

**Quest journal design:** see [docs/QUEST_JOURNAL.md](docs/QUEST_JOURNAL.md).

**Kingdoms, towns & villages design:** see [docs/KINGDOMS_AND_SETTLEMENTS.md](docs/KINGDOMS_AND_SETTLEMENTS.md).

## Run it
1. Install JDK 25 (Eclipse Adoptium, Windows x64 MSI).
2. Open this folder in IntelliJ IDEA (File → Open). Set Project SDK and Gradle JVM to 25.
3. Run `.\gradlew.bat runClient` (or the Gradle task fabric → runClient).
4. Look for `My Girlfriend's Mod is loading!` in the console.

Build a jar with `.\gradlew.bat build` → `build/libs/`.
Test on a server with `.\gradlew.bat runServer`.
