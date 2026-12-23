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


def grey(px, seed):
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
