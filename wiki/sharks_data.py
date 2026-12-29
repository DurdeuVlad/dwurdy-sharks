"""Everything the wiki takes from Dwurdy Sharks itself.

Health, bite, armor, prey, oceans, recipes and settings come from the newest released
version for Minecraft 1.21.1 (the git tag vX.Y.Z). The drawings are made from the mod's
own models by tools/draw.py. What the pages say about an animal is in species_text.py.
"""
import html
import json
import re
import sys
from pathlib import Path

from PIL import Image

sys.path[:0] = [str(Path(__file__).parent / "shell"), str(Path(__file__).parent)]
from base import Base  # noqa: E402
from species_text import GROUPS, SPECIES  # noqa: E402

E = html.escape
JAVA = "src/main/java/com/dwurdy/sharks"
DATA = "src/main/resources/data/dwurdysharks"
LANG = "src/main/resources/assets/dwurdysharks/lang/en_us.json"
PX = 72  # pixels for one block in the side views, SIDE in tools/draw.py

DANGER = {
    "always": ("Always hunts you", "bad"),
    "touch": ("Attacks if you touch it", "bad"),
    "armor": ("Attacks shiny armor", "bad"),
    "calm": ("Only fights back", ""),
    "peace": ("Never bites", "good"),
}
OCEANS = {
    "warm_ocean": "warm ocean", "lukewarm_ocean": "lukewarm ocean", "deep_lukewarm_ocean": "deep lukewarm ocean",
    "ocean": "ocean", "deep_ocean": "deep ocean", "cold_ocean": "cold ocean", "deep_cold_ocean": "deep cold ocean",
    "frozen_ocean": "frozen ocean", "deep_frozen_ocean": "deep frozen ocean",
    "beach": "beach", "stony_shore": "stony shore", "mangrove_swamp": "mangrove swamp",
}
WATER = {"warm": ("warm_ocean", "lukewarm_ocean", "deep_lukewarm_ocean"), "plain": ("ocean", "deep_ocean"),
         "cold": ("cold_ocean", "deep_cold_ocean", "frozen_ocean", "deep_frozen_ocean"),
         "shore": ("beach", "stony_shore", "mangrove_swamp")}
SOURCE = {  # animals that never appear by themselves
    "thalassoger": "Pillager raids, from the third wave on",
    "land_shark": "Hatches from a megalodon",
    "shark_minion": "Hatches from a Mutated Egg",
}
ITEMS = {"tide_armor_trim_smithing_template": "Tide armor trim template", "#planks": "any planks", "tnt": "TNT",
         "dwurdysharks:soup_sharkfin": "Shark Fin Soup (real fin)", "dwurdysharks:krill_item": "Krill"}
SETTING_TEXT = {  # where the words of docs/CONFIG.md are for programmers
    "spawning.spawningEnabled": "With `false`, no animal of this mod appears by itself any more. Spawn eggs, `/summon`, buckets and breeding still work.",
    "spawning.oceanOnly": "With `true`, they only appear in oceans, leopard sharks also along shores. With `false`, they appear in rivers and lakes too.",
    "spawning.species.<id>Enabled": "Switches one species off. The name is joined to `Enabled`: `spawning.species.megalodonEnabled`.",
    "spawning.time.<id>": "When a species appears: `any`, `day` or `night`. Goblin and megamouth sharks start with `night`.",
    "population.largeSharkGlobalCap": "The most wild sharks in one dimension. `0` means no limit. The game rule `dwurdySharksLargeSharkGlobalCap` wins when it is 0 or higher.",
    "population.ambientFishGlobalCap": "The same for krill, remoras, pilot fish and sardines.",
    "damage.sharkDamageMultiplier": "Multiplies the damage of every bite. `0.5` is half.",
    "damage.megalodonDamage": "Damage of a megalodon's bite. The two multipliers here still apply.",
    "damage.seekerSharkDamage": "Damage of the thalassoger's seeker shark. It goes through armor, a raised shield stops it.",
    "damage.megalodonArmorBypass": "With `true`, no armor helps against a megalodon.",
    "damage.bensSharksStats": "With `true`, sharks have the health, armor, bite, speed and sight of Ben's Sharks 1.3.0. The other settings here still apply.",
    "damage.speciesMultiplier.<id>": "The same for one species. Both multiply.",
    "damage.speciesHealth.<id>": "Health of one species, in half hearts. `0` keeps the normal value.",
    "movement.sharkSpeedMultiplier": "Multiplies the speed of all animals of this mod.",
    "movement.speciesMultiplier.<id>": "The same for one species. Both multiply.",
    "behavior.dryoutDelayTicks": "Ticks out of the water until an animal starts to dry out. 600 are 30 seconds, `0` switches it off.",
    "behavior.dryoutDurationTicks": "Ticks that one spell of drying out lasts.",
    "behavior.itemEatingEnabled": "With `false`, sharks no longer eat food that lies in the water.",
    "behavior.sharksAttackBoats": "With `true`, wild sharks ram boats that someone sits in until they break. Good for keeping players near the shore. It works without the game rule for aggressive sharks.",
    "behavior.aggroFollowRangeMultiplier": "How far sharks see and follow a victim. `2` is twice as far.",
    "behavior.mobsBreakBlocks": "With `false`, axodiles no longer break ice and bonnetheads no longer graze on tall seagrass.",
    "behavior.guardiansHuntSharks": "Guardians attack sharks.",
    "behavior.dolphinsHuntSardines": "Dolphins hunt sardines.",
    "behavior.dolphinsEatSardines": "Dolphins eat sardines that lie in the water and are healed by them.",
    "behavior.huntsPlayers.<id>": "Takes one species out of the game rule for aggressive sharks. Works for the 18 species that the rule is about.",
    "despawn.hardDespawnDistanceBlocks": "A wild animal disappears when no player is this near.",
    "stomach.enabled": "A full shark eats nothing more, can't be fed and leaves fish and animals alone. It is no safer for players. With `false`, sharks are always hungry.",
    "stomach.bigSize": "The same for whale, basking and megamouth sharks.",
}
GROUP_TEXT = {
    "spawning": "Where and when they appear", "population": "How many there may be", "damage": "Bite and health",
    "movement": "Speed", "behavior": "What they do", "despawn": "When they disappear", "stomach": "Hunger",
    "landMine": "Land mine", "bleeding": "Bleeding", "parasite": "Cookiecutter parasite", "feeding": "Feeding",
    "taming": "Taming", "thresherCharges": "Dash charges", "sharkMinion": "Shark minion", "weapons": "Weapons",
    "sharkPlushTrade": "Shark Plush trade",
}


def words(path):
    return path.split(":")[-1].replace("_", " ")


def listing(names):
    names = list(names)
    return names[0] if len(names) == 1 else ", ".join(names[:-1]) + " and " + names[-1]


def hearts(points):
    n = points / 2
    return f"{n:g} heart{'s' if n != 1 else ''}"


class Wiki(Base):
    ARCHIVE = [JAVA + "/entity", JAVA + "/init", DATA, LANG, "docs/CONFIG.md"]
    LOGO = "src/main/resources/assets/dwurdysharks/textures/dwurdy_sharks_icon.png"

    def __init__(self, root):
        super().__init__(root)
        self.lang = json.loads(self.tree[LANG])
        self.names = {i: self.lang[f"entity.dwurdysharks.{i}"] for i in SPECIES}
        self.size = json.loads((self.root / "tools/sizes.json").read_text())
        ents = self.tree[f"{JAVA}/init/DwurdySharksModEntities.java"].decode()
        found = dict(re.findall(r'=\s*animal\("(\w+)",\s*(\w+)::new', ents))
        new = set(found) - set(SPECIES) - {"roll_particle", "shoal"}
        if new:
            raise SystemExit(f"No text in species_text.py for: {', '.join(sorted(new))}")
        self.stats = {i: self.read_stats(found[i]) for i in SPECIES}
        self.prey = {i: self.read_prey(i) for i in SPECIES}
        self.homes = {i: self.read_homes(i) for i in SPECIES}
        self.recipes = {Path(p).stem: json.loads(d) for p, d in self.tree.items() if f"{DATA}/recipe/" in p}

    # ---- the release -----------------------------------------------------

    def read_stats(self, cls):
        code = self.tree[f"{JAVA}/entity/{cls}.java"].decode()
        speed, health, damage, sight = map(float, re.search(
            r"OceanAttributes\.(?:swimmer|walker)\(([\d.]+), ([\d.]+), ([\d.]+), ([\d.]+)\)", code).groups())
        armor = re.search(r"Attributes\.ARMOR, ([\d.]+)\)", code)
        return dict(speed=speed, health=health, damage=damage, sight=sight,
                    armor=min(30.0, float(armor[1])) if armor else 0.0)

    def tag(self, name):
        raw = self.tree.get(f"{DATA}/tags/entity_type/{name}.json")
        if not raw:
            return []
        out = []
        for v in json.loads(raw)["values"]:
            v = v if isinstance(v, str) else v["id"]
            out += self.tag(v.split(":")[1]) if v.startswith("#") else [v]
        return out

    def read_prey(self, i):
        extra = {"nurse_shark": ["dwurdysharks:cookiecutter_shark", "squid", "glow_squid"],
                 "land_shark": ["dwurdysharks:thalassoger", "dwurdysharks:cookiecutter_shark"]}
        return [v.replace("minecraft:", "") for v in extra.get(i) or self.tag(f"{i}_prey")]

    def read_homes(self, i):
        raw = self.tree.get(f"{DATA}/neoforge/biome_modifier/{'shoal' if i == 'sardine' else i}_biome_modifier.json")
        if not raw:
            return None
        d = json.loads(raw)
        biomes = [b.split(":")[-1] for b in ([d["biomes"]] if isinstance(d["biomes"], str) else d["biomes"])]
        s = d["spawners"]
        return dict(biomes=[b for b in OCEANS if b in biomes], weight=s["weight"], low=s["minCount"], high=s["maxCount"])

    # ---- pages -----------------------------------------------------------

    def nav(self, name):
        return [{title: [{self.names[i]: f"animals/{i}.md"} for i in SPECIES if SPECIES[i]["group"] == g]}
                for g, title in GROUPS.items()]

    def files(self):
        out = super().files()
        for f in sorted((self.repo / "src/main/resources/assets/dwurdysharks/textures/item").glob("*.png")):
            out[f"items/{f.name}"] = f.read_bytes()
        return out

    def pages(self):
        return {f"animals/{i}.md": self.page(i) for i in SPECIES}

    def blocks(self, i):
        w, h = self.size[i]
        return (f"{h:.1f} blocks tall" if h > 1.5 * w else f"{w:.1f} blocks long")

    def where(self, i):
        home = self.homes[i]
        if not home:
            return SOURCE[i]
        if len(home["biomes"]) == 9:
            return "Every ocean"
        text = listing(OCEANS[b] for b in home["biomes"])
        return text[0].upper() + text[1:]

    def often(self, i):
        w = self.homes[i]["weight"]
        return "Rare" if w <= 2 else "Now and then" if w <= 5 else "Often"

    def page(self, i):
        t, s, name = SPECIES[i], self.stats[i], self.names[i]
        home = self.homes[i]
        word, tone = DANGER[t["danger"]]
        rows = [("To you", f'<b class="{tone}">{word}</b>'),
                ("Size", self.blocks(i)),
                ("Health", f"{s['health']:g} ({hearts(s['health'])})"),
                ("Bite" if i != "thalassoger" else "Punch", f"{s['damage']:g} ({hearts(s['damage'])})" if s["damage"] else "Does not bite"),
                ("Speed", f"{s['speed']:g}")]
        if s["armor"]:
            rows.append(("Armor", f"{s['armor']:g}"))
        rows.append(("Lives in" if home else "Comes from", self.where(i)))
        if home:
            group = f"{home['low']}" if home["low"] == home["high"] else f"{home['low']} to {home['high']}"
            rows.append(("Seen", self.often(i) + (", alone" if group == "1" else f", {group} at a time")
                         + (", only at night" if i in ("goblin_shark", "megamouth_shark") else "")))
        facts = "".join(f"<div><dt>{a}</dt><dd>{b}</dd></div>" for a, b in rows)
        keys = [i, i.replace("_", " "), name.replace(" Shark", "")] + [k for k in ("tame", "breed", "bucket") if k in t] + (["hammerhead"] if i == "bonnethead_shark" else [])
        out = ["---", f"title: {name}", f"description: {json.dumps(t['short'])}", f"keywords: {json.dumps(keys)}", "---",
               f'<div class="plate"><figure><img src="../../img/animals/{i}-turned.webp" alt="{E(name)}, drawn from its model in the game"></figure>'
               f'<dl class="facts">{facts}</dl></div>', ""]
        out += [self.md(x) + "\n" for x in t["text"]]
        if "picture" in t:
            out += ["{{ picture(%s) }}\n" % ", ".join(json.dumps(x) for x in t["picture"])]
        if "feed" in t:
            out += [f"## What it gives you {{#feed}}\n", f"Use a **{t['feed'][0]}** on it. You get:\n",
                    f'<div class="gift" markdown="1">\n\n{self.md(t["feed"][1])}\n\n</div>\n',
                    "Then wait 5 minutes before you feed the same shark again, and it must not be full. [More about feeding](../start/feed.md)\n" if i != "nurse_shark" else
                    "[More about feeding](../start/feed.md)\n"]
        if "tame" in t:
            out += ["## Tame it {#tame}\n", f"Use **{t['tame']}** on it. Each one works with a chance of 1 in 3, so bring a few. [More about pets](../start/tame.md)\n"]
        if "breed" in t:
            out += ["## Breed it {#breed}\n", f"Give two grown ones **{t['breed']}** and a young one appears." + (" Both must be tame." if "tame" in t else "") + "\n"]
        if t.get("bucket"):
            out += ["## Carry it {#bucket}\n", "Use a **water bucket** on it and you have it in the bucket. It keeps its name and health, and in your aquarium it never disappears.\n"]
        for h, x in t.get("also", {}).items():
            out += [f"## {h}\n", self.md(x) + "\n"]
        links = lambda ids: ", ".join(f"[{self.names[k]}]({k}.md)" for k in ids)
        ours = [v.split(":")[1] for v in self.prey[i] if v.startswith("dwurdysharks:") and v.split(":")[1] in SPECIES]
        rest = [words(v) for v in self.prey[i] if not v.startswith("dwurdysharks:")]
        by = [k for k in SPECIES if f"dwurdysharks:{i}" in self.prey[k]]
        if ours or rest:
            text = " ".join(filter(None, [f"From this mod: {links(ours)}." if ours else "",
                                          f"From Minecraft: {', '.join(rest)}." if rest else ""]))
            out += ["## What it hunts {#hunts}\n", text + "\n"]
        if by:
            guard = " Guardians attack it too." if f"dwurdysharks:{i}" in self.tag("guardian_prey") else ""
            out += ["## What hunts it {#hunted}\n", links(by) + "." + guard + "\n"]
        return "\n".join(out)

    @staticmethod
    def md(text):
        """Links in species_text.py are written from the front page."""
        def fix(m):
            path, _, anchor = m[1].partition("#")
            path = path.rstrip("/")
            path = path.removeprefix("animals/") if path.startswith("animals/") else "../" + path
            return f"]({path}.md{'#' + anchor if anchor else ''})"
        return re.sub(r"\]\(((?!http)[^)]+)\)", fix, text)

    # ---- the size chart --------------------------------------------------

    def marks(self, i):
        t = SPECIES[i]
        out = [t["danger"]]
        out += [k for k in ("feed", "tame", "breed", "bucket") if t.get(k)]
        if self.homes[i]:
            out += [w for w, bs in WATER.items() if set(bs) & set(self.homes[i]["biomes"])]
        return " ".join(out)

    def lineup(self, link):
        order = sorted(SPECIES, key=lambda i: -max(self.size[i]))
        diver = ('<span class="one you"><svg style="width:calc(.5*var(--u));height:calc(1.8*var(--u))" viewBox="0 0 8 29" shape-rendering="crispEdges" aria-hidden="true">'
                 '<path d="M0 0h8v8H0zM2 8.500h4v11H2zM2 20h4v9H2z"/></svg><b>You</b><small>1.8 blocks</small></span>')
        out = []
        for n, i in enumerate(order):
            w, h = Image.open(self.root / f"docs/img/animals/{i}.webp").size
            size = f"{max(self.size[i]):.1f}"
            out.append(f'<a class="one" href="{link(f"animals/{i}/")}" data-is="{self.marks(i)}">'
                       f'<img src="{link(f"img/animals/{i}.webp")}" style="width:calc({w / PX:.3f}*var(--u))" width="{w}" height="{h}" alt="">'
                       f"<b>{E(self.names[i])}</b><small>{size}</small></a>")
            if n == 0:
                out.append(diver)
        return "".join(out)

    def home_lineup(self):
        return self.lineup(lambda path: path)

    def m_chart(self, link):
        return f'<div class="lineup">{self.lineup(link)}</div>'

    def m_filter(self, link):
        def pick(title, name, options):
            radios = "".join(f'<label><input type="radio" name="{name}" value="{v}"{" checked" if not v else ""}><span>{o}</span></label>' for v, o in options)
            return f"<fieldset><legend>{title}</legend>{radios}</fieldset>"
        return ('<form class="sieve" data-sieve>'
                + pick("Water", "water", [("", "Any"), ("warm", "Warm"), ("plain", "Plain"), ("cold", "Cold"), ("shore", "Shore")])
                + pick("Show", "does", [("", "All"), ("feed", "Gives you something"), ("tame", "Can be tamed"), ("bucket", "Fits in a bucket"),
                                        ("peace", "Never bites"), ("always", "Always hunts you")])
                + '<output aria-live="polite"></output></form>')

    def m_animal_table(self, link):
        rows = "".join(
            f'<tr><td><a href="{link(f"animals/{i}/")}">{E(self.names[i])}</a></td><td>{s["health"]:g}</td><td>{s["damage"]:g}</td><td>{s["armor"]:g}</td>'
            f'<td>{s["speed"]:g}</td><td>{DANGER[SPECIES[i]["danger"]][0]}</td></tr>'
            for i, s in sorted(self.stats.items(), key=lambda x: self.names[x[0]]))
        return ('<div class="numbers"><table><thead><tr><th>Animal</th><th>Health</th><th>Bite</th><th>Armor</th><th>Speed</th><th>To you</th></tr></thead>'
                f"<tbody>{rows}</tbody></table></div>")

    def m_water_table(self, link):
        rows = ""
        for b, title in OCEANS.items():
            here = sorted((i for i in SPECIES if self.homes[i] and b in self.homes[i]["biomes"]), key=lambda i: (-self.homes[i]["weight"], self.names[i]))
            rows += (f"<tr><td><b>{title[0].upper() + title[1:]}</b></td><td>"
                     + ", ".join(f'<a href="{link(f"animals/{i}/")}">{E(self.names[i])}</a>' for i in here) + "</td></tr>")
        return f'<table class="stacked"><thead><tr><th>Where you are</th><th>Who lives there, the most common first</th></tr></thead><tbody>{rows}</tbody></table>'

    def m_gifts(self, link):
        rows = ""
        for i, t in SPECIES.items():
            if "feed" not in t:
                continue
            food, gift = t["feed"]
            gift = re.sub(r"\*\*(.*?)\*\*", r"\1", re.sub(r"\[(.*?)\]\(.*?\)", r"\1", gift))
            gift = re.split(r"(?<=[^0-9])\. ", gift)[0].rstrip(".")
            rows += (f'<a class="offer" href="{link(f"animals/{i}/")}"><img src="{link(f"img/animals/{i}-turned.webp")}" loading="lazy" alt="">'
                     f"<b>{E(self.names[i])}</b><small>{food}</small><span>{E(gift)}</span></a>")
        return f'<div class="offers">{rows}</div>'

    # ---- recipes ---------------------------------------------------------

    def item(self, ref):
        if isinstance(ref, list):
            return self.item(ref[0])
        if isinstance(ref, dict):
            ref = ref.get("item") or "#" + ref["tag"]
        ref = ref.replace("minecraft:", "")
        if ref in ITEMS:
            return ITEMS[ref]
        if ref.startswith("dwurdysharks:"):
            k = ref.split(":")[1]
            return self.lang.get(f"item.dwurdysharks.{k}") or self.lang[f"block.dwurdysharks.{k}"]
        return ref.lstrip("#").replace("_", " ").capitalize()

    def cell(self, ref):
        ours = json.dumps(ref).count("dwurdysharks:")
        return f'<i{" class=ours" if ours else ""}>{E(self.item(ref))}</i>'

    def m_recipe(self, link, *names):
        out = ""
        for name in names:
            d = self.recipes[name]
            res = d["result"]
            title = self.item(res["id"]) + (f" x{res['count']}" if res.get("count", 1) > 1 else "")
            if "pattern" in d:
                n = max(map(len, d["pattern"]))
                cells = "".join("<i class=no></i>" if c == " " else self.cell(d["key"][c]) for row in d["pattern"] for c in row.ljust(n))
                where = "Crafting table" if n > 2 or len(d["pattern"]) > 2 else "Crafting, also by hand"
            elif d["type"].endswith("shapeless"):
                n = 3 if len(d["ingredients"]) > 4 else 2
                cells = "".join(map(self.cell, d["ingredients"]))
                where = "Crafting table, in any order" if n == 3 else "Crafting, in any order, also by hand"
            else:
                n, where = 3, "Smithing table"
                empty = lambda x: x in ([], {}) or not x
                cells = "".join("<i class=no>leave empty</i>" if empty(d[k]) else self.cell(d[k]) for k in ("template", "base", "addition"))
            out += (f'<figure class="recipe"><div class="grid" style="--n:{n}">{cells}</div>'
                    f"<figcaption><b>{E(title)}</b>{where}</figcaption></figure>")
        return f'<div class="recipes">{out}</div>'

    # ---- settings --------------------------------------------------------

    def settings(self):
        group, out = None, {}
        for line in self.tree["docs/CONFIG.md"].decode().split("\n"):
            m = re.match(r"### `\[(\w+)\]`", line)
            if m:
                group = m[1]; out[group] = []
            elif line.startswith("## "):
                group = None
            elif group and line.startswith("| `"):
                c = [x.strip() for x in line.strip("|").split("|")]
                key = c[0].strip("`")
                key = key if key.startswith(group + ".") else f"{group}.{key}"
                limits = c[2].replace("\u2013", " to ") if len(c) == 4 else ""
                out[group].append((key, c[1].strip("`"), limits, SETTING_TEXT.get(key, c[-1])))
        lost = set(SETTING_TEXT) - {k for g in out.values() for k, *_ in g}
        if lost:
            raise SystemExit(f"Settings that no longer exist: {lost}")
        return out

    def m_settings(self, link):
        out = []
        for g, rows in self.settings().items():
            out.append(f"## {GROUP_TEXT[g]} {{#{g}}}\n")
            for key, default, limits, text in rows:
                text = re.sub(r"`(dwurdysharks:[^`]+)`", r"`\1`", text)
                out.append(f'<div class="setting" markdown="1">\n<h3 id="{E(key)}"><code>{E(key)}</code></h3>\n\n{text}\n\n'
                           f'<p class="meta">Normal: <code>{E(default)}</code>{f"<span>{limits}</span>" if limits else ""}</p>\n</div>\n')
        return "\n".join(out)

    def m_species_ids(self, link):
        return ", ".join(f"`{i}`" for i in sorted(SPECIES)) + ", `shoal`"
