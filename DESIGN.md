# My Girlfriend's Mods (MGM) — Design summary

Condensed from Justys's ChatGPT planning chat ("Emilie's Minecraft Mod"), read on 10 Dec 2026.
Status: **design only. No code, project or GitHub repo exists yet.**

## What this actually is
A **custom Fabric mod written in Java** (not a pack of existing mods). It can later be bundled
into a modpack and run on a multiplayer server.

## Technical decisions
| Item | Decision |
|---|---|
| Minecraft | Java Edition **26.4** (released 8 Dec 2026) |
| Loader | Fabric (Loader 0.20.1+, Fabric API for 26.4) |
| Build | Gradle 9.8.0, Fabric Loom 1.19 |
| Java | JDK 25 (Adoptium, Windows x64 MSI) |
| IDE / art | IntelliJ IDEA (+ Minecraft Development plugin), Blockbench |
| Template options | Java (not Kotlin), Data Generation on, Split client/common sources on |
| Mod name / ID | My Girlfriend's Mods / `my_girlfriends_mods` |
| Package | `com.justys.mygirlfriendsmods`, main class `MyGirlfriendsMods.java` |
| gradle.properties | `mod_version=0.0.1`, `maven_group=com.justys.mygirlfriendsmods`, `archives_base_name=my_girlfriends_mods` |
| Version control | Private GitHub repo `My_Girlfriends_Mods` (surprise-friendly) |
| Suggested folder | `C:\MinecraftModding\My_Girlfriends_Mods\` |

## Her original wishlist (the confirmed core)
- Guns
- Randomly spawning medieval towns with populations, shops, lords, kings and guards
- New animals and enemies; mythological creatures from many cultures
- Twilight-style vampires and werewolves as handsome men she can romance
- Baking: new foods, oven, fridge, cupboard storage, baking tools

## Systems Justys later confirmed
1. **Vampire & werewolf civilizations** — opposing factions. Vampires: wealthy, elegant underground cities (gothic, crimson/gold, glowing gardens). Werewolves: surface forest/mountain kingdoms. Villages / towns / capitals. Can't be trusted by both sides.
2. **NPC dialogue & AI quests** — persistent NPCs (personality, memory, profession), quest chains, branching outcomes, quest journal. AI writes story as JSON; Java validates and runs it; offline fallback required.
3. **Transformation** — players start human; becoming a vampire/werewolf requires reaching *Soulmate* with a partner of that species + a quest chain + consent. Separate species XP, levels (max 50), skill trees. Vampires: blood + sunlight weakness. Werewolves: rage, moon phases, silver weakness, forms (human / quasi-beast / full werewolf / wolf).
4. **Rogues & Hunters** — feral vampires (humanity stat), packless rogue werewolves, an enhanced-human Hunters faction (Witcher-like) that players can join, with alchemy/toxicity, contracts and a bestiary.
5. **Cults, familiars & servitude** — human cults worshipping each species (never get transformed), vampire familiars, captive humans in some kingdoms, liberation quests.
6. **Hunter companions** — hire Hunter NPCs, party size grows with level, commands, loyalty, downed system.
7. **Multiplayer & player romance** — works on dedicated Fabric servers from day one; server-authoritative; players can romance, marry, share homes, have cross-faction "forbidden" romance, soulmate co-op abilities; a level-30+ supernatural player can transform their human soulmate; server config toggles for every system; faction PvP off by default.

## ChatGPT's proposed milestone order
0.0.1 dev environment working → 0.1 baking ingredients/items + creative tab → 0.2 kitchen blocks & furniture
→ 0.3 cooking/baking system → 0.4 firearms → 0.5 animals → 0.6 mythological creatures → 0.7 NPCs & dialogue
→ 0.8 vampires/werewolves & relationships → 0.9 settlements → 0.10 kingdoms → 0.11 integration → 1.0 release.

## Where the chat left off
Setup checklist for 0.0.1 was 0/10 done: install JDK 25, IntelliJ plugin, generate Fabric 26.4 project,
open in IntelliJ, set SDK/Gradle JVM, set mod version + main class, `gradlew runClient`, `gradlew build`,
create private GitHub repo. First content lesson planned: Flour, Butter, Dough, Rolling Pin, Mixing Bowl, Cupcake.

## Notes added by Claude
- Fabric announced 26.4 support on 8 Dec 2026 (Loom 1.19, Gradle 9.8.0). 26.4 has breaking changes
  (renderer/screen registration moved to client registries, GUI rendering changes, data-driven dispensing),
  and the main Fabric docs still target 26.1.2/26.2, so some tutorials will be slightly out of date.
- Scope is very large. Shipping a small playable version early (baking + oven) keeps it fun and gives her something to play soon.
