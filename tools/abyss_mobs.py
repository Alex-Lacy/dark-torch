"""
Chokmah's zombie, skeleton, spider and creeper: vanilla's skins at build time, drained to the floor's grey, and a few
star specks for each that the game draws at full brightness. Called by dark_assets.py.
"""
import io, math, random, zlib
from PIL import Image

NS = 'darktorch'
SKINS = {'zombie': 'zombie/zombie', 'zombie_baby': 'zombie/zombie_baby', 'skeleton': 'skeleton/skeleton', 'spider': 'spider/spider', 'creeper': 'creeper/creeper'}
# From shadow to highlight: sagestone's own blue-greys.
RAMP = [(28, 32, 38), (58, 66, 74), (92, 102, 110), (128, 138, 146), (176, 184, 190)]


def png(im):
    out = io.BytesIO()
    im.save(out, 'PNG')
    return out.getvalue()


# Binah's: black and waterlogged. The burial cloth over it is the only pale thing.
BLACK = [(9, 10, 13), (22, 25, 30), (38, 43, 50), (58, 65, 73), (92, 101, 108)]
CLOTH = [(44, 45, 45), (68, 68, 65), (94, 93, 87), (124, 122, 114)]
SHROUDED = {'zombie': 'zombie/zombie', 'drowned': 'zombie/drowned', 'skeleton': 'skeleton/skeleton'}

# Chesed's: drained to a cold blue-grey and soaked through, with water still running off them.
DROWNED = [(24, 32, 46), (48, 62, 82), (78, 96, 118), (116, 137, 158), (172, 192, 208)]
RAINED = {'rain_zombie': 'zombie/zombie', 'rain_zombie_baby': 'zombie/zombie_baby', 'rain_skeleton': 'skeleton/skeleton', 'rain_stray': 'skeleton/stray', 'rain_spider': 'spider/spider', 'rain_creeper': 'creeper/creeper'}


# The dew frog is the one bright thing among them.
DEWY = [(18, 46, 62), (34, 82, 98), (62, 126, 138), (108, 176, 180), (190, 230, 224)]

# Gevurah's: burnt dark, with the red of the stone in it, and a brand on the chest that never went out.
SCORCHED = [(20, 13, 13), (42, 25, 23), (70, 40, 35), (104, 62, 52), (150, 98, 82)]
BURNT = {'war_husk': 'zombie/husk', 'war_husk_baby': 'zombie/husk_baby', 'war_creeper': 'creeper/creeper', 'wither_archer': 'skeleton/wither_skeleton', 'ash_ram': 'goat/goat'}
# The rams are the grey of what's left after a fire.
ASHEN = [(17, 15, 15), (34, 31, 30), (56, 52, 50), (80, 75, 72), (112, 105, 100)]
# Netzach's: dry wood and moss, with the green gone out of it.
WOODEN = [(30, 32, 22), (54, 57, 38), (84, 86, 58), (118, 118, 84), (160, 158, 118)]
PETAL = [(48, 40, 38), (92, 80, 72), (142, 128, 112), (190, 176, 154), (228, 214, 194)]
PALE = [(40, 48, 38), (74, 86, 66), (112, 126, 98), (154, 166, 132), (200, 208, 174)]
FEATHERS = [(8, 8, 12), (16, 17, 24), (27, 29, 40), (42, 46, 62), (74, 82, 104)]
GARDEN = {'bramble_husk': ('zombie/husk', WOODEN), 'zombie_baby': ('zombie/zombie_baby', WOODEN), 'hollow': ('zombie/zombie', PALE), 'blossom_skull': ('skeleton/bogged', PETAL), 'canopy_weaver': ('spider/spider', PALE), 'raven': ('parrot/parrot_grey', FEATHERS)}
BRAND = ('#..#..#.', '.#.##.#.', '..####..', '...##...', '..#..#..', '...##...')


def brand():
    """The mark, over the front of the body: 8 wide from (20, 20) on every one of these skins."""
    im = Image.new('RGBA', (64, 64))
    for y, row in enumerate(BRAND):
        for x, ch in enumerate(row):
            if ch == '#':
                im.putpixel((20 + x, 22 + y), (255, 122, 44, 255) if 2 <= x <= 5 and 1 <= y <= 3 else (214, 48, 22, 255))
    return im


def soaked(skin, seed):
    """Runs of water down a skin: a bright drop with a darker wet streak above it."""
    r, out = random.Random(seed), skin.copy()
    for _ in range(skin.width * skin.height // 60):
        x, y, n = r.randrange(skin.width), r.randrange(skin.height), r.randrange(2, 5)
        for d in range(n):
            if y + d < skin.height and skin.getpixel((x, y + d))[3] > 200:
                c = skin.getpixel((x, y + d))
                out.putpixel((x, y + d), (206, 228, 244, 255) if d == n - 1 else tuple(int(v * 0.72) for v in c[:3]) + (255,))
    return out


def wrapped(skin, seed):
    """Winds burial cloth round a skin in uneven bands, leaving gaps, a torn edge and the eyes."""
    r, out = random.Random(seed), skin.copy()
    y = 0
    while y < skin.height:
        band, gap, dark = r.choice((2, 3, 3, 4)), r.choice((0, 0, 1, 1, 3)), r.randrange(3)
        for x in range(skin.width):
            lean = (x // 6 + y) % 2
            for d in range(band):
                yy = y + d + lean
                if yy >= skin.height or skin.getpixel((x, yy))[3] < 200 or r.random() < 0.06:
                    continue
                # the face stays bare, so that it still looks at you
                if 8 <= x < 16 and 11 <= yy < 14:
                    continue
                shade = 3 - dark if d == 0 else 1 if d == band - 1 else 2
                out.putpixel((x, yy), CLOTH[max(0, min(3, shade - (r.random() < 0.18)))] + (255,))
        y += band + gap
    return out


def grey(px, seed, RAMP=RAMP):
    """Vanilla's shading kept, its colour gone; stretched to the ramp so dark mobs still show their shapes."""
    out = Image.new('RGBA', px.size)
    lums = sorted(sum(c[:3]) / 3 for c in px.getdata() if c[3])
    lo, hi = lums[len(lums) // 50], lums[-1 - len(lums) // 50]
    for y in range(px.height):
        for x in range(px.width):
            r, g, b, a = px.getpixel((x, y))
            if not a:
                continue
            t = min(max((r * .3 + g * .59 + b * .11 - lo) / max(1, hi - lo), 0), 1) * (len(RAMP) - 1)
            i = min(int(t), len(RAMP) - 2)
            out.putpixel((x, y), tuple(round(p + (q - p) * (t - i)) for p, q in zip(RAMP[i], RAMP[i + 1])) + (a,))
    return out


def build(b, src):
    for name, path in SKINS.items():
        raw = src.read(f'assets/minecraft/textures/entity/{path}.png')
        if raw is None:
            raise SystemExit(f'missing vanilla skin {path}')
        skin = grey(Image.open(io.BytesIO(raw)).convert('RGBA'), name)
        b.write(f'assets/{NS}/textures/entity/chokmah/{name}.png', png(skin))
        r = random.Random(zlib.crc32(name.encode()))
        specks = Image.new('RGBA', skin.size)
        for y in range(skin.height):
            for x in range(skin.width):
                if skin.getpixel((x, y))[3] > 200 and r.random() < 0.028:
                    specks.putpixel((x, y), r.choice([(255, 255, 255, 255), (196, 214, 238, 255), (143, 166, 200, 230)]))
        b.write(f'assets/{NS}/textures/entity/chokmah/{name}_specks.png', png(specks))
    for name, path in SHROUDED.items():
        raw = src.read(f'assets/minecraft/textures/entity/{path}.png')
        if raw is None:
            raise SystemExit(f'missing vanilla skin {path}')
        b.write(f'assets/{NS}/textures/entity/binah/shrouded_{name}.png', png(wrapped(grey(Image.open(io.BytesIO(raw)).convert('RGBA'), name, BLACK), zlib.crc32(name.encode()))))
    # The Shroud is a phantom that's all cloth.
    raw = src.read('assets/minecraft/textures/entity/phantom/phantom.png')
    if raw is None:
        raise SystemExit('missing vanilla skin phantom/phantom')
    b.write(f'assets/{NS}/textures/entity/binah/shroud.png', png(grey(Image.open(io.BytesIO(raw)).convert('RGBA'), 'shroud', [(30, 30, 30)] + CLOTH)))
    for name, path in RAINED.items():
        raw = src.read(f'assets/minecraft/textures/entity/{path}.png')
        if raw is None:
            raise SystemExit(f'missing vanilla skin {path}')
        b.write(f'assets/{NS}/textures/entity/chesed/{name}.png', png(soaked(grey(Image.open(io.BytesIO(raw)).convert('RGBA'), name, DROWNED), zlib.crc32(name.encode()))))
    raw = src.read('assets/minecraft/textures/entity/frog/frog_temperate.png')
    if raw is None:
        raise SystemExit('missing vanilla skin frog/frog_temperate')
    b.write(f'assets/{NS}/textures/entity/chesed/dew_frog.png', png(grey(Image.open(io.BytesIO(raw)).convert('RGBA'), 'dew_frog', DEWY)))
    for name, path in BURNT.items():
        raw = src.read(f'assets/minecraft/textures/entity/{path}.png')
        if raw is None:
            raise SystemExit(f'missing vanilla skin {path}')
        skin = grey(Image.open(io.BytesIO(raw)).convert('RGBA'), name, ASHEN if name == 'ash_ram' else SCORCHED)
        b.write(f'assets/{NS}/textures/entity/gevurah/{name}.png', png(skin))
        if 'baby' not in name and name != 'ash_ram':
            b.write(f'assets/{NS}/textures/entity/gevurah/{name}_brand.png', png(brand().crop((0, 0, *skin.size))))
    for name, (path, ramp) in GARDEN.items():
        raw = src.read(f'assets/minecraft/textures/entity/{path}.png')
        if raw is None:
            raise SystemExit(f'missing vanilla skin {path}')
        skin = grey(Image.open(io.BytesIO(raw)).convert('RGBA'), name, ramp)
        r = random.Random(zlib.crc32(name.encode()))
        if name == 'bramble_husk':
            skin = overgrown(skin, r)
        if name == 'hollow':
            skin = eaten(skin, r)
        b.write(f'assets/{NS}/textures/entity/netzach/{name}.png', png(skin))
        if name == 'raven':
            # The ones that get into the dead: their eyes have a light in them.
            for x, y in ((2, 4), (5, 4), (8, 4), (3, 5), (6, 5)):
                skin.putpixel((x, y), (255, 226, 150, 255))
            b.write(f'assets/{NS}/textures/entity/netzach/raven_unkind.png', png(skin))


def overgrown(skin, r):
    """Stems and a few dead leaves wandering up a skin."""
    out = skin.copy()
    for _ in range(26):
        x, y = r.randrange(skin.width), r.randrange(16, skin.height)
        for _ in range(r.randrange(5, 12)):
            if 0 <= x < skin.width and 0 <= y < skin.height and skin.getpixel((x, y))[3] > 200:
                out.putpixel((x, y), r.choice([(58, 44, 28, 255), (78, 60, 38, 255), (46, 36, 24, 255)]))
                if r.random() < 0.22 and x + 1 < skin.width and skin.getpixel((x + 1, y))[3] > 200:
                    out.putpixel((x + 1, y), r.choice([(92, 104, 48, 255), (118, 122, 60, 255), (140, 60, 52, 255)]))
            x, y = x + r.choice((-1, 0, 0, 1)), y - 1
    return out


def eaten(skin, r):
    """Holes right through it, dark at the edges, but for the face."""
    out = skin.copy()
    for _ in range(40):
        cx, cy, wide = r.randrange(skin.width), r.randrange(16, skin.height), r.choice((1, 1.6, 2.2))
        for y in range(skin.height):
            for x in range(skin.width):
                d = math.hypot(x - cx, y - cy)
                if y < 16 or d > wide + 1 or skin.getpixel((x, y))[3] < 200:
                    continue
                out.putpixel((x, y), (0, 0, 0, 0) if d <= wide else (34, 40, 30, 255) if out.getpixel((x, y))[3] else (0, 0, 0, 0))
    return out
