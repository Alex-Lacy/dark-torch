"""
Dark and abyssal looks for the vanilla armor sets, made from the vanilla textures at build time
(called from dark_assets.py; nothing from Minecraft is stored in the repository).

  dark     the armor keeps its shape and shading but sinks to a cold violet-grey.
  abyssal  near black in the metal's own undertone, its glints lit in a colour that remembers the metal
           (silver iron, amber gold, cyan diamond, verdigris copper); netherite gets thin cracks of violet fire.
           Leather keeps the violet-rimmed void look.

Writes, for each material and tier, an equipment asset (darktorch:dark_iron, ...) with its worn textures,
and an item definition for each piece's dark and abyssal icon (darktorch:dark_iron_helmet, trims and all),
which a darkened stack names in its item_model component. Vanilla's own definitions are left alone.
"""
import io, random, zlib
from PIL import Image

NS = 'darktorch'
# equipment asset -> item prefix, pieces
MATERIALS = [
    ('leather', 'leather', ('helmet', 'chestplate', 'leggings', 'boots')),
    ('chainmail', 'chainmail', ('helmet', 'chestplate', 'leggings', 'boots')),
    ('iron', 'iron', ('helmet', 'chestplate', 'leggings', 'boots')),
    ('gold', 'golden', ('helmet', 'chestplate', 'leggings', 'boots')),
    ('diamond', 'diamond', ('helmet', 'chestplate', 'leggings', 'boots')),
    ('netherite', 'netherite', ('helmet', 'chestplate', 'leggings', 'boots')),
    ('copper', 'copper', ('helmet', 'chestplate', 'leggings', 'boots')),
    ('turtle_scute', 'turtle', ('helmet',)),
]
TIERS = (('dark_', 1), ('abyssal_', 2))
WORN_LAYERS = ('humanoid', 'humanoid_baby', 'humanoid_leggings')


def lum(r, g, b):
    return (0.2126 * r + 0.7152 * g + 0.0722 * b) / 255.0


def dark_px(r, g, b):
    """Shading kept, warmth gone, sunk towards cold violet."""
    grey = lum(r, g, b) * 255
    r2, g2, b2 = [c * 0.35 + grey * 0.65 for c in (r, g, b)]
    return tuple(max(0, min(255, round(c))) for c in (r2 * 0.5 + 12, g2 * 0.4 + 5, b2 * 0.58 + 22))


# What each material's highlights keep in the dark tier: its own colour, dimmed (leather keeps none).
DARK_GLINT = {'iron': (176, 172, 196), 'gold': (206, 160, 70), 'diamond': (84, 190, 208), 'netherite': (120, 84, 110),
              'chainmail': (150, 140, 178), 'copper': (196, 112, 78), 'turtle_scute': (96, 176, 110)}


def dark(img, seed, mat=None):
    """Sunk to cold violet-grey, but the brightest parts keep the material's colour, so iron, gold and diamond still differ."""
    img = img.convert('RGBA')
    px = img.load()
    glint = DARK_GLINT.get(mat)
    ls = sorted(lum(*px[x, y][:3]) for y in range(img.height) for x in range(img.width) if px[x, y][3])
    lo = ls[int(len(ls) * 0.45)] if ls else 0
    hi = ls[int(len(ls) * 0.97)] if ls else 1
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a:
                d = dark_px(r, g, b)
                if glint:
                    k = max(0.0, min(1.0, (lum(r, g, b) - lo) / max(0.05, hi - lo))) * 0.72
                    d = tuple(round(d[i] * (1 - k) + glint[i] * (0.45 + 0.4 * k) * k) for i in range(3))
                px[x, y] = d + (a,)
    return img


def edge(px, w, h, x, y):
    return any(not (0 <= x + dx < w and 0 <= y + dy < h) or px[x + dx, y + dy][3] == 0
               for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))


def local(px, w, h, x, y):
    """Mean brightness of the opaque pixels round (x, y)."""
    ls = [lum(*px[x + dx, y + dy][:3]) for dx in (-1, 0, 1) for dy in (-1, 0, 1)
          if (dx or dy) and 0 <= x + dx < w and 0 <= y + dy < h and px[x + dx, y + dy][3]]
    return sum(ls) / len(ls) if ls else 0


def abyssal(img, seed, veins=False, icon=False):
    img = img.convert('RGBA')
    src = img.copy()
    sp, px = src.load(), img.load()
    w, h = img.size
    ls = sorted(lum(*sp[x, y][:3]) for y in range(h) for x in range(w) if sp[x, y][3])
    if not ls:
        return img
    hi = ls[int(len(ls) * 0.7)]
    rim = (112, 56, 190) if icon else (80, 36, 142)
    for y in range(h):
        for x in range(w):
            r, g, b, a = sp[x, y]
            if not a:
                continue
            l = lum(r, g, b)
            if edge(sp, w, h, x, y):
                px[x, y] = rim + (a,)
            elif l >= hi and l > 0.25 and l > local(sp, w, h, x, y) + 0.04:
                # The armor's own highlights burn violet, brighter the brighter they were.
                k = min(1.0, (l - hi) / max(0.05, 1 - hi))
                px[x, y] = (round(84 + 44 * k), round(40 + 36 * k), round(150 + 46 * k), a)
            else:
                d = dark_px(r, g, b)
                px[x, y] = tuple(round(c * 0.38) for c in d) + (a,)
    if veins:
        # Cracks of violet fire running through the plates.
        rnd = random.Random(seed)
        opaque = [(x, y) for y in range(h) for x in range(w) if sp[x, y][3] and not edge(sp, w, h, x, y)]
        for _ in range(3 if icon else 14):
            if not opaque:
                break
            x, y = rnd.choice(opaque)
            dx, dy = rnd.choice(((1, 0), (-1, 0), (0, 1), (0, -1)))
            for _ in range(rnd.randint(3, 5) if icon else rnd.randint(5, 12)):
                if not (0 <= x < w and 0 <= y < h) or not sp[x, y][3]:
                    break
                px[x, y] = (236, 150, 255, 255)
                if rnd.random() < 0.4:
                    dx, dy = rnd.choice(((dx, dy), (dy, dx), (-dy, -dx)))
                x, y = x + dx, y + dy
    return img


# Abyssal metals: each sinks to black in its own undertone, and only its brightest glints keep a colour
# that remembers the metal (base dark, base light, accent glint, accent edge-light).
METALS = {
    'iron':         ((6, 6, 10), (58, 56, 72), (214, 208, 240)),
    'gold':         ((10, 6, 2), (70, 48, 16), (255, 196, 72)),
    'diamond':      ((2, 6, 14), (20, 58, 84), (96, 232, 255)),
    'netherite':    ((8, 2, 4), (52, 24, 40), (196, 92, 255)),
    'chainmail':    ((5, 5, 8), (44, 40, 58), (168, 150, 220)),
    'copper':       ((6, 4, 3), (56, 34, 24), (88, 214, 176)),
    'turtle_scute': ((2, 8, 4), (24, 60, 34), (110, 236, 140)),
}


def abyssal_metal(img, mat, seed, icon):
    """Black in the metal's undertone, its shading kept; local glints lit in the metal's accent."""
    base0, base1, glint = METALS[mat]
    img = img.convert('RGBA')
    src = img.copy()
    sp, px = src.load(), img.load()
    w, h = img.size
    ls = sorted(lum(*sp[x, y][:3]) for y in range(h) for x in range(w) if sp[x, y][3])
    if not ls:
        return img
    lo, hi = ls[int(len(ls) * 0.05)], ls[int(len(ls) * 0.95)]
    top = ls[int(len(ls) * 0.8)]
    span = max(0.05, hi - lo)
    for y in range(h):
        for x in range(w):
            r, g, b, a = sp[x, y]
            if not a:
                continue
            l = lum(r, g, b)
            t = max(0.0, min(1.0, (l - lo) / span))
            col = [base0[i] + (base1[i] - base0[i]) * t for i in range(3)]
            if l >= top and l > local(sp, w, h, x, y) + 0.05:
                k = 0.55 + 0.45 * min(1.0, (l - top) / max(0.05, 1 - top))
                col = [col[i] + (glint[i] - col[i]) * k for i in range(3)]
            px[x, y] = tuple(max(0, min(255, round(c))) for c in col) + (a,)
    if mat == 'netherite':
        # A few thin cracks of violet fire.
        rnd = random.Random(seed)
        opaque = [(x, y) for y in range(h) for x in range(w) if sp[x, y][3] and not edge(sp, w, h, x, y)]
        for _ in range(1 if icon else 5):
            if not opaque:
                break
            x, y = rnd.choice(opaque)
            dx, dy = rnd.choice(((1, 0), (-1, 0), (0, 1), (0, -1)))
            for _ in range(rnd.randint(2, 4) if icon else rnd.randint(3, 6)):
                if not (0 <= x < w and 0 <= y < h) or not sp[x, y][3] or edge(sp, w, h, x, y):
                    break
                px[x, y] = (150, 70, 230, 255)
                if rnd.random() < 0.4:
                    dx, dy = rnd.choice(((dx, dy), (dy, dx), (-dy, -dx)))
                x, y = x + dx, y + dy
    return img


def look(img, tier, seed, mat, icon):
    if tier == 'dark_':
        return dark(img, seed, mat)
    if mat in METALS:
        return abyssal_metal(img, mat, seed, icon)
    return abyssal(img, seed, icon=icon)


def png(img):
    buf = io.BytesIO()
    img.save(buf, 'PNG')
    return buf.getvalue()


def strip(ref):
    return ref.split(':', 1)[1] if ':' in ref else ref


def build(b, src, preview=None):
    """b: dark_assets Builder (for write), src: its Source."""
    shown = []
    for mat, prefix, pieces in MATERIALS:
        eq = src.json(f'assets/minecraft/equipment/{mat}.json')
        if eq is None:
            raise SystemExit(f'missing vanilla equipment {mat}')
        for tier, _ in TIERS:
            out = {'layers': {}}
            for layer, entries in eq['layers'].items():
                if layer not in WORN_LAYERS:
                    continue
                new = []
                for entry in entries:
                    tex = strip(entry['texture'])
                    raw = src.read(f'assets/minecraft/textures/entity/equipment/{layer}/{tex}.png')
                    if raw is None:
                        raise SystemExit(f'missing vanilla armor texture {layer}/{tex}')
                    img = look(Image.open(io.BytesIO(raw)), tier, zlib.crc32(f'{mat}/{layer}/{tex}'.encode()), mat, False)
                    b.write(f'assets/{NS}/textures/entity/equipment/{layer}/{tier}{tex}.png', png(img))
                    if layer == 'humanoid' and tex == mat:
                        shown.append((f'{tier}{mat} worn', Image.open(io.BytesIO(raw)).convert('RGBA'), img))
                    e = dict(entry)
                    e['texture'] = f'{NS}:{tier}{tex}'
                    new.append(e)
                out['layers'][layer] = new
            if 'trim_overrides' in eq:
                out['trim_overrides'] = eq['trim_overrides']
            b.write(f'assets/{NS}/equipment/{tier}{mat}.json', out)
        for piece in pieces:
            item = f'{prefix}_{piece}'
            definition = src.json(f'assets/minecraft/items/{item}.json')
            if definition is None:
                raise SystemExit(f'missing vanilla item definition {item}')
            for tier, value in TIERS:
                model = rewrite(b, src, definition['model'], tier, mat, shown)
                # Darkened stacks point their item_model component straight at this definition, so the icon
                # doesn't depend on the component select below winning over every other pack's copy of the
                # vanilla definition.
                b.write(f'assets/{NS}/items/{tier}{item}.json', {'model': model})
                check_models(b, model)
    tags(b, src)
    return shown


def tags(b, src):
    """Puts each dark and abyssal piece in every vanilla item tag its vanilla piece is listed in directly
    (head_armor and the like, which trims and enchantments go by; piglin_loved, freeze_immune_wearables, ...)."""
    pieces = {f'minecraft:{prefix}_{piece}': f'{prefix}_{piece}' for mat, prefix, ps in MATERIALS for piece in ps}
    found = {}
    for name in src.list('data/minecraft/tags/item/'):
        if not name.endswith('.json'):
            continue
        tag = src.json(name)
        for v in tag.get('values', []):
            v = v if isinstance(v, str) else v.get('id', '')
            if v in pieces:
                found.setdefault(name[len('data/minecraft/tags/item/'):-5], []).extend(
                    f'{NS}:{tier}{pieces[v]}' for tier, _ in TIERS)
    # Leather is dyed by a recipe per piece; the dark and abyssal pieces get theirs.
    for vanilla_id, item in pieces.items():
        dyed = src.json(f'data/minecraft/recipe/{item}_dyed.json')
        if dyed is None:
            continue
        for tier, _ in TIERS:
            r = dict(dyed)
            r['target'] = f'{NS}:{tier}{item}'
            r['result'] = dict(dyed['result'], id=f'{NS}:{tier}{item}')
            b.write(f'data/{NS}/recipe/{tier}{item}_dyed.json', r)
    if 'head_armor' not in found:
        raise SystemExit('no vanilla item tags found for the armor pieces')
    for tag, values in sorted(found.items()):
        b.write(f'data/minecraft/tags/item/{tag}.json', {'replace': False, 'values': values})


def check_models(b, node):
    """Stops the build if an item definition points at a model that wasn't written (a missing-texture icon in game)."""
    if isinstance(node, list):
        for n in node:
            check_models(b, n)
    elif isinstance(node, dict):
        if node.get('type') == 'minecraft:model' and node['model'].startswith(NS + ':'):
            rel = f"assets/{NS}/models/{node['model'].split(':', 1)[1]}.json"
            if rel not in b.written:
                raise SystemExit(f'item definition points at {node["model"]}, which was never written')
        for v in node.values():
            check_models(b, v)


def rewrite(b, src, node, tier, mat, shown, done=set()):
    """A copy of an item model tree pointing at dark models; writes those models and their textures."""
    if isinstance(node, list):
        return [rewrite(b, src, n, tier, mat, shown) for n in node]
    if not isinstance(node, dict):
        return node
    out = {k: rewrite(b, src, v, tier, mat, shown) for k, v in node.items()}
    if node.get('type') == 'minecraft:model':
        path = strip(node['model'])               # item/netherite_chestplate_quartz_trim
        head, tail = path.rsplit('/', 1)
        out['model'] = f'{NS}:{head}/{tier}{tail}'
        # Models and textures share names (item/iron_helmet is both), so they're remembered apart.
        if ('model', path, tier) not in done:
            done.add(('model', path, tier))
            m = src.json(f'assets/minecraft/models/{path}.json')
            if m is None:
                raise SystemExit(f'missing vanilla model {path}')
            m = dict(m)
            textures = dict(m.get('textures', {}))
            for key, ref in textures.items():
                tex = strip(ref)
                if not tex.startswith('item/') or tex.startswith('trims/'):
                    continue   # trims keep their own colours
                th, tt = tex.rsplit('/', 1)
                textures[key] = f'{NS}:{th}/{tier}{tt}'
                if ('texture', tex, tier) not in done:
                    done.add(('texture', tex, tier))
                    raw = src.read(f'assets/minecraft/textures/{tex}.png')
                    if raw is None:
                        raise SystemExit(f'missing vanilla texture {tex}')
                    before = Image.open(io.BytesIO(raw)).convert('RGBA')
                    img = look(before, tier, zlib.crc32(f'{tex}/{tier}'.encode()), mat, True)
                    b.write(f'assets/{NS}/textures/{th}/{tier}{tt}.png', png(img))
                    shown.append((f'{tier}{tt}', before, img))
            m['textures'] = textures
            if 'parent' in m and not ':' in m['parent']:
                m['parent'] = 'minecraft:' + m['parent']
            b.write(f'assets/{NS}/models/{head}/{tier}{tail}.json', m)
    return out
