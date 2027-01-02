#!/usr/bin/env python3
"""
Builds every dark block's client assets and data from its vanilla twin, at build time:
blockstates, block and item models, item definitions, textures, loot tables, recipes and tags.
Nothing from Minecraft is stored in the repository; it is read from the game jars Gradle downloads.

Usage: dark_assets.py <out-dir> <jar-or-dir> [<jar-or-dir> ...]   (directories are searched for the game jars)
       dark_assets.py --preview <png> <out-dir> <jar-or-dir> ...   (also writes a before/after sheet)

Texture modes (tools/twins.txt):
  flame  only the glowing pixels (bright, or saturated fire colours) fall into the void; everything
         else keeps its shape but darkens and cools towards violet.
  void   the whole texture inverts into the void palette: what was brightest becomes blackest.
  abyss  the abyssal tier (written as abyssal_<name>): the flame is a hole of pure black with a thin
         violet rim, and the rest sinks almost to black.
"""
import io, json, math, os, sys, zipfile
from PIL import Image

NS = 'darktorch'
HERE = os.path.dirname(os.path.abspath(__file__))

# Void palette, from black core to violet rim.
RAMP = [
    (0.00, (196, 150, 255)),
    (0.22, (128, 70, 214)),
    (0.45, (70, 28, 128)),
    (0.70, (28, 10, 52)),
    (0.88, (10, 3, 20)),
    (1.00, (4, 1, 8)),
]


class Source:
    """Reads files from a list of jars or directories, first match wins."""
    def __init__(self, paths):
        self.zips, self.dirs = [], []
        for p in paths:
            (self.dirs if os.path.isdir(p) else self.zips).append(p if os.path.isdir(p) else zipfile.ZipFile(p))

    def read(self, name):
        for d in self.dirs:
            f = os.path.join(d, name)
            if os.path.isfile(f):
                with open(f, 'rb') as fh:
                    return fh.read()
        for z in self.zips:
            try:
                return z.read(name)
            except KeyError:
                pass
        return None

    def list(self, prefix):
        """Every file name under a path prefix, across all sources."""
        out = set()
        for d in self.dirs:
            root = os.path.join(d, prefix)
            for dirpath, _, files in os.walk(root):
                for f in files:
                    out.add(os.path.relpath(os.path.join(dirpath, f), d).replace(os.sep, '/'))
        for z in self.zips:
            out.update(n for n in z.namelist() if n.startswith(prefix) and not n.endswith('/'))
        return sorted(out)

    def json(self, name):
        b = self.read(name)
        return None if b is None else json.loads(b)


def norm(ref):
    """'block/x' or 'minecraft:block/x' -> ('minecraft', 'block/x')."""
    if ':' in ref:
        ns, p = ref.split(':', 1)
        return ns, p
    return 'minecraft', ref


def prefix(mode):
    return 'abyssal_' if mode == 'abyss' else 'dark_'


def dark_path(path, mode='flame'):
    """block/torch -> block/dark_torch (or block/abyssal_torch)."""
    head, tail = path.rsplit('/', 1)
    return f'{head}/{prefix(mode)}{tail}'


# ---------- textures ----------

def lum(r, g, b):
    return (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0


def ramp(t):
    t = max(0.0, min(1.0, t))
    for (a, ca), (b, cb) in zip(RAMP, RAMP[1:]):
        if t <= b:
            k = (t - a) / (b - a) if b > a else 0
            return tuple(round(ca[i] + (cb[i] - ca[i]) * k) for i in range(3))
    return RAMP[-1][1]


def glow_weight(r, g, b):
    """How much a pixel reads as emitted light (0..1)."""
    mx, mn = max(r, g, b), min(r, g, b)
    sat = 0 if mx == 0 else (mx - mn) / mx
    l = lum(r, g, b)
    # Hue in degrees.
    if mx == mn:
        hue = 0
    elif mx == r:
        hue = (60 * ((g - b) / (mx - mn))) % 360
    elif mx == g:
        hue = 60 * ((b - r) / (mx - mn)) + 120
    else:
        hue = 60 * ((r - g) / (mx - mn)) + 240
    w = max(0.0, (l - 0.55) / 0.3)
    fiery = (hue <= 60 or hue >= 340) and sat > 0.45 and mx > 170          # torch / fire orange-yellow-red
    soul = 160 <= hue <= 200 and sat > 0.35 and mx > 150                    # soul fire cyan
    if fiery or soul:
        w = max(w, min(1.0, (mx - 150) / 80))
    return min(1.0, w)


def darken(r, g, b):
    """Structure pixels: keep the shading, lose the warmth, sink towards cold violet."""
    l = lum(r, g, b)
    grey = l * 255
    r2, g2, b2 = [c * 0.45 + grey * 0.55 for c in (r, g, b)]
    r2, g2, b2 = r2 * 0.5 + 10, g2 * 0.42 + 4, b2 * 0.55 + 18
    return tuple(max(0, min(255, round(c))) for c in (r2, g2, b2))


def memory(img):
    """The colour a block glowed in, as a dark undertone (its hue at low brightness): what a dark block remembers."""
    px = img.load()
    tr = tg = tb = tw = 0.0
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            wgt = (max(r, g, b) - min(r, g, b)) / 255.0 + 0.02
            tr += r * wgt; tg += g * wgt; tb += b * wgt; tw += wgt
    if tw == 0:
        return (0, 0, 0)
    r, g, b = tr / tw, tg / tw, tb / tw
    # Push the saturation up and the brightness down: a deep, plainly coloured shadow.
    mn = min(r, g, b)
    r, g, b = r - 0.7 * mn, g - 0.7 * mn, b - 0.7 * mn
    k = 84.0 / max(1.0, max(r, g, b))
    return (r * k, g * k, b * k)


def small_flame(name):
    """Sources whose light is a pixel or two across: torches and end rods (a candle's flame is a particle)."""
    return name is not None and any(k in name for k in ('torch', 'end_rod'))


def crying(img, abyssal):
    """Crying obsidian is already black and purple, so its dark twin turns it inside out: pale violet stone, black tears."""
    px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            tear = b > 110 and b > g * 1.6
            l = lum(r, g, b)
            if abyssal:
                px[x, y] = ((150, 80, 240) if tear and l > 0.3 else (0, 0, 0) if tear else (round(6 + 40 * l), round(3 + 16 * l), round(10 + 60 * l))) + (a,)
            else:
                px[x, y] = ((6, 2, 12) if tear else (round(74 + 260 * l), round(52 + 200 * l), round(118 + 330 * l))) + (a,)
    return img


def transform(img, mode, name=None):
    img = img.convert('RGBA')
    px = img.load()
    w, h = img.size
    if name is not None and name.endswith('crying_obsidian'):
        return crying(img, mode == 'abyss')
    if mode == 'abyss':
        return abyss(img)
    if mode == 'void':
        mem = memory(img)
    if mode == 'void':
        ls = [lum(*px[x, y][:3]) for y in range(h) for x in range(w) if px[x, y][3] > 0]
        lo, hi = (min(ls), max(ls)) if ls else (0, 1)
        span = max(0.05, hi - lo)
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            if mode == 'void':
                t = (lum(r, g, b) - lo) / span
                v = ramp(0.15 + 0.85 * t)
                # The black body keeps an undertone of the colour it used to glow; the violet veins stay violet.
                k = max(0.0, min(1.0, (t - 0.35) / 0.35))
                px[x, y] = tuple(min(255, round(v[i] * (1 - 0.5 * k) + mem[i] * k * (0.55 + 0.45 * (1 - t)))) for i in range(3)) + (a,)
            else:
                k = glow_weight(r, g, b)
                d = darken(r, g, b)
                # Fire edges (orange, mid brightness) become the violet rim; the white-hot core, black.
                t = min(1.0, max(0.0, (lum(r, g, b) - 0.45) / 0.45)) ** 1.6
                # A flame a pixel or two across has no room for a black core: it burns solid violet instead.
                v = ramp(0.04 + 0.30 * t) if small_flame(name) else ramp(0.12 + 0.88 * t)
                px[x, y] = tuple(round(d[i] * (1 - k) + v[i] * k) for i in range(3)) + (a,)
    return img


def abyss(img):
    """Flame pixels become a black hole; only those bordering the rest of the texture keep a violet rim."""
    px = img.load()
    w, h = img.size
    glow = [[px[x, y][3] > 0 and glow_weight(*px[x, y][:3]) > 0.35 for y in range(h)] for x in range(w)]
    opaque = sum(1 for x in range(w) for y in range(h) if px[x, y][3] > 0)
    if opaque and sum(sum(col) for col in glow) > 0.6 * opaque:
        # A block that glows all over (froglight, pumpkin rind) has no edge to burn: keep its void
        # pattern, sunk most of the way to black.
        mem = memory(img)
        out = transform(img, 'void')
        po = out.load()
        for y in range(h):
            for x in range(w):
                r, g, b, a = po[x, y]
                if b > 84 and b > g * 1.6:
                    po[x, y] = (round(r * 0.85), round(g * 0.85), round(b * 0.85), a)
                else:
                    # True black, with the faintest trace of what it was.
                    po[x, y] = (round(mem[0] * 0.14), round(mem[1] * 0.14), round(mem[2] * 0.14), a)
        return out
    out = img.copy()
    po = out.load()
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if a == 0:
                continue
            if glow[x][y]:
                edge = any(0 <= x + dx < w and 0 <= y + dy < h and px[x + dx, y + dy][3] > 0 and not glow[x + dx][y + dy]
                           for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                po[x, y] = ((150, 80, 240) if edge else (0, 0, 0)) + (a,)
            else:
                d = darken(r, g, b)
                po[x, y] = tuple(round(c * 0.38) for c in d) + (a,)
    return out


def glow_mask(img, before=None):
    """
    The violet rim pixels of a dark texture, everything else transparent; None if there are none.
    With the vanilla texture given (flame mode), only pixels that glowed there count, so a jack o'lantern's
    face glows but its rind doesn't.
    """
    out = Image.new('RGBA', img.size, (0, 0, 0, 0))
    po, pi = out.load(), img.load()
    near_hot = None
    if before is not None:
        # Only fire next to a white-hot core counts: a candle wick's halo, a jack o'lantern's carved face,
        # but not a pumpkin's orange rind.
        pb = before.load()
        w, h = before.size
        hot = {(x, y) for y in range(h) for x in range(w)
               if pb[x, y][3] > 0 and lum(*pb[x, y][:3]) > 0.75 and glow_weight(*pb[x, y][:3]) > 0.3}
        near_hot = {(x + dx, y + dy) for x, y in hot for dx in (-1, 0, 1) for dy in (-1, 0, 1)}
        near_hot = {(x, y) for x, y in near_hot if 0 <= x < w and 0 <= y < h and glow_weight(*pb[x, y][:3]) >= 0.3}
    any_px = False
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = pi[x, y]
            if near_hot is not None and (x, y) not in near_hot:
                continue
            if a > 0 and b >= 110 and b > g * 1.8 and r > g:
                po[x, y] = (r, g, b, 255)
                any_px = True
    return out if any_px else None


# ---------- models ----------

class Builder:
    def __init__(self, src, out):
        self.src, self.out = src, out
        self.textures = {}   # ('block/torch', mode) -> True
        self.models = set()
        self.rendered = {}   # (path, mode) -> transformed image
        self.glows = set()   # (path, mode) with a glow overlay
        self.written = []

    def write(self, rel, data):
        f = os.path.join(self.out, rel)
        os.makedirs(os.path.dirname(f), exist_ok=True)
        mode = 'wb' if isinstance(data, bytes) else 'w'
        with open(f, mode) as fh:
            if isinstance(data, (dict, list)):
                json.dump(data, fh, indent=2)
            else:
                fh.write(data)
        self.written.append(rel)

    def model_json(self, path):
        return self.src.json(f'assets/minecraft/models/{path}.json')

    def inherited_textures(self, parent):
        """Concrete texture variables a model's vanilla parent chain defines."""
        out = {}
        while parent:
            ns, p = norm(parent)
            if ns != 'minecraft':
                break
            m = self.model_json(p)
            if m is None:
                break
            for k, v in m.get('textures', {}).items():
                out.setdefault(k, v)
            parent = m.get('parent')
        return out

    def tex(self, ref, mode):
        if ref.startswith('#'):
            return ref
        ns, p = norm(ref)
        if ns != 'minecraft':
            return ref
        self.textures[(p, mode)] = True
        return f'{NS}:{dark_path(p, mode)}'

    def model(self, ref, mode):
        """Copies a vanilla model as dark_<name>, pointing it at dark textures. Returns the new ref."""
        ns, p = norm(ref)
        if ns != 'minecraft':
            return ref
        new = f'{NS}:{dark_path(p, mode)}'
        if (p, prefix(mode)) in self.models:
            return new
        m = self.model_json(p)
        if m is None:
            raise SystemExit(f'missing vanilla model {p}')
        self.models.add((p, prefix(mode)))
        m = json.loads(json.dumps(m))
        textures = dict(m.get('textures', {}))
        for k, v in self.inherited_textures(m.get('parent')).items():
            textures.setdefault(k, v)
        if textures:
            m['textures'] = {k: self.tex(v, mode) for k, v in textures.items()}
        if 'elements' in m:
            for el in m['elements']:
                for face in el.get('faces', {}).values():
                    if 'texture' in face:
                        face['texture'] = self.tex(face['texture'], mode)
        if textures:
            self.add_glow(m, textures, mode)
        self.write(f'assets/{NS}/models/{dark_path(p, mode)}.json', m)
        return new

    def render(self, p, mode):
        if (p, mode) not in self.rendered:
            raw = self.src.read(f'assets/minecraft/textures/{p}.png')
            if raw is None:
                raise SystemExit(f'missing vanilla texture {p}')
            self.rendered[(p, mode)] = (Image.open(io.BytesIO(raw)).convert('RGBA'), transform(Image.open(io.BytesIO(raw)), mode, p))
        return self.rendered[(p, mode)]

    def glow(self, p, mode):
        before, after = self.render(p, mode)
        return glow_mask(after, before if mode == 'flame' else None)

    def parent_elements(self, parent):
        while parent:
            ns, p = norm(parent)
            if ns != 'minecraft':
                return None
            m = self.model_json(p)
            if m is None:
                return None
            if 'elements' in m:
                return m['elements']
            parent = m.get('parent')
        return None

    def add_glow(self, m, vanilla_textures, mode):
        """
        Adds a lightless glow: each face whose dark texture has violet rim pixels gets a coplanar copy
        showing only those pixels at full brightness (vanilla's eyeblossom trick), so the rim burns in
        the dark without lighting anything around it.
        """
        if mode == 'abyss':
            return   # abyssal blocks are emissive as a whole
        elements = m.get('elements') or self.parent_elements(m.get('parent'))
        if not elements:
            return
        def concrete(ref):
            seen = 0
            while ref.startswith('#') and seen < 8:
                ref = vanilla_textures.get(ref[1:], ref)
                seen += 1
            if ref.startswith('#'):
                return None
            ns, p = norm(ref)
            return p if ns == 'minecraft' else None
        out = json.loads(json.dumps(elements))
        glowing = []
        for el in out:
            faces = {}
            for side, face in el.get('faces', {}).items():
                ref = face.get('texture', '')
                var = ref[1:] if ref.startswith('#') else None
                p = concrete(ref)
                if var is None or p is None or self.glow(p, mode) is None:
                    continue
                self.glows.add((p, mode))
                m['textures'][f'glow_{var}'] = f'{NS}:{dark_path(p, mode)}_glow'
                f2 = dict(face, texture=f'#glow_{var}')
                f2.pop('tintindex', None)
                faces[side] = f2
            if faces:
                g = {k: v for k, v in el.items() if k != 'faces'}
                g.update({'faces': faces, 'light_emission': 15, 'shade': False})
                glowing.append(g)
        if glowing:
            m['elements'] = out + glowing

    def rewrite_models(self, node, mode):
        if isinstance(node, dict):
            return {k: (self.model(v, mode) if k == 'model' and isinstance(v, str) else self.rewrite_models(v, mode)) for k, v in node.items()}
        if isinstance(node, list):
            return [self.rewrite_models(v, mode) for v in node]
        return node

    def blockstate(self, dark, vanilla, mode):
        bs = self.src.json(f'assets/minecraft/blockstates/{vanilla}.json')
        if bs is None:
            raise SystemExit(f'missing vanilla blockstate {vanilla}')
        self.write(f'assets/{NS}/blockstates/{dark}.json', self.rewrite_models(bs, mode))

    def item(self, dark, vanilla, mode):
        it = self.src.json(f'assets/minecraft/items/{vanilla}.json')
        if it is None:
            raise SystemExit(f'missing vanilla item definition {vanilla}')
        self.write(f'assets/{NS}/items/{dark}.json', self.rewrite_models(it, mode))

    def emit_textures(self, preview=None):
        pairs = []
        for p, mode in sorted(self.textures):
            raw = self.src.read(f'assets/minecraft/textures/{p}.png')
            if raw is None:
                raise SystemExit(f'missing vanilla texture {p}')
            before, after = self.render(p, mode)
            meta = self.src.read(f'assets/minecraft/textures/{p}.png.mcmeta')
            outs = [('', after)]
            if (p, mode) in self.glows:
                outs.append(('_glow', self.glow(p, mode)))
            for suffix, img in outs:
                buf = io.BytesIO()
                img.save(buf, 'PNG')
                self.write(f'assets/{NS}/textures/{dark_path(p, mode)}{suffix}.png', buf.getvalue())
                if meta is not None:
                    self.write(f'assets/{NS}/textures/{dark_path(p, mode)}{suffix}.png.mcmeta', meta)
            pairs.append((p, before, after))
            if (p, mode) in self.glows:
                pairs.append((p + ' glow', before, self.glow(p, mode)))
        # The mod list's icon: the dark torch itself, scaled up without smoothing.
        if ('block/torch', 'flame') in self.rendered:
            torch = self.rendered[('block/torch', 'flame')][1].crop((0, 0, 16, 16))
            # Square round the torch's own pixels, a pixel of margin, so the stick fills the icon.
            x0, y0, x1, y1 = torch.getbbox()
            side = max(x1 - x0, y1 - y0) + 2
            cx, cy = (x0 + x1) // 2, (y0 + y1) // 2
            square = Image.new('RGBA', (side, side), (0, 0, 0, 0))
            square.alpha_composite(torch, (side // 2 - cx, side // 2 - cy))
            logo = square.resize((side * 12, side * 12), Image.NEAREST)
            buf = io.BytesIO()
            logo.save(buf, 'PNG')
            self.write(f'{NS}_logo.png', buf.getvalue())
            # The mod list row shows a separate 32x32 icon: the same square, scaled by a whole number and centred.
            # On a pale tile (the mod list is dark, and so is the torch), with the light drunk away round its flame.
            k = max(1, 32 // side)
            icon = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
            ip = icon.load()
            fx, fy = 16, (32 - side * k) // 2 + (side // 2 - cy + y0) * k + k
            for y in range(32):
                for x in range(32):
                    if x in (0, 31) or y in (0, 31):
                        ip[x, y] = (40, 18, 70, 255)
                        continue
                    d = math.hypot(x - fx, y - fy)
                    t = max(0.0, min(1.0, (d - 3) / 12))
                    ip[x, y] = (round(30 + 200 * t), round(14 + 190 * t), round(52 + 150 * t), 255)
            big = square.resize((side * k, side * k), Image.NEAREST)
            icon.alpha_composite(big, ((32 - big.width) // 2, (32 - big.height) // 2))
            buf = io.BytesIO()
            icon.save(buf, 'PNG')
            self.write(f'{NS}_icon.png', buf.getvalue())
        else:
            raise SystemExit('dark torch texture missing: no mod icon')
        if preview:
            sheet(pairs, preview)


def sheet(pairs, path):
    """Before/after contact sheet, 8x, first animation frame only."""
    S, cols = 8, 4
    cell_w, cell_h = 16 * S * 2 + 24, 16 * S + 16
    rows = math.ceil(len(pairs) / cols)
    out = Image.new('RGBA', (cols * cell_w, rows * cell_h), (90, 90, 90, 255))
    for i, (name, b, a) in enumerate(pairs):
        x0, y0 = (i % cols) * cell_w, (i // cols) * cell_h
        for j, im in enumerate((b, a)):
            frame = im.crop((0, 0, im.width, min(im.height, im.width)))
            frame = frame.resize((16 * S, 16 * S), Image.NEAREST)
            out.alpha_composite(frame, (x0 + 8 + j * (16 * S + 8), y0 + 8))
    out.save(path)


# ---------- data ----------

def loot_self(item):
    # 26.3 loot format: a single "condition" object with a "type" (the old "conditions" list is ignored).
    return {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": f"{NS}:{item}"}],
                                                 "condition": {"type": "minecraft:survives_explosion"}}],
            "random_sequence": f"{NS}:blocks/{item}"}


def unlock(recipe, item):
    return {"parent": "minecraft:recipes/root",
            "criteria": {"has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": item}]}},
                         "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipes": recipe}}},
            "requirements": [["has_the_recipe", "has_item"]],
            "rewards": {"recipes": [recipe]}}


def read_twins():
    rows = []
    with open(os.path.join(HERE, 'twins.txt')) as fh:
        for line in fh:
            line = line.split('#', 1)[0].split()
            if line:
                rows.append(dict(dark=line[0], vanilla=line[1], mode=line[2], item=line[3] == 'item', loot=line[4]))
    return rows


NEEDED = ('assets/minecraft/blockstates/torch.json', 'data/minecraft/loot_table/blocks/candle.json')


def find_inputs(roots):
    """Directories are searched for the game jars that hold Minecraft's assets and data; jars are used as given."""
    found = []
    for root in roots:
        if root.endswith('.jar') or os.path.isfile(os.path.join(root, NEEDED[0])):
            found.append(root)
            continue
        for dirpath, _, files in os.walk(root):
            for f in files:
                full = os.path.join(dirpath, f)
                if not f.endswith('.jar') or os.path.getsize(full) < 2_000_000:
                    continue
                try:
                    names = set(zipfile.ZipFile(full).namelist())
                except zipfile.BadZipFile:
                    continue
                if any(n in names for n in NEEDED):
                    found.append(full)
    return found


def main(argv):
    preview = None
    if argv and argv[0] == '--preview':
        preview, argv = argv[1], argv[2:]
    out, inputs = argv[0], find_inputs(argv[1:])
    print('dark_assets: reading ' + ', '.join(inputs))
    src = Source(inputs)
    b = Builder(src, out)
    twins = read_twins()
    tags = {}
    for t in twins:
        d, v, mode = t['dark'], t['vanilla'], t['mode']
        b.blockstate(d, v, mode)
        if t['item']:
            b.item(d, v, mode)
            # Dark: darkness matter + the light. Abyssal: two more darkness matter + the dark one.
            ingredients = ([f"{NS}:darkness_matter", f"minecraft:{v}"] if mode != 'abyss'
                           else [f"{NS}:darkness_matter", f"{NS}:darkness_matter", f"{NS}:dark_{v}"])
            b.write(f'data/{NS}/recipe/{d}.json', {"type": "minecraft:crafting_shapeless", "category": "building",
                                                  "ingredients": ingredients, "result": {"id": f"{NS}:{d}"}})
            # Unlocks it in the recipe book once you hold darkness matter.
            b.write(f'data/{NS}/advancement/recipes/{d}.json', unlock(f"{NS}:{d}", f"{NS}:darkness_matter"))
        loot = t['loot']
        if loot == 'self':
            b.write(f'data/{NS}/loot_table/blocks/{d}.json', loot_self(d))
        elif loot.startswith('standing:'):
            b.write(f'data/{NS}/loot_table/blocks/{d}.json', loot_self(loot.split(':', 1)[1]))
        elif loot == 'copy':
            raw = src.read(f'data/minecraft/loot_table/blocks/{v}.json')
            if raw is None:
                raise SystemExit(f'missing vanilla loot table {v}')
            text = raw.decode().replace(f'"minecraft:{v}"', f'"{NS}:{d}"').replace(f'"minecraft:blocks/{v}"', f'"{NS}:blocks/{d}"')
            b.write(f'data/{NS}/loot_table/blocks/{d}.json', text)
        # Same mining tool and same behaviour tags as the twin (campfires, candles...).
        for tag in ('mineable/pickaxe', 'mineable/axe', 'mineable/shovel', 'mineable/hoe', 'campfires', 'candles', 'wall_post_override', 'washed_away_by_fluids'):
            tj = src.json(f'data/minecraft/tags/block/{tag}.json')
            if tj and f'minecraft:{v}' in tj.get('values', []) or (tj and v in tj.get('values', [])):
                tags.setdefault(tag, []).append(f'{NS}:{d}')
    # Hand-made blocks that share these generated tags (a static file of the same name would clash).
    for tag in ('mineable/pickaxe', 'needs_diamond_tool'):
        tags.setdefault(tag, []).append(f'{NS}:book_of_raziel')
    tags.setdefault('mineable/pickaxe', []).append(f'{NS}:angelic_interface_part')
    tags.setdefault('mineable/pickaxe', []).append(f'{NS}:essence_condenser')
    # The relics' own blocks (tools/abyss_assets.py makes their models).
    for relic_block in ('kept_heart', 'salt_stone', 'brief_salt_stone'):
        tags.setdefault('mineable/pickaxe', []).append(f'{NS}:{relic_block}')
    # The pot (darktorch.alchemy), which looks and breaks as a cauldron does.
    tags.setdefault('mineable/pickaxe', []).append(f'{NS}:pot')
    tags.setdefault('mineable/shovel', []).append(f'{NS}:blasphemous_soil')
    # The Abyss's blocks, listed by tools/abyss_assets.py.
    for tool in ('pickaxe', 'shovel', 'axe'):
        tags.setdefault(f'mineable/{tool}', []).append(f'#{NS}:abyss/mineable_{tool}')
    # Fluids can flow into (and wash away) the liquids and fires too. Without this a flowing liquid can't see
    # past its own blocks while looking for the nearest drop, and spreads every way at once, across hillsides.
    for washed in ('dark_water', 'dark_lava', 'brightwater', 'dark_fire', 'abyssal_fire'):
        if f'{NS}:{washed}' not in tags.setdefault('washed_away_by_fluids', []):
            tags['washed_away_by_fluids'].append(f'{NS}:{washed}')
    for tag, values in tags.items():
        b.write(f'data/minecraft/tags/block/{tag}.json', {"replace": False, "values": values})
    import dark_armor
    armor_shown = dark_armor.build(b, src)
    import abyss_mobs
    abyss_mobs.build(b, src)
    import kin_skins
    kin_skins.build(b, src)
    if preview:
        sheet(armor_shown, preview.replace('.png', '-armor.png'))
    b.emit_textures(preview)
    print(f'dark_assets: {len(twins)} twins, {len(b.models)} models, {len(b.textures)} textures, {len(b.written)} files')


if __name__ == '__main__':
    main(sys.argv[1:])
