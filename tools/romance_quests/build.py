"""Build + validate MGM romance quests.

usage: python3 build.py <out_dir>
Writes <out_dir>/data/my_girlfriends_mod/quest/romance/**.json,
<out_dir>/assets/my_girlfriends_mod/lang/en_us.romance_quests.json and <out_dir>/catalogue.tsv.
Exits non-zero if validation fails.
"""
import json
import os
import re
import sys
from collections import Counter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import dsl  # noqa: E402
from dsl import MOD, STAGES, ARCHETYPES  # noqa: E402

import content_meet, content_build_up, content_courting, content_events  # noqa: E402,F401
import content_family_kingdom, content_recovery, content_soulmate, content_players  # noqa: E402,F401
import content_humans, content_anniversary, content_open, content_tropes, content_mature  # noqa: E402,F401

OBJECTIVE_TYPES = {"talk_to", "deliver", "collect", "craft", "bake", "kill", "go_to", "discover",
                   "interact", "relationship_stage", "reputation", "memory_recorded", "has_item",
                   "time", "choice", "escort", "survive", "together", "custom"}
REWARD_TYPES = {"affection", "memory", "relationship_stage", "reputation", "item", "title", "badge",
                "flag", "clear_flag", "unlock", "meter", "start_quest", "relationship_end",
                "transform", "marriage", "xp", "anniversary_mode",
                "make_romanceable", "affection_group"}
CATEGORIES = {"romance", "couple", "story"}
SCOPES = {"solo", "couple", "party", "server"}

# Originality guard (romance doc section 9): names and signature terms from Twilight,
# The Vampire Diaries and Vampire Knight that must never appear in MGM text.
DENY = ["edward", "bella", "jacob", "cullen", "swan", "forks", "volturi", "quileute", "carlisle",
        "esme", "alice", "jasper", "rosalie", "emmett", "renesmee", "imprint", "sparkl",
        "salvatore", "damon", "stefan", "elena", "gilbert", "mystic falls", "klaus", "mikaelson",
        "bonnie", "caroline", "tyler", "lockwood", "daylight ring", "kaname", "kuran", "zero kiryu",
        "kiryu", "yuki cross", "cross academy", "night class", "day class", "aido", "ichijo",
        "humanity switch", "flip the switch", "compulsion",
        # harem / reverse harem references researched 11 Dec 2026 (tropes only, never these names)
        "issei", "rias", "raku", "chitoge", "onodera", "fuutarou", "futaro", "nakano", "itsuki", "yotsuba",
        "rudeus", "rentaro", "hakari", "tamaki", "haruhi", "ouran", "tohru", "souma", "sohma", "katarina",
        "bakarina", "saiunkoku", "sakamaki", "diabolik", "host club", "zodiac curse"]
# PG-13 guard
DENY_PG = ["sex", "nude", "naked", "bed with", "gore", "decapitat", "suicide", "kill yourself"]
# Mature quests may go further, but intimate scenes always cut away: no explicit sexual description.
DENY_EXPLICIT = ["nude", "naked", "orgasm", "genital", "breasts", "penis", "vagina", "moan", "strip", "undress", "suicide", "kill yourself"]


# Grammar tokens filled in from the NPC's pronouns (he / she / they / custom), see MGM_ROMANCE_QUESTS.md 3b.
TOKENS = {"they", "them", "their", "theirs", "themself", "They", "Them", "Their", "theyre", "Theyre",
          "theyve", "Theyve", "s", "es", "ies", "is", "was", "has", "hasnt", "doesnt"}


CURRENT_MATURE = [False]


def key(qid, *parts):
    return ".".join(["quest", MOD] + qid.replace("/", ".").split(".") + list(parts))


def build(out):
    lang, errors, cat_rows = {}, [], []
    ids = Counter(q["id"] for q in dsl.QUESTS)
    for i, n in ids.items():
        if n > 1:
            errors.append(f"duplicate quest id {i}")
    all_ids = {f"{MOD}:romance/{q['id']}" for q in dsl.QUESTS}
    starts = []
    items_used = set()

    def text(k, s, where, mature=False):
        if not s or not s.strip():
            errors.append(f"{where}: empty text")
        low = s.lower()
        for d in DENY + (DENY_EXPLICIT if CURRENT_MATURE[0] else DENY_PG):
            if re.search(r"\b" + re.escape(d), low):
                errors.append(f"{where}: forbidden term '{d}' in: {s}")
        for tok in re.findall(r"\{([A-Za-z_]+)\}", s):
            if tok not in TOKENS:
                errors.append(f"{where}: unknown text token {{{tok}}} in: {s}")
        lang[k] = s
        return {"translate": k}

    for q in dsl.QUESTS:
        qid = q["id"]
        CURRENT_MATURE[0] = qid.startswith("mature/")
        where = f"romance/{qid}"
        if q["category"] not in CATEGORIES:
            errors.append(f"{where}: bad category")
        if q["scope"] not in SCOPES:
            errors.append(f"{where}: bad scope")
        out_q = {"format": 1, "category": q["category"], "scope": q["scope"],
                 "title": text(key(qid, "title"), q["title"], where),
                 "summary": text(key(qid, "summary"), q["summary"], where),
                 "giver": q["giver"], "requires": q["requires"]}
        if q["repeatable"]:
            out_q["repeatable"] = q["repeatable"]
        out_q.update(q["extra"])
        stage_ids = [s["id"] for s in q["stages"]]
        ending_ids = [e["id"] for e in q["endings"]]
        if len(set(stage_ids)) != len(stage_ids):
            errors.append(f"{where}: duplicate stage ids")
        targets = set(stage_ids) | set(ending_ids)
        out_q["start"] = stage_ids[0]
        stages = {}
        edges = {s: set() for s in stage_ids}
        used_endings = set()
        for s in q["stages"]:
            sw = f"{where}#{s['id']}"
            if not s["objectives"]:
                errors.append(f"{sw}: no objectives")
            st = {"journal": text(key(qid, s["id"]), s["_text"], sw)}
            if s.get("mode"):
                st["mode"] = s["mode"]
            objs, oids = [], set()
            has_choice = False
            for o in s["objectives"]:
                o = dict(o)
                ow = f"{sw}/{o['id']}"
                if o["id"] in oids:
                    errors.append(f"{ow}: duplicate objective id")
                oids.add(o["id"])
                if o["type"] not in OBJECTIVE_TYPES:
                    errors.append(f"{ow}: unknown objective type {o['type']}")
                if "_text" in o:
                    o["text"] = text(key(qid, s["id"], o["id"]), o.pop("_text"), ow)
                for f in ("item",):
                    if isinstance(o.get(f), str) and o[f].startswith(MOD + ":"):
                        items_used.add(o[f])
                if o["type"] == "relationship_stage" and o["stage"] not in STAGES:
                    errors.append(f"{ow}: bad stage {o['stage']}")
                if o["type"] == "choice":
                    has_choice = True
                    opts = []
                    for op in o["options"]:
                        op = dict(op)
                        op["label"] = text(key(qid, s["id"], o["id"], op["id"]), op.pop("_label"), ow)
                        if op["next"] not in targets:
                            errors.append(f"{ow}: option {op['id']} -> missing {op['next']}")
                        if op["next"] in stage_ids:
                            edges[s["id"]].add(op["next"])
                        else:
                            used_endings.add(op["next"])
                        opts.append(op)
                    o["options"] = opts
                objs.append(o)
            st["objectives"] = objs
            if s.get("next"):
                if s["next"] not in targets:
                    errors.append(f"{sw}: next -> missing {s['next']}")
                if s["next"] in stage_ids:
                    edges[s["id"]].add(s["next"])
                else:
                    used_endings.add(s["next"])
                st["next"] = s["next"]
                if has_choice:
                    errors.append(f"{sw}: has both a choice and next")
            stages[s["id"]] = st
        # reachability
        seen, todo = set(), [stage_ids[0]]
        while todo:
            c = todo.pop()
            if c in seen:
                continue
            seen.add(c)
            todo.extend(edges[c])
        for s in stage_ids:
            if s not in seen:
                errors.append(f"{where}: stage {s} unreachable")
        for e in ending_ids:
            if e not in used_endings:
                errors.append(f"{where}: ending {e} never reached")
        out_q["stages"] = stages
        if q["endings"]:
            out_q["endings"] = {}
            for e in q["endings"]:
                for r in e["rewards"]:
                    if r["type"] not in REWARD_TYPES:
                        errors.append(f"{where}#{e['id']}: bad reward {r['type']}")
                    if r["type"] == "start_quest":
                        starts.append((where, r["quest"]))
                    if r["type"] == "item":
                        items_used.add(r["item"])
                out_q["endings"][e["id"]] = {
                    "outcome": text(key(qid, "ending", e["id"]), e["_text"], where),
                    "rewards": e["rewards"]}
        if q["rewards"]:
            for r in q["rewards"]:
                if r["type"] not in REWARD_TYPES:
                    errors.append(f"{where}: bad reward {r['type']}")
                if r["type"] == "start_quest":
                    starts.append((where, r["quest"]))
                if r["type"] == "item":
                    items_used.add(r["item"])
            out_q["rewards"] = q["rewards"]
        if q["tags"]:
            out_q["tags"] = q["tags"]
        # requires sanity
        req = q["requires"]
        for k in ("not_completed", "completed"):
            for ref in req.get(k, []):
                if ref not in all_ids:
                    errors.append(f"{where}: requires.{k} names unknown quest {ref}")
        r_ = req.get("relationship")
        if r_:
            for k in ("min_stage", "max_stage"):
                if k in r_ and r_[k] not in STAGES:
                    errors.append(f"{where}: bad {k}")
        g = req.get("giver", {})
        if "archetype" in g:
            for a in ([g["archetype"]] if isinstance(g["archetype"], str) else g["archetype"]):
                if a not in ARCHETYPES:
                    errors.append(f"{where}: bad archetype {a}")
        path = os.path.join(out, "data", MOD, "quest", "romance", qid + ".json")
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w") as f:
            json.dump(out_q, f, indent=2, ensure_ascii=False)
            f.write("\n")
        cat_rows.append([f"romance/{qid}", q["category"], q["scope"], q["title"],
                         ",".join(q["tags"]), q["summary"]])
    for where, ref in starts:
        if ref not in all_ids:
            errors.append(f"{where}: start_quest names unknown quest {ref}")

    lp = os.path.join(out, "assets", MOD, "lang", "en_us.romance_quests.json")
    os.makedirs(os.path.dirname(lp), exist_ok=True)
    with open(lp, "w") as f:
        json.dump(dict(sorted(lang.items())), f, indent=2, ensure_ascii=False)
        f.write("\n")
    with open(os.path.join(out, "catalogue.tsv"), "w") as f:
        f.write("quest_id\tcategory\tscope\ttitle\ttags\tsummary\n")
        for r in cat_rows:
            f.write("\t".join(r) + "\n")
    with open(os.path.join(out, "new_items.txt"), "w") as f:
        f.write("\n".join(sorted(items_used)) + "\n")
    return errors, len(dsl.QUESTS), len(lang)


if __name__ == "__main__":
    errs, n, nl = build(sys.argv[1])
    print(f"{n} quests, {nl} lang strings")
    for e in errs:
        print("ERROR", e)
    sys.exit(1 if errs else 0)
