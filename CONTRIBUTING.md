# Working on My Girlfriend's Mods

This repo is **private**. Please don't share builds, screenshots or plans outside the team (it's a gift).

## Setup (coders)
1. Install Git, JDK 25 (Eclipse Adoptium) and IntelliJ IDEA (+ the "Minecraft Development" plugin).
2. Clone the repo and open the folder in IntelliJ. Set Project SDK and Gradle JVM to Java 25.
3. Run `.\gradlew.bat runClient` to launch Minecraft with the mod.

## Setup (artists / animators)
- Use **Blockbench**. Save your working files (`.bbmodel`) in `art/`:
  - `art/models/` models (guns, weapons, blocks, mobs)
  - `art/textures/` source textures (PSD/Aseprite/etc. are fine here)
  - `art/animations/` exported animation files
- Final in-game files (textures, models, animation JSON) go under
  `src/main/resources/assets/my_girlfriends_mods/`. A coder can help wire them in.
- Gun and weapon animations will most likely use an animation library such as GeckoLib
  (we'll confirm Minecraft 26.4 support before starting). In Blockbench that means the
  GeckoLib plugin and "GeckoLib Animated Model" project type. Ask before you start a big model
  so we use the right format.
- Keep the Minecraft look: 16×16 pixel textures per block, chunky shapes, limited palettes.

## Ideas
Have an idea for the mod? Add it to [IDEAS.md](IDEAS.md) under **New ideas**. You can edit it
right on the GitHub website (pencil icon) and commit straight to `main`.

## How we work with Git
- `main` should always launch. Don't push broken code straight to `main`.
- Make a branch per feature: `feature/flintlock-pistol`, `art/oven-model`, `fix/oven-crash`.
- Open a pull request into `main` and ask Justys to review.
- Link your work to an issue and milestone when there is one.
- Commit messages: short and clear, e.g. `Add flintlock pistol model and idle animation`.

## Never commit
- API keys, passwords or tokens (later AI features will use server config files that are git-ignored)
- `build/`, `run/`, `.gradle/`, test worlds, or compiled `.jar` files (attach jars to GitHub Releases instead)
