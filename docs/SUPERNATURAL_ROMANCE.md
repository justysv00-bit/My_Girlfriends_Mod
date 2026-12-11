# My Girlfriend's Mods: Supernatural romance design

Research notes and original mechanics for milestone **0.8.0 (Vampires, werewolves & romance)**, with hooks into 0.7 (NPCs & quests), 0.10 (kingdoms, Hunters, cults) and 0.11 (player romance & marriage).

Written 10 Dec 2026. Rating target: **romantic, PG-13**. Kisses, hand-holding, embraces, dances, fade-to-black; no explicit content, no gore beyond vanilla Minecraft.

---

## 1. How this research was done (and the originality rule)

Claude can't watch films, TV or read the actual manga pages. Instead this draws on published plot summaries, critics' reviews and fan/academic analyses of:

- **Twilight** (2008 film, dir. Catherine Hardwicke) and the wider saga
- **The Vampire Diaries** (TV, developed by Kevin Williamson & Julie Plec)
- **Vampire Knight** (manga/anime by Matsuri Hino)

Only **genre themes and tropes** are taken from them (things like "forbidden romance", "the monster fighting his nature", "a rivalry between two supernatural peoples"). These are shared across the whole paranormal-romance genre and aren't owned by any one work.

**Originality rule for the mod:** no characters, names, places, families, plot events, quotes or signature visuals from these works. Every NPC, faction, location, quest and line of dialogue in MGM is invented. The checklist in section 9 is there to keep it that way as content gets written.

---

## 2. What the three works have in common

| Theme | How it shows up across the genre | Why it works for a romance mod |
|---|---|---|
| **Dangerous devotion** | The love interest is powerful and could hurt the heroine, and chooses restraint out of love. | The partner's *self-control* becomes something the player sees grow over time. |
| **The monster with a conscience** | Vampires struggle with hunger and guilt; some give up, some "switch off" their feelings, some fight it. | A **Humanity / Restraint** stat that moves with player choices and gives real stakes. |
| **Two rival peoples** | Vampires and werewolves (or vampires and hunters) have old grudges; the human in the middle becomes the bridge or the spark. | Fits MGM's two-kingdom design and the "can't be trusted by both sides" rule. |
| **Protective partners** | Werewolves especially are loyal, warm, territorial, pack-first. | Werewolf romance can feel very different from vampire romance (warmth vs. elegance). |
| **Secrecy and the reveal** | The human slowly discovers what their love interest really is. | A natural first quest chain: suspicion, investigation, reveal, choice. |
| **Love triangles / rival suitors** | Two suitors from opposite sides; jealousy, competing gestures. | Optional rival-suitor events, never forced, and the player can always decline. |
| **Transformation as commitment** | Becoming one of them is the ultimate, irreversible choice, made out of love, with consent debated. | Exactly MGM's Soulmate + consent transformation design. |
| **Old blood, old rules** | Ancient nobility, councils, laws about secrecy and turning humans. | Vampire court politics, laws that quests can break or uphold. |
| **School / town as a safe zone** | A neutral place where humans and supernaturals mix under a truce. | A **Neutral Haven** structure where both factions can meet peacefully. |
| **Fallen / feral ones** | Some vampires lose themselves completely and become beasts; hunters exist to stop them. | Already in the design as feral vampires, rogue werewolves and Hunters. |
| **Bonds of blood and memory** | Blood shared as intimacy and trust; forgotten or hidden memories returning. | Gentle "trust bond" mechanics, and memory-fragment quests. |

---

## 2b. Deeper research: what fans and critics say (and what MGM does with it)

Added after a second, wider pass: wikis, fan discussions and rankings, critics' reviews, academic and genre analyses. Text sources only.

### What audiences love
| Finding | Where it comes from | MGM mechanic |
|---|---|---|
| **The slow burn is the reward.** Glances, small touches and banter before the first kiss matter more than the kiss. Fans dislike couples that skip the build-up. | TV Fanatic on slow-burn romance; fan rankings of Vampire Diaries couples | Affection gains get smaller the faster you rush (diminishing returns per day). Each stage has a **"first time" moment** (first hand-hold, first kiss) that plays once, with special dialogue, and is saved as a memory. |
| **Conflict deepens the bond.** Relationships that survive a disagreement feel real. | Same | **Quarrel events**: occasionally the partner disagrees with a player choice (siding with Hunters, breaking a promise). Talking it through properly gives *more* affection than never quarrelling. |
| **Friendship first.** Couples built on friendship rank among fans' favourites. | Fan couple rankings (Vampire Diaries) | Friend stage has its own content (favours, sparring, cooking together) so it isn't a grind to skip. |
| **Enemies-to-lovers.** Starting hostile and slowly earning respect is a top fan trope. | SyFy on enemies-to-lovers; TV Insider rankings | New optional start: some NPCs begin at **Rival** (stage −1) if the player is aligned with the opposite faction. Winning their respect unlocks a unique "grudging respect" line set. |
| **The vampire as aspirational.** Wealth, elegance, beauty, strength, plus restraint. Audiences want to *be* them or be *with* them. | Screen Rant expert interview on Twilight's vampires; University of Melbourne "Dark Imaginings" | Vampire estates and courts should feel luxurious (gold, velvet, glowing gardens). Restraint is shown as admirable: partner gets a visible **"Restraint" badge** when they resist hunger for you. |
| **The vampire as outsider.** Modern romantic vampires feel, grieve and love; they mirror a heroine who also feels like an outsider. | University of Melbourne gothic research | Partners have their own **backstory memories** unlocked at Confidant; they open up about loneliness, and the player can share theirs back. |
| **Coexistence is the happy ending.** Post-2000 paranormal romance often ends in empathy between supernatural peoples rather than one side winning. | Same | Strengthens the **Peacemaker** quest as the "golden ending" for the kingdoms. |
| **Werewolf packs: hierarchy, loyalty, shared minds, soul-bonds.** Genre lore commonly includes an alpha whose order can't be refused, a pack that shares thoughts, and a once-in-a-lifetime bond to one person that makes the whole pack protect them. | Looper's overview of Twilight wolf lore; Book Riot "Fated Mates"; genre trope lists | Original versions below: **Pack Song**, **Alpha's Word** and **Heart-Mark**. |
| **The humanity switch as grief.** Critics read the Vampire Diaries' "switch" as a metaphor for shutting down after loss; the way back is love, compassion and memories of loved ones. | The Statesman; Americana E-Journal | Expands **Cold Heart** (quest 7.6): triggered by grief (partner loses someone), cured by **memory visions** of shared moments and loved ones, not by force. |
| **Trope list from the genre:** mortal loves immortal, the rake, the "not good enough" love interest, centuries-wide age gap, mentor romance, protective size contrast, fated mates. | Jones Novel Editing; Book Riot; Medium genre essays | Feeds the archetype traits in section 3 (see new **traits** table). |

### What critics warn against (MGM avoids it)
Critics of these works repeatedly point out a few problems. Since this mod is a gift, the romance should feel *safe and sweet*, so MGM deliberately designs around them:
- **Controlling or stalking behaviour framed as love** (watching her sleep, deciding things "for her own good"). → MGM partners **ask, never decide for you**. Protectiveness shows up as offering help, not blocking choices.
- **A passive heroine with no agency** who exists only to be fought over (a common Vampire Knight critique). → The player is the hero: they lead quests, protect the partner too, and every romantic step is the player's choice.
- **Power imbalance never addressed** (one partner depending on the other's blood). → Blood-sharing is **mutual and optional**: a vampire partner may ask once, at Soulmate, and is happy either way. Normal play uses blood bottles and animal blood.
- **Characters who never grow.** → Each partner has a **personal arc**: 3 growth beats tied to stages (e.g. the Lone Wolf learns to trust a pack; the Charming Rogue stops hiding behind jokes).
- **Love triangles that drag on.** → The Two Suitors event (7.5) resolves within one chain and can be turned off.

### New mechanics from this pass

**Heart-Mark (werewolf soul-bond).** Original take on the fated-mate trope. At Soulmate, a werewolf partner's mark appears on the player (cosmetic glowing paw on the hand in the HUD). While marked: every member of that pack treats the player as protected family; rogue werewolves hesitate before attacking; partner can always sense the player's direction (compass needle). Strictly between adults who chose each other; never "automatic" or one-sided.

**Pack Song (shared minds).** Once the player is Devoted to a werewolf, they hear the pack: short chat-like messages from pack NPCs about nearby danger, hunts and gossip. Werewolf players in a pack (multiplayer) get a private pack chat channel.

**Alpha's Word.** The pack alpha can give one order per quest that pack NPCs can't refuse. Quest twist: the alpha orders your partner away from you, and the player must win the alpha over or the partner must challenge for rank (Reluctant Alpha arc).

**Restraint moments.** When a vampire partner's restraint drops near the player and recovers instead of breaking, a short scene plays (partner steps back, eyes stop glowing, apologises) and a big affection boost follows. This is the genre's signature "dangerous devotion" beat, done gently.

**Memory book.** Every "first time" moment, date location and gift is written into a **Memory Book** item both partners carry. It's used in the Cold Heart cure and makes a lovely keepsake for a real-life couple playing together.

**Quarrel & make-up.** Partner raises a disagreement; dialogue choices: listen, apologise, explain, or storm off. Making up properly (gift + talk + return to a shared place) leaves affection *higher* than before.

**Rival start (enemies-to-lovers).** Opposite-faction NPCs may start at Rival: insults, duels, sabotage. Beating them fairly in a duel, saving them, or keeping their secret moves them to Stranger with a special respect flag that unlocks unique banter forever.

### New personality traits (randomly assigned, 2 per NPC)
| Trait | Effect |
|---|---|
| **Not Good Enough** | Shy about affection; compliments are worth double, but they refuse the first confession. |
| **Old Soul** | Centuries old; tells stories of lost eras; loves antiques and history books. |
| **Rake** | Flirts with everyone at first; becomes faithful after Beloved (a growth beat). |
| **Mentor** | Teaches the player a skill (swordplay, herbalism, hunting) as dating activities. |
| **Gentle Giant** | Huge and strong but soft-spoken; carries the player across rivers and snow. |
| **Night Owl / Early Riser** | Changes which hours they're happiest to see you. |
| **Bookish** | Loves written-book gifts, especially ones the player wrote. |
| **Hot-Headed** | Rage/jealousy builds faster; apologies are heartfelt. |

---

## 3. Romanceable NPC archetypes (original)

Each romanceable NPC gets one **archetype** (drives dialogue tone and what they like) plus random traits. These are generic genre types, not specific characters.

### Vampire archetypes
| Archetype | Personality | Loves | Dislikes |
|---|---|---|---|
| **The Restrained Aristocrat** | Formal, old-fashioned, protective, guilty about his nature | Music, books, quiet stargazing, roses | Recklessness, the player getting hurt |
| **The Charming Rogue** | Teasing, witty, hides a soft heart behind bad behaviour | Banter, wine-coloured gifts, daring quests | Being lectured, boring dates |
| **The Melancholy Scholar** | Centuries of memories, gentle, nostalgic | Old artefacts, maps, baked goods (he can't eat them but loves the smell) | Cruelty to humans |
| **The Court Heir** | Duty-bound noble, torn between his house and the player | Formal dances, jewellery, loyalty | Being treated as only a title |

### Werewolf archetypes
| Archetype | Personality | Loves | Dislikes |
|---|---|---|---|
| **The Loyal Protector** | Warm, steady, fiercely protective, a little hot-headed | Hearty food, campfires, long walks in the forest | Vampires flirting with the player |
| **The Wild Heart** | Playful, restless, adventurous, lives for the full moon | Races, hunting trips, flowers he picked himself | Being caged, city life |
| **The Reluctant Alpha** | Responsible for a pack, serious but tender in private | Honest talk, handmade gifts, helping the pack | Lies, disrespect to his pack |
| **The Lone Wolf** | Packless, guarded, slowly lets the player in | Patience, quiet company, the moon | Crowds, pity |

*(MGM's wishlist says "handsome men she can romance". The archetypes are written gender-neutral in code so a server config can allow any gender of partner for any player.)*

---

## 4. Relationship stages

Replaces/extends the planned 0.8 relationship levels. Affection points are hidden; the player sees the stage name and a heart meter.

| Stage | Affection | What unlocks | Typical gate |
|---|---|---|---|
| −1. **Rival** *(optional, opposite faction only)* | — | Insults, duels; earn respect to reach Stranger | Duel, rescue or kept secret |
| 0. **Stranger** | 0 | Small talk, can give gifts | — |
| 1. **Curious** | 10 | NPC remembers your name, asks questions about you | Meet 3 times |
| 2. **Friend** | 25 | Follow/escort, simple favours, first personal quest | Complete "First Favour" quest |
| 3. **Confidant** | 45 | The **Secret Reveal** (if you didn't already know their nature), trust conversations | Reveal quest chain |
| 4. **Courting** | 65 | Dates, hand-holding, compliments, gift preferences fully revealed | Player chooses "Ask to court" |
| 5. **Beloved** | 80 | Kiss, embrace, slow dance, partner fights beside you, jealousy events | Courtship quest + no betrayal in last 7 days |
| 6. **Devoted** | 90 | Moving in, shared home bed/chest, partner gifts you items, partner's faction warms to you | "Meet the Family" quest (court or pack) |
| 7. **Soulmate** | 100 | Soulmate bond, co-op abilities, transformation offer, marriage | Soulmate Trial quest + consent prompt |

**Decay & recovery:** affection slowly drifts down if you ignore a partner for many days (never below the stage gate already passed, so nobody loses progress just for being away). Breaking a promise or betraying their faction drops affection sharply and may trigger a **Heartbreak** state that needs a reconciliation quest.

**Consent everywhere:** every step up from Courting asks the player with a clear Yes / Not yet choice. Saying "Not yet" never costs affection.

---

## 5. Love interactions

All interactions are short animations + a heart/particle effect + a dialogue line. Each has a cooldown so it stays special.

### Everyday (Friend and up)
- **Talk** – mood-aware chat; the NPC remembers recent events (you were hurt, you built a house, it's a full moon).
- **Give gift** – liked/loved/disliked gifts per archetype. Baked goods from the baking system are great gifts (ties 0.1–0.3 into romance).
- **Walk together** – partner follows you; affection ticks up while you explore together.
- **Compliment / Tease** – choice of tone; archetypes react differently.

### Romantic (Courting and up)
- **Hold hands** – both walk linked; small speed boost at night for vampire partners, in forests for werewolf partners.
- **Picnic date** – place a picnic blanket block, put food on it, sit together.
- **Stargazing** – lie on a grassy hill at night; shooting-star particles; special lines on new and full moons.
- **Slow dance** – near a music source (jukebox / lute NPC); both play a dance animation.
- **Serenade / read aloud** – partner plays an instrument or reads from a book you gave them.

### Beloved and up
- **Kiss / embrace** – heart particles, brief regen buff.
- **Protective stance** – partner steps between you and danger; vampires shield, werewolves charge.
- **Gift from partner** – partner occasionally leaves a gift in your shared chest (rose, moonstone, carved wooden wolf, old locket).
- **Love letter** – written book item delivered by a bat (vampire) or left on your doorstep (werewolf).

### Species-flavoured moments
- **Vampire:** moonlit balcony talks, carriage rides between estates, masquerade balls, the partner showing you their glowing underground garden, the partner refusing to drink from you (a trust moment, not a bite).
- **Werewolf:** campfire stories with the pack, running together through the forest on the full moon (player rides the wolf-form partner), howling contest, the partner carving you a keepsake.

---

## 6. Vampire & werewolf behaviours (NPC AI)

### Vampire partner / NPC
- **Restraint meter (0–100).** Drops when the vampire is hungry, wounded or near spilled blood; rises with blood-bag gifts, rest and kindness. Low restraint = they keep their distance, apologise, ask you to leave. Zero restraint on a feral NPC = it attacks. A romanced partner **never** attacks the player; they flee instead and you get a "Bring them back" quest.
- **Humanity stat** (from the design doc): long-term, moved by moral choices in quests. Very low humanity unlocks the **Cold Heart** state: the vampire stops showing feelings. Bringing them back is a quest (memories, old keepsakes, a confession).
- **Sunlight:** hides indoors by day unless wearing a crafted **sun charm** (a gift the player can make, big affection boost).
- **Old-world manners:** bows, offers an arm, gets jealous quietly (goes silent, sends letters).
- **Senses:** can tell when the player is hurt or afraid and comes to find them.

### Werewolf partner / NPC
- **Rage meter** (from the design doc): fills in combat, when the player is threatened, or near vampires. High rage = involuntary shift to quasi-beast form. Calming interactions (talk, hold hands, food) lower it.
- **Moon phases:** full moon = stronger, restless, wants to run; new moon = tired, cuddly, more open to deep talks.
- **Pack instinct:** treats the player as pack after **Devoted**; other pack members become friendlier.
- **Territorial:** growls at vampire NPCs near the player; jealousy is loud (confronts rivals) rather than quiet.
- **Warm-blooded:** being near a werewolf partner in snow biomes keeps the player from freezing.

### Rivalry behaviours
- Vampire and werewolf NPCs in the same area keep distance, trade insults, and may duel if both rage/pride are high.
- A player courting someone from one side gets a reputation hit with the other side, unless they hold the **Peacemaker** title (see quests).

---

## 7. Quest lines (all original)

Written as quest chains for the 0.7 quest system; the AI story engine (0.11) can generate variations within these templates.

### 7.1 "Something Different About Them" (Stranger → Confidant)
1. A charming newcomer in a nearby town only appears at dusk / only during certain moon phases.
2. Investigate odd clues: an animal attacked in the woods, a person who never eats, a missing lantern-keeper.
3. Talk to the local herbalist, who knows old legends.
4. Confront the NPC. They reveal their nature (cutscene-lite: eyes glow, or partial shift).
5. **Choice:** keep the secret (affection up) / tell the town (affection down, Hunters notice you) / ask to know more (unlocks Confidant).

### 7.2 "The Neutral Haven" (Friend+, faction intro)
An old academy / abbey on a river border where humans, vampires and werewolves study under a fragile truce. The player helps keep the peace: escort students, settle a dorm dispute, stop a smuggler bringing silver in. Ends with the player able to visit both factions' sides safely. *(Genre trope: the shared school/town as neutral ground; the setting, names and events are original.)*

### 7.3 "Courtship" (Confidant → Beloved)
Archetype-specific tasks, e.g.:
- Aristocrat: attend a masquerade at the underground city and survive the court's judgement.
- Charming Rogue: win back a family heirloom he lost at cards.
- Loyal Protector: help build a cabin at the forest edge.
- Wild Heart: win the full-moon race against his packmates.

### 7.4 "Meet the Family" (Beloved → Devoted)
- **Vampire court:** the partner's elder demands proof that a human can be trusted. Three trials: discretion (keep a secret under questioning), grace (a formal dance), courage (retrieve a relic from a feral nest).
- **Werewolf pack:** the alpha tests loyalty: share a hunt, defend the den during a rogue attack, share a meal at the pack fire.

### 7.5 "Two Suitors" (optional rival event, Beloved)
A second NPC from the **opposite** species also falls for the player. Short event chain with competing gifts and a jealous standoff. The player chooses: stay with current partner (rival becomes a friend or a bitter enemy, depending on how kindly they're turned down), or switch (big heartbreak quest for the old partner). Can be turned off per-player in settings and server config.

### 7.6 "Cold Heart" (recovery quest)
Triggered if a vampire partner's humanity drops too low after a tragedy (a faction war loss, a quest gone wrong). The partner withdraws emotionally. The player gathers memory keepsakes from past dates (the game records them), retells shared moments in dialogue, and finishes with a heartfelt confession at the first date location.

### 7.7 "The Hunt for the Fallen" (Hunters crossover)
A feral vampire / rogue werewolf is terrorising villages. It turns out to be someone your partner once knew. Choices: let the Hunters kill it, help your partner try to save it (special potion questline), or end it yourself to spare your partner. Each changes Hunter reputation and partner humanity/rage.

### 7.8 "The Peacemaker" (kingdom-level, Devoted+)
The vampire and werewolf kingdoms edge toward war over a stolen relic. The player, trusted by one side through love, secretly works for peace: gather evidence, expose a cult framing both sides, broker a summit at the Neutral Haven. Reward: **Peacemaker** title (courting across factions no longer costs reputation with the other side). Failure = open war events (0.10).

### 7.9 "Soulmate Trial" (Devoted → Soulmate)
1. Partner gives the player a bonded keepsake (vampire: a blood-red gem; werewolf: a moonstone carved with their mark).
2. A danger separates you (abduction by rogues/cultists, or a curse). The player tracks the partner using the keepsake (it glows warmer when close).
3. Rescue, then a quiet moment where the partner speaks their vow.
4. **Consent prompt:** become Soulmates? Then a separate, later prompt for **transformation**. Transformation is never automatic, always optional, and the player can stay human forever as a Soulmate.

### 7.10 "Turning" (transformation chain, after Soulmate)
- **Vampire:** a ritual in the partner's ancestral crypt; three nights of fasting from normal food; wake as a fledgling with a thirst meter and tutorial quests from the partner.
- **Werewolf:** a bite given under the full moon at a sacred grove; the first uncontrolled shift; the pack helps you learn control.
- Both: the other faction now sees you as an enemy (per design doc); the Peacemaker title softens this.

---

## 8. Player ↔ player romance (0.11 multiplayer)

Same stage ladder as NPC romance, but stages are reached by **mutual** requests (both players accept). Extras:
- **Proposals and weddings:** crafted ring, wedding arch block, officiant NPC, guests get confetti particles.
- **Shared home:** both players get access to a shared chest/bed claim.
- **Forbidden romance:** a vampire player and a werewolf player can marry; both get a "Star-Crossed" title and a co-op quest to win their factions' approval.
- **Soulmate co-op abilities:** teleport to partner once per day, shared health when close, combo attack.
- **A level-30+ supernatural player can turn their human soulmate** (from the design doc), with a two-step consent prompt for the human player.
- **Server config:** toggle player romance, cross-faction romance, rival-suitor events, transformation, and jealousy events.

---

## 9. Originality checklist (use when writing any content)

Before adding any NPC, quest, item or line of dialogue, check:
- [ ] No names of characters, families, towns, schools, covens or packs from Twilight, The Vampire Diaries, Vampire Knight (or any other franchise).
- [ ] No re-enactment of a specific scene or plot event (e.g. a particular reveal, a specific battle, a specific death).
- [ ] No quoted or closely paraphrased dialogue.
- [ ] No signature visual from those works (e.g. a vampire whose skin sparkles in sunlight, a specific school uniform colour scheme, a specific ring or necklace that protects from the sun). Use MGM's own look: crimson/gold gothic vampires, forest/mountain werewolf culture.
- [ ] Generic tropes are fine (forbidden love, rival factions, hunger vs. restraint, protective wolves, neutral school).
- [ ] PG-13: romance is sweet, kisses fade to black; violence stays Minecraft-level.

---

## 10. Suggested build order inside 0.8.0

1. Relationship data (stages, affection, memory of events) saved per player per NPC, server-side.
2. 4 archetypes per species with gift preferences.
3. Everyday + romantic interactions (talk, gift, walk, hold hands, kiss) with animations.
4. Restraint/humanity (vampire) and rage/moon (werewolf) meters affecting behaviour.
5. Quest chains 7.1, 7.3 and 7.9 first; the rest (Haven, Peacemaker, Two Suitors) can follow in 0.9–0.11.

---

## Sources (summaries & analyses read)

- [Twilight (2008 film), Wikipedia](https://en.wikipedia.com/wiki/Twilight_(2008))
- [Roger Ebert review of Twilight](https://www.rogerebert.com/?p=54261)
- [NPR: Twilight for teens, a swooningly risky romance](https://www.npr.org/2008/11/21/97210195/twilight-for-teens-a-swooningly-risky-romance)
- [Deep Focus Review: Twilight](https://deepfocusreview.com/reviews/twilight/)
- [MUBI Notebook: Teenage Thirst, Twilight ten years later](https://mubi.com/notebook/posts/teenage-thirst-twilight-ten-years-later)
- [The Statesman: the humanity switch in The Vampire Diaries](https://www.thestatesman.com/entertainment/what-the-humanity-switch-in-the-vampire-diaries-teaches-us-about-grief-survival-and-feeling-too-much-1503555135.html)
- [Americana E-Journal: Switching it on/off, emotional performativity in The Vampire Diaries](https://ojs.bibl.u-szeged.hu/index.php/americanaejournal/article/view/45177/43828)
- [Den of Geek: The Vampire Diaries' return to its thematic roots](https://www.denofgeek.com/tv/the-vampire-diaries-return-to-its-thematic-roots)
- [TV Tropes: The Vampire Diaries (series)](https://tvtropes.org/pmwiki/pmwiki.php/Series/TheVampireDiaries)
- [TV Tropes: Vampire Knight](https://tvtropes.org/pmwiki/pmwiki.php/Anime/VampireKnight)
- [Anime News Network: Vampire Knight review](https://animenewsnetwork.com/review/vampire-knight/gn-5)
- [MyAnimeList: Vampire Knight](https://myanimelist.net/manga/618/Vampire_Knight)

Second pass (wider fan and critic sources):
- [Anime Feminist: Revisiting the popularity and cultural context of Vampire Knight](https://animefeminist.com/revisiting-the-popularity-and-cultural-context-of-vampire-knight)
- [TV Tropes: Vampire Knight YMMV (fan reception)](https://www.tvtropes.org/pmwiki/pmwiki.php/YMMV/VampireKnight)
- [TV Fanatic: Earn it, why TV romance works best when it takes its time](https://www.tvfanatic.com/earn-it-why-tv-romance-works-best-when-it-takes-its-time/)
- [Screen Rant: Vampire Diaries' best characters according to Reddit](https://screenrant.com/the-vampire-diaries-reddit-best-popular-characters/)
- [Comicbook.com: Best Vampire Diaries couples](https://comicbook.com/tv-shows/news/5-best-the-vampire-diaries-couples)
- [SyFy: Origins of the enemies-to-lovers trope](https://www.syfy.com/syfy-wire/enemies-to-lovers-fanfiction-trope-origins)
- [Looper: Rules werewolves follow in the Twilight films](https://www.looper.com/465362/rules-werewolves-have-to-follow-in-every-twilight-movie)
- [Twilight Saga Wiki: Imprinting](https://twilightsaga.fandom.com/wiki/Imprinting)
- [Screen Rant: Twilight's vampires' appeal explained by an expert](https://screenrant.com/twilight-saga-vampires-appeal-explained-expert-response/)
- [University of Melbourne: The vampire in paranormal romance and urban fantasy](https://library.unimelb.edu.au/asc/whats-on/exhibitions/dark-imaginings/gothicresearch/the-vampire-in-paranormal-romance-and-urban-fantasy)
- [Book Riot: Romance 101, fated mates](https://bookriot.com/romance-101-fated-mates/)
- [Jones Novel Editing: List of paranormal romance tropes](https://www.jonesnovelediting.com/blog/paranormal-romance-tropes)
