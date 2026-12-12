# MGM romance quest builder

Builds the romance quests (224 hand-written quests) in the Quest Journal format. Design and full catalogue:
[docs/ROMANCE_QUESTS.md](../../docs/ROMANCE_QUESTS.md).

## Run it
Needs Python 3.10+ and nothing else.

```
python3 tools/romance_quests/build.py build/romance
```

Output in `build/romance/`:
- `data/my_girlfriends_mod/quest/romance/**.json`: the quests (copy into `src/main/resources/data/my_girlfriends_mod/quest/`)
- `assets/my_girlfriends_mod/lang/en_us.romance_quests.json`: the text (merge into `en_us.json`)
- `catalogue.tsv`, `new_items.txt`

## Change things
Each `content_*.py` file holds one group of quests written with the small DSL in `dsl.py`. Edit the text
or add a `quest(...)` call, then rebuild. The build stops on broken quests (missing stages, unreachable
endings, unknown types, unknown pronoun tokens), franchise names, and wording that breaks the content
rules (PG-13 for standard quests, no explicit wording in `mature/` quests).
