#!/usr/bin/env python3
"""Builds the player wiki for Dominion, Dark Torch and Wrought into one HTML file.

    python3 -I build.py                       # uses ./.repos/dominion and ./.repos/dark-torch
    python3 -I build.py --fetch               # clones or pulls both repos into ./.repos first
    python3 -I build.py --dominion PATH --dark-torch PATH --wrought PATH
    python3 -I build.py --out dist/index.html

Hand-written pages live in pages/<mod>/*.md. Tables that come straight from the mods' data
(recipes, token mobs, where things grow, food groups, dark light blocks) are filled in from the
repos at build time through {{...}} tags, so re-running the build picks up the mods' latest changes.
See README.md for the page format and the list of tags.
"""
import argparse
import base64
import datetime
import html
import json
import os
import re
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPOS = {"dominion": "https://github.com/alex-lacy/dominion", "dark-torch": "https://github.com/alex-lacy/dark-torch",
         "wrought": "https://github.com/alex-lacy/wrought"}
MODS = {
    "dominion": {"name": "Dominion", "ns": "dominion"},
    "dark-torch": {"name": "Dark Torch", "ns": "darktorch"},
    "wrought": {"name": "Wrought", "ns": "wrought", "dev": "Beta: every number is a placeholder until the balance pass."},
}

# ----------------------------------------------------------------------------- names


NAME_FIX = {
    "clay_ball": "Clay Ball", "quartz": "Nether Quartz", "lapis_lazuli": "Lapis Lazuli", "raw_iron": "Raw Iron",
    "snowball": "Snowball", "melon": "Melon", "cocoa_beans": "Cocoa Beans", "bamboo_block": "Block of Bamboo",
    "powder_snow_bucket": "Powder Snow Bucket", "goat_milk_bucket": "Milk from Goats", "tnt": "TNT",
    "armadillo_scute": "Armadillo Scute", "resin_clump": "Resin Clump", "poplar_log": "Poplar Log",
}
PREFERRED_RECIPES = {"handle_oak"}  # shown when several recipes make the same item
TAG_FIX = {"signs": "Any Sign", "banners": "Any Banner", "wool": "Any Wool"}


class Names:
    def __init__(self):
        self.lang = {}

    def load_lang(self, path):
        if os.path.exists(path):
            with open(path, encoding="utf-8") as f:
                self.lang.update(json.load(f))

    def item(self, ident):
        ident = ident.strip()
        if ident.startswith("#"):
            ns, path = ident[1:].split(":", 1)
            if path in TAG_FIX:
                return TAG_FIX[path]
            if path.endswith("_logs"):
                return "Any " + title(path[:-5]) + " Log"
            return "Any " + title(path.rstrip("s"))
        ns, path = ident.split(":", 1) if ":" in ident else ("minecraft", ident)
        for k in (f"item.{ns}.{path}", f"block.{ns}.{path}", f"entity.{ns}.{path}"):
            if k in self.lang:
                return self.lang[k]
        if path in NAME_FIX:
            return NAME_FIX[path]
        return title(path)


def title(path):
    small = {"of", "the", "o", "and"}
    words = path.replace("_", " ").split()
    return " ".join(w if (i and w in small) else w.capitalize() for i, w in enumerate(words))


def biome_name(ident):
    path = ident.split(":", 1)[-1]
    return {"old_growth_pine_taiga": "Old Growth Pine Taiga", "old_growth_spruce_taiga": "Old Growth Spruce Taiga",
            "old_growth_birch_forest": "Old Growth Birch Forest", "mushroom_fields": "Mushroom Fields"}.get(path, title(path))


def esc(s):
    return html.escape(str(s), quote=True)


# ----------------------------------------------------------------------------- icons


# Tags and items with no plain model, shown with a stand-in icon.
ICON_ALIAS = {
    "minecraft:oak_logs": "minecraft:oak_log", "minecraft:spruce_logs": "minecraft:spruce_log", "minecraft:birch_logs": "minecraft:birch_log",
    "minecraft:jungle_logs": "minecraft:jungle_log", "minecraft:acacia_logs": "minecraft:acacia_log", "minecraft:dark_oak_logs": "minecraft:dark_oak_log",
    "minecraft:mangrove_logs": "minecraft:mangrove_log", "minecraft:cherry_logs": "minecraft:cherry_log", "minecraft:pale_oak_logs": "minecraft:pale_oak_log",
    "minecraft:signs": "minecraft:oak_sign", "minecraft:banners": "minecraft:white_wool", "minecraft:goat_milk_bucket": "minecraft:milk_bucket", "minecraft:wool": "minecraft:white_wool",
    "minecraft:chest": "@minecraft:textures/entity/chest/normal", "minecraft:white_banner": "minecraft:white_wool",
    "armor": "minecraft:iron_chestplate", "dark_armor": "darktorch:dark_iron_chestplate", "abyssal_armor": "darktorch:abyssal_iron_chestplate",
}
FACE_ORDER = ("layer0", "front", "side", "all", "texture", "end", "top", "cross", "torch", "lantern", "candle", "fire", "particle")


class Icons:
    """Item icons as data URIs. An item's icon is found the way the game finds it: items/<id>.json names a
    model, the model (through its parents) names textures, and a flat item texture or a block's face is used.
    Roots are asset folders (each holding assets/<ns>/...): the vanilla assets, Dark Torch's generated
    assets, and both mods' own resources."""

    def __init__(self, roots):
        self.roots = [r for r in roots if r and os.path.isdir(os.path.join(r, "assets"))]
        self.cache = {}

    def find(self, ns, rel):
        for r in self.roots:
            p = os.path.join(r, "assets", ns, rel)
            if os.path.exists(p):
                return p
        return None

    def load(self, ns, rel):
        p = self.find(ns, rel)
        if not p:
            return None
        try:
            return json.load(open(p, encoding="utf-8"))
        except Exception:
            return None

    @staticmethod
    def split(ref, default_ns="minecraft"):
        return ref.split(":", 1) if ":" in ref else (default_ns, ref)

    def model_textures(self, ref, depth=0):
        ns, path = self.split(ref)
        m = self.load(ns, f"models/{path}.json")
        if not m or depth > 8:
            return {}
        tex = {}
        if "parent" in m:
            tex.update(self.model_textures(m["parent"], depth + 1))
        tex.update(m.get("textures", {}))
        return tex

    def first_model(self, node):
        if isinstance(node, dict):
            if isinstance(node.get("model"), str):
                return node["model"]
            for k in ("model", "fallback", "on_false", "on_true", "cases", "entries"):
                if k in node:
                    r = self.first_model(node[k])
                    if r:
                        return r
            for v in node.values():
                r = self.first_model(v)
                if r:
                    return r
        elif isinstance(node, list):
            for v in node:
                r = self.first_model(v)
                if r:
                    return r
        return None

    def texture_for(self, ident):
        ident = ICON_ALIAS.get(ident, ident)
        if ident.startswith("@"):
            ns, path = self.split(ident[1:])
            return self.find(ns, path + ".png")
        ns, path = self.split(ident)
        direct = self.find(ns, f"textures/item/{path}.png")
        if direct:
            return direct
        item = self.load(ns, f"items/{path}.json")
        model = self.first_model(item) if item else None
        if not model:
            model = f"{ns}:item/{path}"
        tex = self.model_textures(model)
        if not tex:
            tex = self.model_textures(f"{ns}:block/{path}")
        for key in FACE_ORDER:
            v = tex.get(key)
            for _ in range(5):
                if isinstance(v, str) and v.startswith("#"):
                    v = tex.get(v[1:])
            if isinstance(v, str):
                tns, tpath = self.split(v)
                p = self.find(tns, f"textures/{tpath}.png")
                if p:
                    return p
        return self.find(ns, f"textures/block/{path}.png")

    def tint_for(self, ident):
        """The first tint an item definition gives (a constant, or a dynamic tint's default), as 0xRRGGBB."""
        ns, path = self.split(ICON_ALIAS.get(ident, ident))
        item = self.load(ns, f"items/{path}.json")
        tints = item.get("model", {}).get("tints") if isinstance(item, dict) and isinstance(item.get("model"), dict) else None
        if not tints:
            return None
        t = tints[0]
        v = t.get("value", t.get("default"))
        return v & 0xFFFFFF if isinstance(v, int) else None

    def uri(self, ident):
        ident = ident.lstrip("#")
        if ident in self.cache:
            return self.cache[ident]
        p = self.texture_for(ident)
        out = None
        if p:
            try:
                from PIL import Image
                import io
                im = Image.open(p).convert("RGBA")
                w, h = im.size
                if h > w:  # animated strip: first frame
                    im = im.crop((0, 0, w, w))
                if ident.endswith("chest") and "entity/chest" in p:  # chest front from the entity sheet
                    s = w / 64
                    im = im.crop((int(14 * s), int(14 * s), int(28 * s), int(28 * s)))
                tint = self.tint_for(ident)
                if tint is not None:
                    r0, g0, b0 = tint >> 16 & 255, tint >> 8 & 255, tint & 255
                    ch = im.split()
                    im = Image.merge("RGBA", [c.point(lambda v, k=k: v * k // 255) for c, k in zip(ch[:3], (r0, g0, b0))] + [ch[3]])
                if im.size[0] > 32:
                    im = im.resize((32, 32), Image.NEAREST)
                buf = io.BytesIO()
                im.save(buf, "PNG", optimize=True)
                out = "data:image/png;base64," + base64.b64encode(buf.getvalue()).decode()
            except ImportError:
                out = "data:image/png;base64," + base64.b64encode(open(p, "rb").read()).decode()
        self.cache[ident] = out
        return out


# ----------------------------------------------------------------------------- data from the repos


class Data:
    def __init__(self, dom, dt, vanilla=None, dark_assets=None, wr=None):
        self.dom, self.dt, self.wr = dom, dt, wr
        self.names = Names()
        self.names.load_lang(os.path.join(dom, "src/main/resources/assets/dominion/lang/en_us.json"))
        self.names.load_lang(os.path.join(dt, "src/main/resources/assets/darktorch/lang/en_us.json"))
        if wr:
            self.names.load_lang(os.path.join(wr, "src/main/resources/assets/wrought/lang/en_us.json"))
        self.icons = Icons([os.path.join(dom, "src/main/resources"), os.path.join(dt, "src/main/resources"),
                            os.path.join(wr, "src/main/resources") if wr else None, dark_assets, vanilla])
        self.recipes = {}
        self.load_recipes("dominion", dom)
        self.load_recipes("darktorch", dt)
        if wr:
            self.load_recipes("wrought", wr)
        self.load_twins()

    def load_recipes(self, ns, root):
        d = os.path.join(root, f"src/main/resources/data/{ns}/recipe")
        if not os.path.isdir(d):
            return
        for fn in sorted(os.listdir(d)):
            if not fn.endswith(".json"):
                continue
            with open(os.path.join(d, fn), encoding="utf-8") as f:
                r = json.load(f)
            res = r.get("result", {}).get("id") if isinstance(r.get("result"), dict) else None
            if "pattern" not in r and not (isinstance(r.get("ingredients"), list) and all(isinstance(x, (str, list, dict)) and not (isinstance(x, dict) and "count" in x) for x in r["ingredients"])):
                continue  # stonecutting, smelting, condensing and Wrought's own recipe types are described in the pages
            if (res or f"{ns}:{fn[:-5]}") in self.recipes and fn[:-5] not in PREFERRED_RECIPES:
                continue  # several recipes make it (a glow gem per colour): show the first
            self.recipes[res or f"{ns}:{fn[:-5]}"] = r

    def load_twins(self):
        """Dark and abyssal light blocks: their recipes are generated at build time from twins.txt."""
        self.twins = []
        p = os.path.join(self.dt, "tools/twins.txt")
        if not os.path.exists(p):
            return
        for line in open(p, encoding="utf-8"):
            line = line.split("#", 1)[0].split()
            if len(line) < 5 or line[3] != "item":
                continue
            dark, vanilla, mode = line[0], line[1], line[2]
            self.twins.append((dark, vanilla, mode))
            ing = (["darktorch:darkness_matter", f"minecraft:{vanilla}"] if mode != "abyss"
                   else ["darktorch:darkness_matter", "darktorch:darkness_matter", f"darktorch:dark_{vanilla}"])
            self.recipes.setdefault(f"darktorch:{dark}", {"type": "minecraft:crafting_shapeless", "ingredients": ing,
                                                          "result": {"id": f"darktorch:{dark}"}})

    def read(self, root, rel):
        p = os.path.join(root, rel)
        return open(p, encoding="utf-8").read() if os.path.exists(p) else ""


# ----------------------------------------------------------------------------- generated blocks


def slot(data, ident, big=False):
    if not ident:
        return '<span class="slot empty"></span>'
    name = data.names.item(ident)
    uri = data.icons.uri(ident)
    inner = (f'<img src="{uri}" alt="">' if uri else f'<span class="ab">{esc(abbr(name))}</span>')
    return f'<span class="slot{" big" if big else ""}" title="{esc(name)}"><span class="ico">{inner}</span><span class="nm">{esc(name)}</span></span>'


def abbr(name):
    w = [x for x in re.split(r"[\s']+", name) if x and x.lower() not in ("any", "of", "block")]
    return "".join(x[0] for x in w[:2]).upper() or name[:2]


def chip(data, ident):
    name = data.names.item(ident)
    uri = data.icons.uri(ident)
    img = f'<img src="{uri}" alt="">' if uri else ""
    return f'<span class="chip">{img}{esc(name)}</span>'


def ing_id(x):
    if isinstance(x, str):
        return x
    if isinstance(x, list):
        return ing_id(x[0])
    if isinstance(x, dict):
        return x.get("item") or ("#" + x["tag"] if "tag" in x else "?")
    return "?"


def recipe_html(data, ident):
    if ident == "darktorch:darken_armor":
        return darken_armor_html(data)
    r = data.recipes.get(ident)
    if not r:
        return f'<p class="missing">No crafting recipe found for {esc(ident)}: it is found or dropped, not crafted.</p>'
    res = r["result"]
    count = res.get("count", 1)
    grid = [[None] * 3 for _ in range(3)]
    if r["type"].endswith("crafting_shaped"):
        kind = "Shaped"
        for y, row in enumerate(r["pattern"]):
            for x, ch in enumerate(row):
                if ch != " ":
                    grid[y][x] = ing_id(r["key"][ch])
    else:
        kind = "Shapeless: any arrangement"
        for i, g in enumerate(r["ingredients"]):
            grid[i // 3][i % 3] = ing_id(g)
    counts = {}
    for row in grid:
        for c in row:
            if c:
                counts[c] = counts.get(c, 0) + 1
    cells = "".join(slot(data, c) for row in grid for c in row)
    needs = ", ".join(f"{n} × {esc(data.names.item(c))}" if n > 1 else esc(data.names.item(c)) for c, n in counts.items())
    out_name = data.names.item(res["id"])
    return (f'<figure class="recipe" data-search="{esc(out_name)}"><div class="rhead"><b>{esc(out_name)}</b>'
            f'{f" × {count}" if count > 1 else ""}<span class="kind">{kind}</span></div>'
            f'<div class="rbody"><div class="grid">{cells}</div><span class="arrow" aria-hidden="true"></span>'
            f'{slot(data, res["id"], True)}</div><figcaption>Needs: {needs}</figcaption></figure>')


def icon_slot(data, key, title_text, label, big=False):
    uri = data.icons.uri(key)
    inner = f'<img src="{uri}" alt="">' if uri else f'<span class="ab">{esc(abbr(label))}</span>'
    return f'<span class="slot{" big" if big else ""}" title="{esc(title_text)}"><span class="ico">{inner}</span><span class="nm">{esc(label)}</span></span>'


def darken_armor_html(data):
    out = []
    for tier, wool, core in (("Dark", "darktorch:dark_wool", "darktorch:dark_core"), ("Abyssal", "darktorch:abyssal_wool", "darktorch:abyssal_core")):
        cells = []
        for y in range(3):
            for x in range(3):
                if x == 1 and y == 1:
                    cells.append(icon_slot(data, "armor", "Any armor piece", "Armor piece"))
                elif x == 1 and y == 2:
                    cells.append(slot(data, core))
                else:
                    cells.append(slot(data, wool))
        out.append(f'<figure class="recipe" data-search="{tier} armor"><div class="rhead"><b>{tier} armor</b><span class="kind">Shaped</span></div>'
                   f'<div class="rbody"><div class="grid">{"".join(cells)}</div><span class="arrow" aria-hidden="true"></span>'
                   f'{icon_slot(data, tier.lower() + "_armor", "The same piece, " + tier.lower(), tier + " piece", True)}</div>'
                   f'<figcaption>Needs: 7 × {esc(data.names.item(wool))}, 1 × {esc(data.names.item(core))}, the armor piece in the middle</figcaption></figure>')
    return '<div class="recipes">' + "".join(out) + "</div>"


def recipes_html(data, idents):
    return '<div class="recipes">' + "".join(recipe_html(data, i) for i in idents) + "</div>"


TRAIT_EFFECT = {"slowness": "Slowness", "poison": "Poison", "darkness": "Darkness", "weakness": "Weakness",
                "invisibility": "Invisibility", "speed": "Speed", "resistance": "Resistance", "fire_resistance": "Fire Resistance"}


def pct(v, more, less):
    v = float(v)
    d = round(abs(v - 1) * 100)
    return f"{d}% {more if v > 1 else less}"


def token_traits(kv):
    t = []
    for k, v in kv:
        if k == "hp":
            t.append(pct(v, "more health", "less health"))
        elif k == "speed":
            t.append(pct(v, "faster", "slower"))
        elif k == "damage":
            t.append(pct(v, "harder hits", "softer hits"))
        elif k == "armor":
            t.append(f"+{v} armour")
        elif k == "knockback":
            t.append(f"shrugs off {round(float(v) * 100)}% of knockback")
        elif k == "scale":
            t.append(pct(v, "bigger", "smaller"))
        elif k == "spawn":
            eff = v.split(":")[0]
            t.append("always invisible" if eff == "invisibility" else f"permanent {TRAIT_EFFECT.get(eff, title(eff))}")
        elif k == "hit":
            eff, lvl, sec = (v.split(":") + ["", ""])[:3]
            t.append(f"its hits give {TRAIT_EFFECT.get(eff, title(eff))} ({sec}s)")
        elif k == "drops":
            t.append(f"drops {title(v)} instead of bones")
        elif k == "from":
            t.append(f"spawns in place of {v}s")
        elif k == "fuse":
            t.append(f"{'short' if int(v) < 30 else 'long'} fuse ({int(v) / 20:g}s; a creeper's is 1.5s)")
        elif k == "blast":
            t.append(f"{'small' if int(v) < 3 else 'big'} blast (power {v}; a creeper's is 3)")
        elif k == "aftershock":
            r, ticks = (v.split(":") + ["20"])[:2]
            t.append(f"a second, smaller blast {int(ticks) / 20:g}s later")
        elif k == "split":
            t.append(f"crumbles into a baby {title(v)} when it dies")
        elif k == "baby" and v == "true":
            t.append("always a baby")
    return t


def token_mobs_html(data):
    txt = data.read(data.dom, "src/main/resources/data/dominion/token_mobs/token_mobs.txt")
    imgdir = os.path.join(HERE, "assets/token-mobs")
    group, groups = None, []
    for line in txt.splitlines():
        s = line.strip()
        if s.startswith("# ") and len(s.split()) == 2 and s[2:].isalpha():
            group = s[2:]
            groups.append((group, []))
        elif s.startswith("token "):
            parts = s.split()
            ident, biome, base = parts[1], parts[2], parts[3]
            tint = parts[4]
            kv = [p.split("=", 1) for p in parts[5:] if "=" in p]
            if not groups:
                groups.append(("Other", []))
            groups[-1][1].append((ident, biome, base, tint, kv))
    mobs_all = [m for _, ms in groups for m in ms]

    def origin(ident, base, allm):
        for i, _, _, _, kv in allm:
            if ("split", ident) in [tuple(x) for x in kv]:
                return f"comes out of a {title(i)}"
        return f"replaces a {base}"
    out = ['<div class="filters" role="group" aria-label="Climate">'
           '<button type="button" class="fbtn on" data-band="all">All</button>']
    for g, _ in groups:
        out.append(f'<button type="button" class="fbtn" data-band="{esc(g.lower())}">{esc(g)}</button>')
    out.append('</div><div class="mobs">')
    for g, mobs in groups:
        for ident, biome, base, tint, kv in mobs:
            img = os.path.join(imgdir, ident + ".png")
            pic = ""
            if os.path.exists(img):
                pic = '<img src="data:image/png;base64,' + base64.b64encode(open(img, "rb").read()).decode() + '" alt="">'
            traits = "".join(f"<li>{esc(x)}</li>" for x in token_traits(kv))
            out.append(f'<article class="mob" data-band="{esc(g.lower())}" data-search="{esc(title(ident))} {esc(biome_name(biome))}">'
                       f'<div class="mpic" style="--tint:#{esc(tint)}">{pic}</div><div class="mtext"><h4>{esc(title(ident))}</h4>'
                       f'<p class="mwhere">{esc(biome_name(biome))} · {esc(origin(ident, base, mobs_all))}</p><ul>{traits}</ul></div></article>')
    out.append("</div>")
    return "".join(out)


def bands_of(data):
    """biome id -> (band, kind), from the economy data."""
    txt = data.read(data.dom, "src/main/resources/data/dominion/economy/economy.txt")
    out = {}
    for line in txt.splitlines():
        p = line.split()
        if len(p) >= 4 and p[0] == "biome":
            out[p[1]] = (p[2], p[3])
    return out


def homes_html(data):
    bands = bands_of(data)
    txt = data.read(data.dom, "src/main/resources/data/dominion/economy/scarcity.txt")
    items, ores, animals = {}, {}, {}
    crops = set()
    for line in txt.splitlines():
        p = line.split()
        if len(p) < 2 or p[0] not in ("item", "ore", "crop", "animal", "breeder"):
            continue
        kind, ident, homes = p[0], p[1], p[2:]
        if kind == "ore":
            metal = re.sub(r"^raw_|_ingot$|_block$|_lazuli$", "", ident.split(":")[1])
            ores.setdefault(metal, homes)
        elif kind in ("animal", "breeder"):
            animals[ident] = homes
        elif kind == "crop":
            crops.add(ident)
            items.setdefault(ident, homes)
        else:
            items[ident] = homes

    def where(homes):
        bits = []
        for h in homes:
            if h.startswith("band:"):
                b = h[5:]
                bits.append(f'<span class="band b-{esc(b)}">all {esc(b)} lands</span>')
            else:
                b = bands.get(h, ("", ""))[0]
                bits.append(f'<span class="bio" data-b="{esc(b)}">{esc(biome_name(h))}</span>')
        return " ".join(bits)

    def table(rows, head):
        body = "".join(f'<tr data-search="{esc(n)}"><td>{c}</td><td>{w}</td></tr>' for n, c, w in rows)
        return f'<div class="tablewrap"><table class="homes"><thead><tr><th>{head}</th><th>Only from</th></tr></thead><tbody>{body}</tbody></table></div>'

    ore_names = {"coal": "Coal", "iron": "Iron", "copper": "Copper", "gold": "Gold", "redstone": "Redstone", "lapis": "Lapis Lazuli", "diamond": "Diamond"}
    wood = [(i, h) for i, h in items.items() if i.endswith("_log") or i.endswith("bamboo_block")]
    other = [(i, h) for i, h in items.items() if (i, h) not in wood]
    crop_rows = [(i, h) for i, h in other if i in crops]
    goods = [(i, h) for i, h in other if i not in crops]
    parts = ['<label class="tfilter"><span>Filter</span><input type="search" id="homes-filter" placeholder="Type an item or biome, such as melon or desert"></label>']
    # Random ore homes (Dominion's default since 0.2.0-beta.42): an ore can lie under any land region in the climate
    # bands of its listed homes, and each world picks its own. The listed regions are the homes on Fixed worlds.
    band_order = ["frozen", "boreal", "temperate", "wet", "arid"]
    def ore_bands(homes):
        bs = {bands.get(h, ("", ""))[0] for h in homes}
        return " ".join(f'<span class="band b-{esc(b)}">{esc(b)} lands</span>' for b in band_order if b in bs)
    parts.append("<h3>Ores</h3><p>Ore is only found in vein structures. Each world picks its own ore regions, so the same ore "
                 "sits under different regions from one world to the next, but always within its climate bands. Use your dowsing rod "
                 "and <code>/claim</code> to find out what's under your world. On a world made with <b>Ore homes: Fixed</b>, "
                 "the veins sit under the listed regions.</p>")
    body = "".join(f'<tr data-search="{esc(ore_names.get(m, title(m)))}"><td>{esc(ore_names.get(m, title(m)))}</td><td>{ore_bands(h)}</td><td>{where(h)}</td></tr>'
                   for m, h in ores.items())
    parts.append(f'<div class="tablewrap"><table class="homes"><thead><tr><th>Ore</th><th>Can be under</th><th>Fixed worlds</th></tr></thead><tbody>{body}</tbody></table></div>')
    parts.append("<h3>Crops that only grow at home</h3><p>Planting one anywhere else tells you where it does grow.</p>")
    parts.append(table([(data.names.item(i), chip(data, i), where(h)) for i, h in crop_rows], "Crop"))
    parts.append("<h3>Animals that only breed at home</h3><p>Outside its homes an animal won't breed. Frogs count where the tadpole grows up.</p>")
    parts.append(table([(data.names.item(i), esc(title(i.split(':')[1])), where(h)) for i, h in animals.items()], "Animal"))
    parts.append("<h3>Wood</h3><p>Saplings only grow into trees in these regions.</p>")
    parts.append(table([(data.names.item(i), chip(data, i), where(h)) for i, h in wood], "Log"))
    parts.append("<h3>Other homed goods</h3><p>Only gathered, looted, fished or bought from villagers in these places.</p>")
    parts.append(table([(data.names.item(i), chip(data, i), where(h)) for i, h in goods], "Item"))
    return "".join(parts)


def regions_html(data):
    bands = bands_of(data)
    order = ["frozen", "boreal", "temperate", "wet", "arid"]
    by = {b: [] for b in order}
    seas = []
    for biome, (band, kind) in bands.items():
        if kind == "sea":
            seas.append((biome, band))
        else:
            by.setdefault(band, []).append((biome, kind))
    out = ['<div class="bands">']
    blurb = {"frozen": "the far north", "boreal": "cold forests and hills", "temperate": "the green middle",
             "wet": "jungles and swamps", "arid": "the hot south"}
    for b in order:
        lis = "".join(f'<li>{esc(biome_name(x))}{" <em>(island)</em>" if k == "island" else ""}</li>' for x, k in by.get(b, []))
        out.append(f'<section class="bandcard b-{b}"><h4>{title(b)}</h4><p>{blurb.get(b, "")}</p><ul>{lis}</ul></section>')
    lis = "".join(f"<li>{esc(biome_name(x))}</li>" for x, _ in seas)
    out.append(f'<section class="bandcard b-sea"><h4>Seas</h4><p>around the coast, coldest in the north</p><ul>{lis}</ul></section></div>')
    return "".join(out)


def food_groups_html(data):
    txt = data.read(data.dom, "src/main/resources/data/dominion/diet/food_groups.txt")
    groups = {}
    for line in txt.splitlines():
        s = line.split("#", 1)[0].strip() if not line.startswith("#") else ""
        if not s:
            continue
        p = s.split()
        for g in p[1:]:
            if g != "none":
                groups.setdefault(g, []).append(p[0])
    names = {"grain": "Grain", "vegetable": "Vegetables", "fruit": "Fruit", "meat": "Meat", "fish": "Fish", "sweet": "Sweets"}
    out = ['<div class="foods">']
    for g in ["grain", "vegetable", "fruit", "meat", "fish", "sweet"]:
        lis = ", ".join(esc(data.names.item(i)) for i in groups.get(g, []))
        out.append(f'<section class="food"><h4>{names[g]}</h4><p>{lis}</p></section>')
    out.append("</div>")
    return "".join(out)


def light_twins_html(data):
    rows = []
    seen = set()
    for dark, vanilla, mode in data.twins:
        if mode == "abyss" or vanilla in seen:
            continue
        seen.add(vanilla)
        a = f"abyssal_{vanilla}"
        rows.append(f'<tr data-search="{esc(title(vanilla))}"><td>{chip(data, "minecraft:" + vanilla)}</td>'
                    f'<td>{chip(data, "darktorch:" + dark)}</td><td>{chip(data, "darktorch:" + a)}</td></tr>')
    return ('<div class="tablewrap"><table><thead><tr><th>Light source</th><th>Dark twin<br><small>light + 1 Darkness Matter</small></th>'
            '<th>Abyssal twin<br><small>dark twin + 2 Darkness Matter</small></th></tr></thead><tbody>' + "".join(rows) + "</tbody></table></div>")


def image_html(arg):
    """{{img file.png Caption text}}: a picture from assets/pictures, inlined. Several files before the caption
    (file.png file2.png Caption) sit side by side."""
    words = arg.split()
    files = [w for w in words if re.search(r"\.(png|gif|jpg)$", w)]
    cap = " ".join(w for w in words if w not in files)
    imgs = []
    for f in files:
        p = os.path.join(HERE, "assets/pictures", f)
        if not os.path.exists(p):
            raise SystemExit(f"no picture {p}")
        mime = "image/gif" if f.endswith(".gif") else "image/jpeg" if f.endswith(".jpg") else "image/png"
        imgs.append(f'<img src="data:{mime};base64,{base64.b64encode(open(p, "rb").read()).decode()}" alt="{esc(cap)}" loading="lazy">')
    return f'<figure class="pic">{"".join(imgs)}{f"<figcaption>{esc(cap)}</figcaption>" if cap else ""}</figure>'


# ----------------------------------------------------------------------------- markdown (a small subset)


def inline(data, s):
    s = esc(s)
    s = re.sub(r"\{\{item ([^}]+)\}\}", lambda m: chip(data, html.unescape(m.group(1)).strip()), s)
    s = re.sub(r"`([^`]+)`", r"<code>\1</code>", s)
    s = re.sub(r"\*\*([^*]+)\*\*", r"<strong>\1</strong>", s)
    s = re.sub(r"(?<![*\w])\*([^*]+)\*(?!\w)", r"<em>\1</em>", s)

    def link(m):
        text, href = m.group(1), html.unescape(m.group(2))
        if href.startswith("#"):
            return f'<a href="{esc(href)}">{text}</a>'
        return f'<a href="{esc(href)}" target="_blank" rel="noopener">{text}</a>'
    s = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", link, s)
    return s


def block_tag(data, tag):
    name, _, arg = tag.partition(" ")
    if name == "recipe":
        return recipes_html(data, arg.split())
    if name == "token-mobs":
        return token_mobs_html(data)
    if name == "homes":
        return homes_html(data)
    if name == "regions":
        return regions_html(data)
    if name == "food-groups":
        return food_groups_html(data)
    if name == "light-twins":
        return light_twins_html(data)
    if name == "img":
        return image_html(arg)
    raise SystemExit(f"unknown tag {{{{{tag}}}}}")


def slugify(s):
    return re.sub(r"[^a-z0-9]+", "-", s.lower()).strip("-")


def md(data, text):
    lines = text.split("\n")
    out, i, heads = [], 0, []
    para = []

    def flush():
        if para:
            out.append("<p>" + inline(data, " ".join(para)) + "</p>")
            para.clear()

    while i < len(lines):
        ln = lines[i]
        st = ln.strip()
        if not st:
            flush(); i += 1; continue
        m = re.fullmatch(r"\{\{(.+)\}\}", st)
        if m and not st.startswith("{{item "):
            flush(); out.append(block_tag(data, m.group(1).strip())); i += 1; continue
        if st.startswith("<"):
            flush()
            buf = []
            while i < len(lines) and lines[i].strip():
                buf.append(lines[i]); i += 1
            out.append("\n".join(buf))
            continue
        m = re.match(r"(#{2,4})\s+(.*)", st)
        if m:
            flush()
            lvl = len(m.group(1))
            hid = slugify(m.group(2))
            if lvl == 2:
                heads.append((hid, m.group(2)))
            out.append(f'<h{lvl} id="h-{hid}">{inline(data, m.group(2))}</h{lvl}>')
            i += 1; continue
        if st.startswith(">"):
            flush()
            buf = []
            while i < len(lines) and lines[i].strip().startswith(">"):
                buf.append(lines[i].strip()[1:].strip()); i += 1
            body = " ".join(buf)
            kind = "note"
            km = re.match(r"\*\*(Tip|Note|Warning|Heads up|Server)\b", body)
            if km:
                kind = {"Heads up": "warning", "Server": "server"}.get(km.group(1), km.group(1).lower())
            out.append(f'<aside class="callout {kind}">{inline(data, body)}</aside>')
            continue
        if st.startswith("|"):
            flush()
            rows = []
            while i < len(lines) and lines[i].strip().startswith("|"):
                rows.append([c.strip() for c in lines[i].strip().strip("|").split("|")]); i += 1
            head, body = rows[0], [r for r in rows[1:] if not all(re.fullmatch(r":?-+:?", c) for c in r)]
            th = "".join(f"<th>{inline(data, c)}</th>" for c in head)
            tb = "".join("<tr>" + "".join(f"<td>{inline(data, c)}</td>" for c in r) + "</tr>" for r in body)
            out.append(f'<div class="tablewrap"><table><thead><tr>{th}</tr></thead><tbody>{tb}</tbody></table></div>')
            continue
        if re.match(r"(-|\d+\.)\s", st):
            flush()
            ordered = bool(re.match(r"\d+\.", st))
            items = []
            while i < len(lines):
                s2 = lines[i].strip()
                mm = re.match(r"(-|\d+\.)\s+(.*)", s2)
                if mm:
                    items.append(mm.group(2))
                elif s2 and items and lines[i].startswith("  "):
                    items[-1] += " " + s2
                else:
                    break
                i += 1
            tag = "ol" if ordered else "ul"
            out.append(f"<{tag}>" + "".join(f"<li>{inline(data, x)}</li>" for x in items) + f"</{tag}>")
            continue
        para.append(st); i += 1
    flush()
    return "\n".join(out), heads


def front(text):
    meta = {}
    if text.startswith("---"):
        _, fm, text = text.split("---", 2)
        for line in fm.strip().splitlines():
            k, _, v = line.partition(":")
            meta[k.strip()] = v.strip()
    return meta, text


def plain(h):
    return re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", " ", h))).strip()


# ----------------------------------------------------------------------------- build


def git_stamp(root):
    try:
        out = subprocess.run(["git", "-c", "safe.directory=*", "-C", root, "log", "-1", "--format=%h|%cs|%s"], capture_output=True, text=True, check=True).stdout.strip()
        h, d, s = out.split("|", 2)
        return {"commit": h, "date": d, "subject": s[:90]}
    except Exception:
        return {"commit": "?", "date": "?", "subject": ""}


def fetch(dest, skip=()):
    os.makedirs(dest, exist_ok=True)
    for name, url in REPOS.items():
        if name in skip:
            continue
        p = os.path.join(dest, name)
        if os.path.isdir(os.path.join(p, ".git")):
            subprocess.run(["git", "-c", "safe.directory=*", "-C", p, "pull", "-q", "--ff-only"], check=True)
        else:
            subprocess.run(["git", "clone", "-q", "--depth", "1", url, p], check=True)



VANILLA_ASSETS = "https://github.com/InventivetalentDev/minecraft-assets"
VANILLA_PATHS = ["assets/minecraft/textures/item", "assets/minecraft/textures/block", "assets/minecraft/textures/entity/chest",
                 "assets/minecraft/textures/entity/equipment", "assets/minecraft/textures/trims", "assets/minecraft/equipment",
                 "assets/minecraft/blockstates", "assets/minecraft/models", "assets/minecraft/items", "data/minecraft/loot_table/blocks", "data/minecraft/tags"]


def minecraft_version(dt):
    for line in open(os.path.join(dt, "gradle.properties"), encoding="utf-8"):
        if line.startswith("minecraft_version="):
            return line.split("=", 1)[1].strip()
    raise SystemExit("no minecraft_version in gradle.properties")


def fetch_vanilla(dest, version):
    """Vanilla textures and models for item icons, from a public mirror of the game's assets (one branch per version)."""
    p = os.path.join(dest, f"vanilla-{version}")
    if not os.path.isdir(os.path.join(p, ".git")):
        subprocess.run(["git", "clone", "-q", "--depth", "1", "--branch", version, "--filter=blob:none", "--sparse", VANILLA_ASSETS, p], check=True)
    subprocess.run(["git", "-c", "safe.directory=*", "-C", p, "sparse-checkout", "set"] + VANILLA_PATHS, check=True)
    return p


def make_dark_assets(dest, dt, vanilla):
    """Runs Dark Torch's own asset generator (as its build does) over the vanilla assets, for the dark blocks' icons."""
    import shutil, tempfile, zipfile
    out = os.path.join(dest, "dark-assets")
    with tempfile.TemporaryDirectory() as tmp:
        with zipfile.ZipFile(os.path.join(tmp, "client.jar"), "w") as z:
            for sub in ("assets", "data"):
                for root, _, files in os.walk(os.path.join(vanilla, sub)):
                    for f in files:
                        full = os.path.join(root, f)
                        z.write(full, os.path.relpath(full, vanilla))
        if os.path.isdir(out):
            shutil.rmtree(out)
        subprocess.run([sys.executable, os.path.join(dt, "tools/dark_assets.py"), out, tmp], check=True)
    return out


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--dominion", default=os.path.join(HERE, ".repos/dominion"))
    # Inside the Dark Torch repo (wiki/ next to docs/), build from that checkout into docs/ for GitHub Pages.
    in_repo = os.path.exists(os.path.join(HERE, "..", "tools", "twins.txt"))
    parent = os.path.abspath(os.path.join(HERE, ".."))
    ap.add_argument("--dark-torch", default=parent if in_repo else os.path.join(HERE, ".repos/dark-torch"))
    ap.add_argument("--wrought", default=os.path.join(HERE, ".repos/wrought"))
    ap.add_argument("--fetch", action="store_true")
    ap.add_argument("--vanilla", help="folder with vanilla assets/ (default: .repos/vanilla-<version>)")
    ap.add_argument("--dark-assets", help="Dark Torch's generated assets (default: .repos/dark-assets)")
    ap.add_argument("--out", default=os.path.join(parent, "docs/index.html") if in_repo else os.path.join(HERE, "dist/index.html"))
    a = ap.parse_args()
    repos = os.path.join(HERE, ".repos")
    if a.fetch:
        fetch(repos, skip=("dark-torch",) if in_repo else ())
    vanilla = a.vanilla or os.path.join(repos, f"vanilla-{minecraft_version(a.dark_torch)}")
    dark_assets = a.dark_assets or os.path.join(repos, "dark-assets")
    if a.fetch and not a.vanilla:
        vanilla = fetch_vanilla(repos, minecraft_version(a.dark_torch))
    if a.fetch and not a.dark_assets:
        dark_assets = make_dark_assets(repos, a.dark_torch, vanilla)
    if not os.path.isdir(vanilla):
        print(f"note: no vanilla assets at {vanilla}; vanilla items show as letters (run with --fetch)")
    data = Data(a.dominion, a.dark_torch, vanilla, dark_assets, a.wrought if os.path.isdir(a.wrought) else None)
    pages = []
    for mod in MODS:
        d = os.path.join(HERE, "pages", mod)
        for fn in sorted(os.listdir(d)):
            if not fn.endswith(".md"):
                continue
            meta, body = front(open(os.path.join(d, fn), encoding="utf-8").read())
            slug = re.sub(r"^\d+-", "", fn[:-3])
            body_html, heads = md(data, body)
            pages.append({"id": f"{mod}-{slug}" if slug != "index" else mod, "mod": mod, "title": meta.get("title", title(slug)),
                          "group": meta.get("group", ""), "summary": meta.get("summary", ""), "html": body_html,
                          "heads": heads, "text": plain(body_html)[:6000]})
    home_meta, home_body = front(open(os.path.join(HERE, "pages/home.md"), encoding="utf-8").read())
    stamps = {"dominion": git_stamp(a.dominion), "dark-torch": git_stamp(a.dark_torch), "wrought": git_stamp(a.wrought)}
    tpl = open(os.path.join(HERE, "template.html"), encoding="utf-8").read()
    site = {"mods": MODS, "pages": [{k: p[k] for k in ("id", "mod", "title", "group", "summary", "heads")} for p in pages],
            "stamps": stamps, "built": datetime.date.today().isoformat()}
    sections = "\n".join(
        f'<article class="page" id="p-{p["id"]}" data-page="{p["id"]}" data-mod="{p["mod"]}" hidden>'
        f'<header class="phead"><p class="eyebrow">{esc(MODS[p["mod"]]["name"])}{" · " + esc(p["group"]) if p["group"] else ""}{'<span class="devpill">Beta</span>' if MODS[p["mod"]].get("dev") else ""}</p>'
        f'<h1>{esc(p["title"])}</h1>{f"<p class=lede>{inline(data, p["summary"])}</p>" if p["summary"] else ""}</header>'
        f'<div class="prose">{p["html"]}</div></article>' for p in pages)
    index = [{"id": p["id"], "t": p["title"], "m": p["mod"], "s": p["summary"], "h": [h[1] for h in p["heads"]], "x": p["text"]} for p in pages]
    home_html, _ = md(data, home_body)
    out = (tpl.replace("{{SITE}}", json.dumps(site).replace("</", "<\\/"))
              .replace("{{INDEX}}", json.dumps(index).replace("</", "<\\/"))
              .replace("{{PAGES}}", sections)
              .replace("{{HOME}}", home_html)
              .replace("{{DOMINION_ICON}}", data.icons.uri("dominion:founding_stone") or "")
              .replace("{{DARKTORCH_ICON}}", data.icons.uri("darktorch:darkness_matter") or "")
              .replace("{{WROUGHT_ICON}}", data.icons.uri("wrought:smithing_hammer") or data.icons.uri("minecraft:anvil") or "")
              .replace("{{STAMP}}", f'Dominion {stamps["dominion"]["commit"]} ({stamps["dominion"]["date"]}) · '
                                    f'Dark Torch {stamps["dark-torch"]["commit"]} ({stamps["dark-torch"]["date"]}) · '
                                    f'Wrought {stamps["wrought"]["commit"]} ({stamps["wrought"]["date"]})'))
    os.makedirs(os.path.dirname(a.out), exist_ok=True)
    with open(a.out, "w", encoding="utf-8") as f:
        f.write(out)
    print(f"wrote {a.out}: {len(pages)} pages, {len(out) // 1024} KB")


if __name__ == "__main__":
    main()
