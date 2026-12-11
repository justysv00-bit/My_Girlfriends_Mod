# MGM quest generator

Builds the profession quest pool (thousands of repeatable quests per faction) plus the hand-written
profession quests, as a data pack in the Quest Journal format. Design: [docs/PROFESSIONS_AND_FACTION_QUESTS.md](../../docs/PROFESSIONS_AND_FACTION_QUESTS.md).

## Run it
Needs Python 3.10+ and nothing else.

```
python3 tools/questgen/generate_quests.py --out build/questgen            # readable JSON
python3 tools/questgen/generate_quests.py --out build/questgen --compact  # minified, for shipping in the jar
python3 tools/questgen/generate_quests.py --out build/questgen --faction vampire --zip
```

Output:
- `data/my_girlfriends_mod/quest/generated/<faction>/<profession>/<template>/*.json`: generated quests
- `data/my_girlfriends_mod/quest/profession/...`: learn quests, rank-up trials, Master of the Craft, faction techniques
- `data/my_girlfriends_mod/profession/*.json`: profession definitions (ranks, XP curve, specialisations)
- `quest_catalog.tsv`: one row per quest, for browsing in a spreadsheet

Copy the `data/` folder into `src/main/resources/` (or a separate data pack) to ship it.
The same `--seed` always gives the same files.

## Change things
- New item, giver, event or wording: edit `questgen_data.py`.
- Rank-up trials and faction techniques: edit `questgen_core.py`.
- New quest shapes: add a `t_<name>` function to `generate_quests.py` and list it in `TEMPLATES`.

The script validates every quest and stops if any is broken (missing stages, dead-end choices, etc.).
