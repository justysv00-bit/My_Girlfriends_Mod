# Blacksmithing

Realistic medieval smithing in five steps: **heat** the iron to the right colour, **hammer** it on an
anvil, **quench** it, **temper** it by its colours, and **finish** it on a grindstone. Every step can go
well or badly, which decides the item's quality (Cracked, Crude, Good, Fine, Masterwork).
Vanilla iron recipes stay; forged items are simply better. Hammering is done with timed blows on the
anvil block (a fully charged swing is a good blow).

Full proposal: the "Blacksmithing mechanics proposal" doc in the project. Sources: three videos read through
their transcripts (ASMR Historian "The Life of a Medieval Blacksmith", Townsends "The Most Important
Job In The World - The Blacksmith", Sleepless Historian "Why it Sucked to Be a Medieval Blacksmith").

## Heat bands

| Band | From | Good for |
|---|---|---|
| Black | below 550 °C | Nothing: hammering cold iron cracks it |
| Dull red | 550 °C | Light finishing, bending, quenching steel |
| Cherry red | 750 °C | Bending, punching, quenching steel |
| Orange | 900 °C | Drawing out (main shaping heat) |
| Yellow | 1,050 °C | Heavy shaping, upsetting |
| White | 1,200 °C | Forge welding |
| Sparking | 1,350 °C | Burnt: loses quality every second |

Hot iron cools in the air at 1.5 °C per tick (yellow to black in about 18 seconds).

## Phase 1 (done): heat

- **Forge** (stone bricks, iron, charcoal): right-click with charcoal or coal for 60 s of fire each, or a lava bucket for 5 minutes (you get the bucket back)
  (charcoal heats faster). Right-click with an iron ingot or workpiece to put it in (2 at a time).
  Right-click with **tongs** to take the hottest piece out. Empty hand shows the status.
- **Bellows** (planks, leather, iron): place next to the forge and right-click to pump. The fire goes
  from 1,150 °C to 1,400 °C while pumping, which is how you reach white heat (and how you burn iron).
- **Tongs**: hot metal (60 °C and up) in your hand burns you unless tongs are in your other hand.
- **Iron workpiece**: glows in its heat colour, and the tooltip shows the band and about how hot it is.

Code: `smithing/` package. Art and data: `scripts/smithing_assets.py`.

## Next phases

2. Hammer: smithing anvil, smith's hammer, chisel, punch; draw, upset, bend, punch, weld; stress and cracking.
   First recipes: nails, S-hooks, horseshoes, hinges.
3. Harden: steel, slack tub (water or oil), tempering colours, quality tiers, grindstone finishing.
4. Weld and connect: forge welding with sand flux, scrap recycling, Smithing XP, quests and trades.