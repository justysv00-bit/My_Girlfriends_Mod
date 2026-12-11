#!/usr/bin/env python3
"""MGM profession quest generator.

Builds repeatable profession quests for every faction from the word lists in
questgen_data.py and the hand-written core quests in questgen_core.py, and writes them
as quest JSON in the Quest Journal format (docs/QUEST_JOURNAL.md section 6), laid out
as a data pack:

    <out>/data/my_girlfriends_mod/quest/generated/<faction>/<profession>/<template>/<name>.json
    <out>/data/my_girlfriends_mod/quest/profession/<profession>/<rank>.json      (core quests)
    <out>/data/my_girlfriends_mod/profession/<profession>.json                   (skill definitions)
    <out>/quest_catalog.tsv                                                       (one row per quest)

The output is deterministic: the same inputs and --seed give byte-identical files.

Usage:  python3 generate_quests.py --out build/questgen [--seed 1] [--faction vampire] [--zip]
"""
import argparse, hashlib, json, os, random, shutil, sys
from collections import Counter

sys.dont_write_bytecode = True
import questgen_data as D
import questgen_core as C

NS = D.NS
XP_FORMULA = "50 + 10*L + floor(0.35*L^2)"


def xp_to_next(level):
    return 50 + 10 * level + int(0.35 * level * level)


def quest_xp(band, mult=1.0):
    mid = [10, 30, 50, 70, 90][band]
    return int(round(xp_to_next(mid) * 0.30 * mult / 5.0)) * 5


def rid(item_id):
    return item_id.replace("mgm:", NS + ":", 1) if item_id.startswith("mgm:") else item_id


def short(item_id):
    return item_id.split(":", 1)[1]


SMALL = {"from", "of", "and", "the", "for", "with", "a", "an", "to", "at", "by", "in", "on", "&"}


def titlecase(s):
    out = []
    for i, w in enumerate(s.split(" ")):
        if i > 0 and w.lower() in SMALL:
            out.append(w.lower())
        elif w[:1].islower():
            out.append(w[:1].upper() + w[1:])
        else:
            out.append(w)
    return " ".join(out)


def an(w):
    return ("an " if w[:1].lower() in "aeiou" else "a ") + w


def cap(s):
    return s[:1].upper() + s[1:]


class Ctx:
    """Everything one quest is built from, with helpers for text."""

    def __init__(self, faction, prof_id, band, tier, item, role, rng):
        self.faction, self.fdata = faction, D.FACTIONS[faction]
        self.prof_id, self.prof = prof_id, D.PROFESSIONS[prof_id]
        self.band, self.tier, self.item, self.role, self.rng = band, tier, item, role, rng
        self.crafted = self.prof["kind"] == "crafting"
        lo, hi = (D.COUNTS_CRAFT if self.crafted else D.COUNTS_GATHER)[band]
        if item["id"] in D.SINGLE_ITEMS:
            lo, hi = 1, 1 if band >= 3 else 2
        n = rng.randint(lo, hi)
        if n > 6:  # round to friendly shop numbers
            n = min((k for k in (8, 10, 12, 16, 20, 24) if k >= n), default=24)
        self.count = n

    # text helpers -------------------------------------------------
    def items(self, n=None, item=None):
        it = item or self.item
        n = self.count if n is None else n
        return it["name"] if n == 1 else it["plural"]

    def qty(self, n=None, item=None):
        n = self.count if n is None else n
        it = item or self.item
        if n == 1:
            name = it["name"]
            article = "an" if name[:1].lower() in "aeiou" else "a"
            return f"{article} {name}"
        return f"{n} {self.items(n, it)}"

    def num_word(self, n=None):
        n = self.count if n is None else n
        return D.NUMBER_WORDS.get(n, str(n))

    @property
    def giver(self):
        return D.ROLE_NAMES[self.role]

    @property
    def place(self):
        return self.fdata["place"][self.tier]

    def event(self):
        return self.rng.choice(self.fdata["events"][self.tier])

    def flavour(self):
        return self.rng.choice(self.fdata["flavour"])

    # data helpers -------------------------------------------------
    def giver_selector(self, role=None):
        role = role or self.role
        if self.faction == "free_villages":
            return {"role": role, "settlement": "nearest_human"}
        return {"role": role, "faction": self.faction, "settlement": "nearest",
                "settlement_type": D.SETTLEMENT_TYPE[self.tier]}

    def requires(self):
        req = {"skill": {"profession": self.prof_id, "min_level": D.BAND_MIN_LEVEL[self.band]}}
        tier_need = None
        if self.tier == "capital":
            tier_need = self.fdata["capital_rep_tier"][0 if self.band <= 3 else 1]
            req["reputation"] = {"faction": self.faction, "min_tier": tier_need}
        elif self.band >= 3:
            fac = "hunters" if self.faction == "hunters" else "settlement"
            req["reputation"] = {"faction": fac, "min_tier": "friendly"}
        return req

    def rewards(self, mult=1.0, rep_mult=1.0, emerald_mult=1.0):
        em = max(1, int(round((2 + 3 * self.band) * mult * emerald_mult)))
        rep = max(1, int(round((3 + 2 * self.band) * mult * rep_mult)))
        rep_fac = self.fdata["rep_capital"] if self.tier == "capital" else self.fdata["rep_local"]
        return [
            {"type": "item", "item": "minecraft:emerald", "count": em},
            {"type": "skill_xp", "profession": self.prof_id, "amount": quest_xp(self.band, mult)},
            {"type": "reputation", "faction": rep_fac, "amount": rep},
        ]

    def make_obj(self, oid, count=None, item=None, extra=None):
        """The profession's own objective: catch/harvest/bake/... (counts only things YOU made or gathered)."""
        it = item or self.item
        count = self.count if count is None else count
        if self.prof_id == "hunting":
            o = {"id": oid, "type": "hunt", "entity": rid(it["animal"]), "count": max(1, (count + 1) // 2),
                 "drops": rid(it["id"])}
        else:
            o = {"id": oid, "type": self.prof["objective"], "item": rid(it["id"]), "count": count}
        if extra:
            o.update(extra)
        return o

    def deliver_obj(self, oid, count=None, item=None, npc="giver", extra=None):
        it = item or self.item
        o = {"id": oid, "type": "deliver", "item": rid(it["id"]), "count": self.count if count is None else count, "npc": npc}
        if extra:
            o.update(extra)
        return o


def text(s):
    return {"text": s}


def base_quest(ctx, title, category=None, cooldown=None, time_limit=None):
    cat = category or ("baking" if ctx.prof_id == "baking" else
                       "contract" if ctx.faction == "hunters" else "profession")
    q = {
        "format": 1,
        "category": cat,
        "scope": "solo",
        "generated": {"by": "questgen", "version": 1},
        "faction": ctx.faction,
        "profession": ctx.prof_id,
        "band": D.RANKS[ctx.band][0],
        "settlement_type": D.SETTLEMENT_TYPE[ctx.tier],
        "repeatable": {"cooldown_days": cooldown or (1 + ctx.band), "board": ctx.fdata["board"][ctx.tier]},
        "title": text(title),
        "giver": ctx.giver_selector(),
        "requires": ctx.requires(),
    }
    if time_limit:
        q["time_limit_days"] = time_limit
    return q


def single_stage(q, journal, objectives, rewards, optional_rewards=None):
    q["start"] = "main"
    q["stages"] = {"main": {"journal": text(journal), "objectives": objectives}}
    q["rewards"] = rewards
    if optional_rewards:
        q["optional_rewards"] = optional_rewards
    return q


# =================================================================== templates
# Each template: fn(ctx) -> (name_suffix, quest) or None if it doesn't apply.

def t_order(c):
    p = c.prof
    title = c.rng.choice([
        f"{c.num_word()} {c.items()}" if c.count > 1 else f"{c.qty()}",
        f"{c.items()} for the {cap(c.giver)}",
        f"The {cap(c.giver)}'s {c.item['name']} Order",
        f"{c.items()} Wanted",
        f"A Standing Order of {c.items(2)}",
    ])
    journal = c.rng.choice([
        f"The {c.giver} at {c.place} needs {c.qty()}. {c.flavour()}",
        f"Word from {c.place}: the {c.giver} is running short and has asked for {c.qty()}. {c.flavour()}",
        f"The {c.giver} pinned a note to the board: \"{c.qty()}, please. Fair pay.\" {c.flavour()}",
    ])
    q = base_quest(c, titlecase(title), time_limit=2 + c.band)
    objs = [c.deliver_obj("goods")]
    opt = None
    if c.rng.random() < 0.35 and c.count > 1:
        objs.append(c.deliver_obj("bonus", count=max(1, c.count // 4), extra={"optional": True}))
        opt = [{"type": "item", "item": "minecraft:emerald", "count": 1 + c.band}]
    return single_stage(q, journal, objs, c.rewards(), opt)


def t_fresh(c):
    vp = c.prof["verb_past"]
    title = c.rng.choice([f"Fresh {c.items(2)}", f"{c.items(2)}, Freshly {cap(vp)}", f"{c.items(2)} Straight from {cap(c.prof['workplace'])}"])
    title = titlecase(title)
    q = base_quest(c, title, time_limit=2)
    q["start"] = "make"
    if c.crafted:
        why = c.rng.choice(["Nothing from the bottom of a chest, mind.", "Made today, by you. The customer can tell.",
                            "Fresh is the whole point."])
    else:
        why = c.rng.choice(["Not bought, not traded: gathered by you.", "They want to know exactly where it came from.",
                            f"Go out to {c.prof['workplace']} yourself."])
    q["stages"] = {
        "make": {"journal": text(f"The {c.giver} at {c.place} wants {c.qty()} {vp} by your own hand. {why}"),
                 "objectives": [c.make_obj("make")], "next": "bring"},
        "bring": {"journal": text(f"Bring them to the {c.giver} while they're fresh."),
                  "objectives": [c.deliver_obj("bring", extra={"min_freshness": "fresh"} if c.crafted else None)]},
    }
    q["rewards"] = c.rewards(1.2)
    return q


def t_rush(c):
    if c.band > 3:
        return None
    opts = [f"Rush Order: {c.items(2)}", f"{c.items(2)} by Tomorrow"]
    if c.tier in ("village", "town"):
        opts.append(f"Before the {cap(c.giver)} Closes Up")
    title = titlecase(c.rng.choice(opts))
    journal = c.rng.choice([
        f"The {c.giver} at {c.place} is in a fix: {c.qty()} needed by tomorrow, or a customer walks. They'll pay extra.",
        f"Someone promised the {c.giver} {c.qty()} and never turned up. Can you cover it by tomorrow?",
    ])
    q = base_quest(c, title, time_limit=1)
    return single_stage(q, journal, [c.deliver_obj("goods")], c.rewards(1.5, emerald_mult=1.3))


def t_event(c):
    if c.band == 0 and c.tier != "village":
        return None
    ev = c.event()
    n = c.count * (2 if c.tier == "capital" else 1)
    if c.item["id"] in D.SINGLE_ITEMS:
        n = c.count
    q = base_quest(c, titlecase(c.rng.choice([f"{c.items(2)} for {ev}", f"Preparing for {ev}"])), time_limit=3)
    journal = c.rng.choice([
        f"{cap(ev)} is coming, and the {c.giver} at {c.place} is planning the table. They need {c.qty(n)}. {c.flavour()}",
        f"Everyone at {c.place} is busy getting ready for {ev}. The {c.giver} has asked you for {c.qty(n)}.",
    ])
    if c.tier == "capital" and c.band == 4:
        q["scope"] = "party"
    return single_stage(q, journal, [c.deliver_obj("goods", count=n, extra={"shared": True} if q["scope"] == "party" else None)],
                        c.rewards(1.6 if c.tier == "capital" else 1.3))


def t_hours(c):
    f = c.faction
    t = c.fdata["time"]
    titles = {
        "vampire": [f"Night Shift: {c.items(2)}", f"{c.items(2)} by Candlelight"],
        "werewolf": [f"{c.items(2)} Under the Full Moon", f"Moonrise {c.items(2)}"],
        "free_villages": [f"Up at Dawn: {c.items(2)}", f"{c.items(2)} at First Light"],
        "hunters": [f"{c.items(2)} Before Dark", f"Dusk Duty: {c.items(2)}"],
    }[f]
    why = {
        "vampire": "At court, everything happens at night, and so does the work.",
        "werewolf": "The pack says things made under the full moon carry its luck.",
        "free_villages": "The old folk swear it's best done before the dew dries.",
        "hunters": "The patrol leaves at dusk, and it leaves with or without supplies.",
    }[f]
    q = base_quest(c, titlecase(c.rng.choice(titles)), time_limit=None if f == "werewolf" else 2)
    q["start"] = "make"
    q["stages"] = {
        "make": {"journal": text(f"The {c.giver} at {c.place} wants {c.qty()} {c.prof['verb_past']} {c.fdata['time_phrase']}. {why}"),
                 "objectives": [c.make_obj("make", extra={"time": t})], "next": "bring"},
        "bring": {"journal": text(f"Take them to the {c.giver}."), "objectives": [c.deliver_obj("bring")]},
    }
    q["rewards"] = c.rewards(1.3)
    return q


def t_site(c):
    if c.crafted or "site" not in c.prof:
        return None
    site = c.prof["site_name"]
    q = base_quest(c, titlecase(c.rng.choice([f"Out to {site}", f"The Way to {site}", f"{c.items(2)} from Far Away"])), time_limit=4)
    q["start"] = "travel"
    q["stages"] = {
        "travel": {"journal": text(f"The {c.giver} at {c.place} has heard of {site} that nobody has worked for years. Find it."),
                   "objectives": [{"id": "find", "type": "go_to",
                                   "location": {"near": "giver", "radius": 250 + 100 * c.band, "spawn": rid(c.prof["site"])}}],
                   "next": "work"},
        "work": {"journal": text(f"You found it. Now {c.prof['verb']} {c.qty()} here."),
                 "objectives": [c.make_obj("work", extra={"location": "quest_site"})], "next": "home"},
        "home": {"journal": text(f"Bring the {c.items(2).lower()} back to the {c.giver}."), "objectives": [c.deliver_obj("home")]},
    }
    q["rewards"] = c.rewards(1.5)
    return q


def t_trouble(c):
    if c.crafted:
        return None
    threats = list(D.FACTION_THREATS[c.faction])
    if c.prof.get("threat"):
        threats.append(c.prof["threat"])
    ent, one, many = c.rng.choice(threats)
    k = 2 + c.band + (c.band // 2)
    wp = c.prof["workplace"]
    q = base_quest(c, titlecase(c.rng.choice([f"{many} at {wp}", f"Trouble at {wp}", f"Clear {wp}"])), time_limit=3)
    q["start"] = "clear"
    q["stages"] = {
        "clear": {"journal": text(f"Nobody at {c.place} will go near {wp}: {many} have been seen there. The {c.giver} asks you to deal with them."),
                  "objectives": [{"id": "threat", "type": "kill", "entity": rid(ent), "count": k,
                                  "location": {"near": "giver", "radius": 200}}], "next": "work"},
        "work": {"journal": text(f"It's safe again. While you're out there, {c.prof['verb']} {c.qty()} for the {c.giver}; the work fell behind."),
                 "objectives": [c.make_obj("work")], "next": "home"},
        "home": {"journal": text(f"Report back to the {c.giver}."), "objectives": [c.deliver_obj("home")]},
    }
    q["rewards"] = c.rewards(1.7)
    return q


def t_surplus(c):
    if c.band == 0 or c.band == 4:
        return None
    n = c.count
    spare = max(1, n // 2)
    # where the spare can go: (option id, journal choice text, reward list)
    poor = ("give_poor", "Give the spare to families who need it",
            [{"type": "reputation", "faction": "settlement", "amount": 4 + 2 * c.band}])
    sell = ("sell", f"Sell the spare to the {c.giver}",
            [{"type": "item", "item": "minecraft:emerald", "count": 2 + 2 * c.band}])
    if c.faction in ("vampire", "werewolf"):
        crown = "the Crown's stores" if c.faction == "vampire" else "the pack's stores"
        third = ("stores", f"Send the spare to {crown}",
                 [{"type": "reputation", "faction": c.faction, "amount": 3 + c.band}])
    elif c.faction == "hunters":
        third = ("lodge", "Stock the lodge for the next patrol", [{"type": "reputation", "faction": "hunters", "amount": 3 + c.band}])
    else:
        third = ("haven", "Send the spare to the Neutral Haven",
                 [{"type": "reputation", "faction": "vampire", "amount": 1}, {"type": "reputation", "faction": "werewolf", "amount": 1}])
    opts = [poor, sell, third]
    q = base_quest(c, titlecase(c.rng.choice([f"What to Do with the Extra {c.items(2)}", f"Too Many {c.items(2)}"])), time_limit=3)
    q["start"] = "prepare"
    q["stages"] = {
        "prepare": {"journal": text(f"The {c.giver} at {c.place} has ordered {c.qty(n + spare)}. Get them together."),
                    "objectives": [{"id": "have", "type": "collect", "item": rid(c.item["id"]), "count": n + spare}], "next": "deliver"},
        "deliver": {"journal": text(f"Take the order to the {c.giver}."),
                    "objectives": [c.deliver_obj("deliver", count=n)], "next": "decide"},
        "decide": {"journal": text(f"The {c.giver} only needed {n} after all, so you're left holding {c.qty(spare)}. What will you do with them?"),
                   "objectives": [{"id": "choose", "type": "choice", "npc": "giver",
                                   "consume": {"item": rid(c.item["id"]), "count": spare},
                                   "options": [{"id": o[0], "text": o[1], "next": "end_" + o[0]} for o in opts]}]},
    }
    q["rewards"] = c.rewards()
    q["endings"] = {"end_" + o[0]: {"rewards": o[2]} for o in opts}
    return q


def t_teach(c):
    if c.band < 2:
        return None
    q = base_quest(c, titlecase(c.rng.choice([f"A Lesson in {c.prof['name']}", f"The {cap(c.giver)}'s Apprentice", f"How to {cap(c.prof['verb'])} {c.items(2)}"])),
                   cooldown=5)
    n = max(1, c.count // 2)
    q["start"] = "meet"
    q["stages"] = {
        "meet": {"journal": text(f"The {c.giver} at {c.place} has taken on an apprentice who is struggling. As {an(D.RANKS[c.band][1])}, you could help."),
                 "objectives": [{"id": "meet", "type": "talk_to", "npc": {"role": "apprentice", "settlement": "giver_home"}}], "next": "show"},
        "show": {"journal": text(f"Show the apprentice how it's done: {c.prof['verb']} {c.qty(n)} while they watch."),
                 "objectives": [c.make_obj("show", count=n), {"id": "watch", "type": "together", "npc": "apprentice", "radius": 8}],
                 "next": "report"},
        "report": {"journal": text(f"Give the {c.items(n).lower()} to the apprentice to study, then tell the {c.giver} how it went."),
                   "objectives": [c.deliver_obj("gift", count=n, npc="apprentice"), {"id": "report", "type": "talk_to", "npc": "giver"}]},
    }
    q["rewards"] = c.rewards(1.0, rep_mult=1.5) + [{"type": "skill_xp", "profession": c.prof_id, "amount": quest_xp(c.band, 0.5)}]
    return q


def t_tribute(c):
    if c.faction not in ("vampire", "werewolf") or c.tier != "town" or not (1 <= c.band <= 3):
        return None
    cap_name = c.fdata["place"]["capital"]
    n = c.count * 2 if c.item["id"] not in D.SINGLE_ITEMS else c.count
    q = base_quest(c, titlecase(c.rng.choice([f"Tribute for {cap_name}", f"The {cap_name} Tribute Cart"])), cooldown=7)
    q["scope"] = "solo"
    q["start"] = "gather"
    q["stages"] = {
        "gather": {"journal": text(f"The town owes its yearly tribute to {cap_name}. The {c.giver} is to send {c.qty(n)}, and is short."),
                   "objectives": [c.deliver_obj("goods", count=n)], "next": "escort"},
        "escort": {"journal": text(f"Escort the tribute cart safely to {cap_name}. The roads are not as safe as they were."),
                   "objectives": [{"id": "cart", "type": "escort", "npc": "quest_cart",
                                   "to": {"structure": f"#{NS}:{c.faction}_capital", "nearest": True}}]},
    }
    q["rewards"] = c.rewards(2.0) + [{"type": "reputation", "faction": c.faction, "amount": 5 + 2 * c.band}]
    return q


def t_quality(c):
    if not c.crafted or c.band < 2:
        return None
    qual = "perfect" if c.band >= 3 else "good"
    q = base_quest(c, titlecase(c.rng.choice([f"Only the Best {c.items(2)}", f"{cap(qual)} {c.items(2)}, Please", f"A Discerning Customer"])),
                   time_limit=3)
    journal = (f"A very particular customer of the {c.giver} at {c.place} wants {c.qty()}, and they must be {qual}. "
               f"Anything less goes straight back.")
    return single_stage(q, journal, [c.deliver_obj("goods", extra={"min_quality": qual})], c.rewards(1.6))


def t_gift(c):
    if not c.crafted or c.band < 1:
        return None
    ruler = {"vampire": {"village": "steward", "town": c.rng.choice(["lord", "lady"]), "capital": "royal_steward"},
             "werewolf": {"village": "elder", "town": c.rng.choice(["lord", "lady"]), "capital": "beta"},
             "free_villages": {"village": "elder"}, "hunters": {"lodge": "hunter_captain"}}[c.faction][c.tier]
    rn = D.ROLE_NAMES[ruler]
    n = max(1, c.count // 2)
    q = base_quest(c, titlecase(c.rng.choice([f"A Gift for the {cap(rn)}", f"{c.items(n)} for the {cap(rn)}"])), cooldown=5)
    journal = (f"The {c.giver} at {c.place} wants to send the {rn} a gift: {c.qty(n)}, beautifully made. "
               f"They'd like you to make it and deliver it in person.")
    q["start"] = "make"
    q["stages"] = {
        "make": {"journal": text(journal), "objectives": [c.make_obj("make", count=n, extra={"min_quality": "good"})], "next": "deliver"},
        "deliver": {"journal": text(f"Present the gift to the {rn}."),
                    "objectives": [c.deliver_obj("present", count=n, npc={"role": ruler, "settlement": "giver_home"})]},
    }
    q["rewards"] = c.rewards(1.4, rep_mult=1.5)
    return q


TEMPLATES = [("order", t_order), ("fresh", t_fresh), ("rush", t_rush), ("event", t_event), ("hours", t_hours),
             ("site", t_site), ("trouble", t_trouble), ("surplus", t_surplus), ("teach", t_teach),
             ("tribute", t_tribute), ("quality", t_quality), ("gift", t_gift)]
# Templates that get one quest per giver role (others use the main role only)
PER_ROLE = {"order", "fresh", "event"}


def pair_quest(c, other):
    """Two different items from the same band, from the same giver."""
    n2 = max(1, c.count // 2)
    title = titlecase(f"{c.items(2)} and {c.items(2, other)}")
    q = base_quest(c, title, time_limit=3)
    journal = f"The {c.giver} at {c.place} needs {c.qty()} and {c.qty(n2, other)}. {c.flavour()}"
    return single_stage(q, journal, [c.deliver_obj("first"), c.deliver_obj("second", count=n2, item=other)], c.rewards(1.4))


# =================================================================== generation
def seed_for(*parts, seed=1):
    h = hashlib.sha256(("|".join(map(str, parts)) + f"|{seed}").encode()).hexdigest()
    return int(h[:16], 16)


def generate_faction(faction, seed):
    fdata = D.FACTIONS[faction]
    quests = {}
    for prof_id, prof in D.PROFESSIONS.items():
        roles_by_tier = prof["roles"][faction]
        for tier, bands in fdata["tiers"].items():
            roles = roles_by_tier.get(tier)
            if not roles:
                continue
            for band in bands:
                items = [it for it in prof["bands"][band] if not it["factions"] or faction in it["factions"]]
                for idx, item in enumerate(items):
                    for tname, fn in TEMPLATES:
                        for role in (roles if tname in PER_ROLE else roles[:1]):
                            rng = random.Random(seed_for(faction, prof_id, tier, band, item["id"], tname, role, seed=seed))
                            c = Ctx(faction, prof_id, band, tier, item, role, rng)
                            q = fn(c)
                            if q is None:
                                continue
                            name = f"{short(item['id'])}_{tier}" + (f"_{role}" if role != roles[0] else "")
                            qid = f"generated/{faction}/{prof_id}/{tname}/{name}"
                            quests[qid] = q
                    # pairs with the next item in the band
                    if len(items) > 1:
                        other = items[(idx + 1) % len(items)]
                        rng = random.Random(seed_for(faction, prof_id, tier, band, item["id"], "pair", seed=seed))
                        c = Ctx(faction, prof_id, band, tier, item, roles[0], rng)
                        qid = f"generated/{faction}/{prof_id}/pair/{short(item['id'])}_{short(other['id'])}_{tier}"
                        quests[qid] = pair_quest(c, other)
    return quests


def objective(t, item, count, extra):
    o = {"type": t}
    if t == "hunt":
        o["entity"] = rid(item)
    elif item:
        o["item"] = rid(item)
    if count and t not in ("go_to", "talk_to"):
        o["count"] = count
    if extra:
        o.update(extra)
    return o


def generate_core():
    quests = {}
    for prof_id, (learn_line, trials) in C.TRIALS.items():
        prof = D.PROFESSIONS[prof_id]
        # learning the profession
        quests[f"profession/{prof_id}/learn"] = {
            "format": 1, "category": "profession", "scope": "solo", "profession": prof_id,
            "title": text(f"Learning {prof['name']}"),
            "giver": {"role": "trainer", "profession": prof_id, "rank": "novice", "settlement": "nearest"},
            "requires": {"not_completed": [f"{NS}:profession/{prof_id}/learn"]},
            "start": "learn",
            "stages": {"learn": {"journal": text(f"Ask the trainer to teach you {prof['name']}. {learn_line}"),
                                 "objectives": [{"id": "learn", "type": "talk_to", "npc": "giver"}]}},
            "rewards": [{"type": "learn_profession", "profession": prof_id}],
        }
        for r, (title, journal, objs) in enumerate(trials, start=1):
            rank_id, rank_name, min_level, _ = D.RANKS[r]
            prev_cap = D.RANKS[r - 1][3]
            ol = []
            for i, (t, item, count, extra) in enumerate(objs):
                o = {"id": f"o{i + 1}"}
                o.update(objective(t, item, count, extra))
                if t in ("talk_to", "escort") and "npc" not in o:
                    o["npc"] = "giver"
                ol.append(o)
            ol.append({"id": "report", "type": "talk_to", "npc": "giver"})
            quests[f"profession/{prof_id}/{rank_id}"] = {
                "format": 1, "category": "profession", "scope": "solo", "profession": prof_id,
                "title": text(f"{rank_name} {prof['name']}: {title}"),
                "giver": {"role": "trainer", "profession": prof_id, "rank": rank_id,
                          "settlement": "nearest", "settlement_type": C.TRAINER_SETTLEMENT[r]},
                "requires": {"skill": {"profession": prof_id, "min_level": prev_cap},
                             "completed": [f"{NS}:profession/{prof_id}/" + ("learn" if r == 1 else D.RANKS[r - 1][0])]},
                "start": "trial",
                "stages": {"trial": {"journal": text(f"{journal} You're at the limit of what {an(D.RANKS[r - 1][1])} can learn; "
                                                     f"pass this trial to become {an(rank_name)}."),
                                     "objectives": ol}},
                "rewards": [{"type": "profession_rank", "profession": prof_id, "rank": rank_id},
                            {"type": "item", "item": "minecraft:emerald", "count": 2 + 3 * r}],
            }
        quests[f"profession/{prof_id}/master_of_the_craft"] = {
            "format": 1, "category": "profession", "scope": "solo", "profession": prof_id,
            "title": text(f"Master of the Craft: {prof['name']}"),
            "giver": {"role": "trainer", "profession": prof_id, "rank": "master", "settlement": "nearest", "settlement_type": "capital"},
            "requires": {"skill": {"profession": prof_id, "min_level": 100}},
            "start": "finale",
            "stages": {"finale": {"journal": text(f"You've reached the top of {prof['name']}. The master trainer wants to see you "
                                                  f"teach three apprentices before naming you Master of the Craft."),
                                  "objectives": [{"id": "teach", "type": "custom", "hook": f"{NS}:teach_apprentice",
                                                  "profession": prof_id, "count": 3}]}},
            "rewards": [{"type": "title", "title": f"Master {prof['name'].lower()}"},
                        {"type": "item", "item": f"{NS}:master_badge_{prof_id}", "count": 1}],
        }
    for fac, prof_id, band, item, title, journal, tier in C.TECHNIQUES:
        fdata = D.FACTIONS[fac]
        tiername = "capital" if "capital" in fdata["tiers"] else list(fdata["tiers"])[0]
        role = D.PROFESSIONS[prof_id]["roles"][fac][tiername][0]
        giver = ({"role": role, "settlement": "nearest_human"} if fac == "free_villages" else
                 {"role": role, "faction": fac, "settlement": "nearest", "settlement_type": D.SETTLEMENT_TYPE[tiername]})
        req = {"skill": {"profession": prof_id, "min_level": D.BAND_MIN_LEVEL[band]}}
        if tier != "neutral":
            req["reputation"] = {"faction": "settlement" if fac == "free_villages" else fac, "min_tier": tier}
        quests[f"profession/technique/{fac}/{short(item)}"] = {
            "format": 1, "category": "profession", "scope": "solo", "faction": fac, "profession": prof_id,
            "title": text(title), "giver": giver, "requires": req, "start": "learn",
            "stages": {"learn": {"journal": text(journal), "objectives": [
                {"id": "listen", "type": "talk_to", "npc": "giver"},
                {"id": "try", "type": D.PROFESSIONS[prof_id]["objective"], "item": rid(item), "count": 1,
                 "location": {"near": "giver", "radius": 24}},
                {"id": "show", "type": "deliver", "item": rid(item), "count": 1, "npc": "giver"}]}},
            "rewards": [{"type": "unlock_recipe", "item": rid(item)},
                        {"type": "skill_xp", "profession": prof_id, "amount": quest_xp(band, 2)}],
        }
    return quests


def profession_defs():
    out = {}
    for prof_id, prof in D.PROFESSIONS.items():
        out[prof_id] = {
            "format": 1, "name": {"translate": f"profession.{NS}.{prof_id}"}, "kind": prof["kind"],
            "objective_type": prof["objective"], "max_level": 100,
            "ranks": [{"id": r[0], "min_level": r[2], "cap": r[3]} for r in D.RANKS],
            "xp_to_next": XP_FORMULA,
            "specialisations": [{"id": s[0].lower().replace(" & ", "_").replace(" ", "_").replace("'", ""), "name": s[0], "focus": s[1],
                                 "min_level": 61} for s in C.SPECIALISATIONS[prof_id]],
            "home_village": prof.get("home_village"),
        }
    return out


def validate(qid, q, problems):
    stages = q.get("stages", {})
    if q.get("start") not in stages:
        problems.append(f"{qid}: start stage missing")
    endings = q.get("endings", {})
    for sid, st in stages.items():
        if not st.get("objectives"):
            problems.append(f"{qid}: stage {sid} has no objectives")
        nxt = st.get("next")
        if nxt and nxt not in stages:
            problems.append(f"{qid}: stage {sid} -> missing {nxt}")
        ids = [o.get("id") for o in st.get("objectives", [])]
        if len(ids) != len(set(ids)):
            problems.append(f"{qid}: duplicate objective ids in {sid}")
        for o in st.get("objectives", []):
            for opt in o.get("options", []):
                if opt["next"] not in endings and opt["next"] not in stages:
                    problems.append(f"{qid}: choice {opt['id']} goes nowhere")
            if o.get("count", 1) < 1:
                problems.append(f"{qid}: objective {o.get('id')} count < 1")
    if "{" in q["title"]["text"]:
        problems.append(f"{qid}: unfilled slot in title")


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--out", default="build/questgen")
    ap.add_argument("--seed", type=int, default=1)
    ap.add_argument("--faction", action="append", choices=list(D.FACTIONS))
    ap.add_argument("--zip", action="store_true", help="also write <out>.zip")
    ap.add_argument("--compact", action="store_true", help="write minified JSON (about half the size, for shipping)")
    a = ap.parse_args()

    out = a.out
    if os.path.exists(out):
        shutil.rmtree(out)
    qroot = os.path.join(out, "data", NS, "quest")

    all_q = {}
    for fac in a.faction or list(D.FACTIONS):
        all_q.update(generate_faction(fac, a.seed))
    core = generate_core()
    all_q.update(core)

    problems, catalog = [], []
    titles = Counter()
    for qid, q in sorted(all_q.items()):
        validate(qid, q, problems)
        path = os.path.join(qroot, qid + ".json")
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w", encoding="utf-8") as fh:
            json.dump(q, fh, ensure_ascii=False, **({"separators": (",", ":")} if a.compact else {"indent": 2}))
            fh.write("\n")
        parts = qid.split("/")
        template = parts[3] if parts[0] == "generated" else "core"
        catalog.append([f"{NS}:{qid}", q.get("faction", "any"), q.get("profession", ""), q.get("band", ""),
                        q.get("settlement_type", ""), template, q["category"], q["scope"], q["title"]["text"],
                        str(q.get("requires", {}).get("skill", {}).get("min_level", "")),
                        q["stages"][q["start"]]["journal"]["text"]])
        titles[(q.get("faction"), q["title"]["text"])] += 1

    pdir = os.path.join(out, "data", NS, "profession")
    os.makedirs(pdir, exist_ok=True)
    for pid, pd in profession_defs().items():
        with open(os.path.join(pdir, pid + ".json"), "w", encoding="utf-8") as fh:
            json.dump(pd, fh, indent=2, ensure_ascii=False)
            fh.write("\n")

    with open(os.path.join(out, "quest_catalog.tsv"), "w", encoding="utf-8") as fh:
        fh.write("id\tfaction\tprofession\trank_band\tsettlement\ttemplate\tcategory\tscope\ttitle\tmin_skill\topening_text\n")
        for row in catalog:
            fh.write("\t".join(str(x).replace("\t", " ") for x in row) + "\n")

    by_fac = Counter(r[1] for r in catalog)
    print("Quests written:", len(catalog))
    for k, v in sorted(by_fac.items()):
        print(f"  {k:14s} {v}")
    unique = sum(1 for _ in titles)
    print(f"Distinct (faction, title) pairs: {unique}")
    if problems:
        print(f"{len(problems)} problems:")
        for p in problems[:30]:
            print("  ", p)
        sys.exit(1)
    print("Validation: no problems")
    if a.zip:
        shutil.make_archive(out.rstrip("/"), "zip", out)
        print("Zip:", out.rstrip("/") + ".zip")


if __name__ == "__main__":
    main()
