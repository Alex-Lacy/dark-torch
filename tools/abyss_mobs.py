"""
Chokmah's zombie, skeleton, spider and creeper: vanilla's skins at build time, drained to the floor's grey, and a few
star specks for each that the game draws at full brightness. Called by dark_assets.py.
"""
import io, random, zlib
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
