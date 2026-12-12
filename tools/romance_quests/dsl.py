"""Tiny DSL for writing MGM romance quests in Python and emitting journal-format JSON.

Every human-readable string becomes a translation key (quest.my_girlfriends_mod.<id>...) and is
collected into an en_us lang fragment, as the quest journal design asks for shipped quests.
"""

MOD = "my_girlfriends_mod"
QUESTS = []

STAGES = ["rival", "stranger", "curious", "friend", "confidant", "courting",
          "beloved", "devoted", "soulmate"]
VAMP = ["restrained_aristocrat", "charming_rogue", "melancholy_scholar", "court_heir"]
WOLF = ["loyal_protector", "wild_heart", "reluctant_alpha", "lone_wolf"]
HUMAN = ["hunter", "village_healer", "wandering_bard", "guard_captain"]
ARCHETYPES = VAMP + WOLF + HUMAN


def species_of(archetype):
    if archetype in VAMP:
        return "vampire"
    return "werewolf" if archetype in WOLF else "human"


# ---------------------------------------------------------------- objectives
def _obj(type_, id_, desc, **kw):
    o = {"id": id_, "type": type_}
    if desc:
        o["_text"] = desc
    for k, v in kw.items():
        if v is None:
            continue
        o[k.rstrip("_")] = v
    return o


def talk(id_, desc, npc="giver", **kw):
    return _obj("talk_to", id_, desc, npc=npc, **kw)


def goto(id_, desc, location, **kw):
    return _obj("go_to", id_, desc, location=location, **kw)


def discover(id_, desc, location, **kw):
    return _obj("discover", id_, desc, location=location, **kw)


def interact(id_, desc, interaction, target=None, **kw):
    return _obj("interact", id_, desc, interaction=interaction, target=target, **kw)


def deliver(id_, desc, item, count=1, npc="giver", **kw):
    return _obj("deliver", id_, desc, item=item, count=count, npc=npc, **kw)


def collect(id_, desc, item, count=1, **kw):
    return _obj("collect", id_, desc, item=item, count=count, **kw)


def craft(id_, desc, item, count=1, **kw):
    return _obj("craft", id_, desc, item=item, count=count, **kw)


def bake(id_, desc, item, count=1, **kw):
    return _obj("bake", id_, desc, item=item, count=count, **kw)


def kill(id_, desc, entity, count=1, **kw):
    return _obj("kill", id_, desc, entity=entity, count=count, **kw)


def escort(id_, desc, npc, location, **kw):
    return _obj("escort", id_, desc, npc=npc, location=location, **kw)


def survive(id_, desc, seconds, location=None, **kw):
    return _obj("survive", id_, desc, seconds=seconds, location=location, **kw)


def together(id_, desc, radius=8, **kw):
    return _obj("together", id_, desc, radius=radius, **kw)


def has(id_, desc, item, **kw):
    return _obj("has_item", id_, desc, item=item, **kw)


def remembers(id_, desc, key, **kw):
    return _obj("memory_recorded", id_, desc, key=key, **kw)


def reach(id_, desc, stage, with_="giver", **kw):
    return _obj("relationship_stage", id_, desc, with_=with_, stage=stage, **kw)


def repute(id_, desc, faction, tier=None, title=None, **kw):
    return _obj("reputation", id_, desc, faction=faction, tier=tier, title=title, **kw)


def custom(id_, desc, hook, **kw):
    return _obj("custom", id_, desc, hook=hook, **kw)


def opt(id_, label, next_, **kw):
    o = {"id": id_, "_label": label, "next": next_}
    o.update(kw)
    return o


def choice(id_, desc, options, npc="giver", **kw):
    return _obj("choice", id_, desc, npc=npc, options=options, **kw)


# ---------------------------------------------------------------- rewards
def aff(n, with_="giver"):
    return {"type": "affection", "with": with_, "amount": n}


def mem(key, location=None):
    r = {"type": "memory", "key": key}
    if location:
        r["location"] = location
    return r


def to_stage(stage, with_="giver"):
    return {"type": "relationship_stage", "with": with_, "stage": stage}


def rep(faction, n):
    return {"type": "reputation", "faction": faction, "amount": n}


def item(id_, count=1):
    return {"type": "item", "item": id_, "count": count}


def title(t):
    return {"type": "title", "title": t}


def badge(b, with_="giver"):
    return {"type": "badge", "badge": b, "with": with_}


def flag(f, with_=None):
    r = {"type": "flag", "flag": f}
    if with_:
        r["with"] = with_
    return r


def clear_flag(f, with_=None):
    r = {"type": "clear_flag", "flag": f}
    if with_:
        r["with"] = with_
    return r


def unlock(u):
    return {"type": "unlock", "unlock": u}


def meter(m, n, with_="giver"):
    return {"type": "meter", "meter": m, "with": with_, "amount": n}


def start_quest(q):
    return {"type": "start_quest", "quest": f"{MOD}:{q}"}


def end_rel(mode, with_="giver"):
    return {"type": "relationship_end", "with": with_, "mode": mode}


def transform(species, sire="giver"):
    return {"type": "transform", "species": species, "sire": sire}


def marry(with_="giver", venue=None):
    r = {"type": "marriage", "with": with_}
    if venue:
        r["venue"] = venue
    return r


def xp(n):
    return {"type": "xp", "amount": n}


# ---------------------------------------------------------------- stages / endings / quests
def S(id_, text, objectives, next_=None, mode=None):
    s = {"id": id_, "_text": text, "objectives": objectives}
    if next_:
        s["next"] = next_
    if mode:
        s["mode"] = mode
    return s


def E(id_, outcome, rewards):
    return {"id": id_, "_text": outcome, "rewards": rewards}


def rel(min_stage=None, max_stage=None, with_="giver"):
    r = {"with": with_}
    if min_stage:
        r["min_stage"] = min_stage
    if max_stage:
        r["max_stage"] = max_stage
    return r


def quest(id_, category, title_text, summary, giver, requires, stages, endings=(),
          rewards=None, scope="solo", repeatable=None, tags=(), extra=None):
    QUESTS.append(dict(id=id_, category=category, title=title_text, summary=summary,
                       giver=giver, requires=requires, stages=stages, endings=list(endings),
                       rewards=rewards, scope=scope, repeatable=repeatable, tags=list(tags),
                       extra=extra or {}))


CANDIDATE = {"npc": "romance_candidate"}
PARTNER = {"npc": "partner"}
GAME = {"game": "romance"}  # player-couple quests offered by the game itself (journal 4.2 'couple')
