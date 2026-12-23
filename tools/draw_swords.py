"""
Draws the steel of Gevurah's sword fields: a sheet for each state a giant's sword can be in (entity/gevurah/great_sword_*), the one small
sheet all swordgrass is cut from, and swordgrass in the hand. Run from the repository: python3 tools/draw_swords.py
"""
import math, random
from pathlib import Path
from PIL import Image

OUT = Path('src/main/resources/assets/darktorch/textures')


def ramp(*hexes): return [tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,) for h in hexes]


STEEL, FULLER = ramp('4a525e', '56606d', '66717f', '7d8997'), ramp('2b3039', '333943', '3d444f', '505a67')
EDGE = ramp('c3ccd4', 'e4eaef', 'ffffff')
BLOOD, RUST = ramp('4a0a0c', '6d1012', '921a18'), ramp('3f2a1e', '5a3a26', '77502f')
BRASS, LEATHER = ramp('4a3a24', '665031', '86693f', 'a88a55'), ramp('1c1210', '2e1d19', '3a2520', '4d3229')


def noise(rnd, w, h, cell):
    """Smooth, and it joins up with itself."""
    gw, gh = max(1, w // cell), max(1, h // cell)
    g = [[rnd.random() for _ in range(gw)] for _ in range(gh)]
    def at(x, y):
        fx, fy = x / w * gw, y / h * gh
        x0, y0 = int(fx), int(fy)
        tx, ty = ((t * t * (3 - 2 * t)) for t in (fx - x0, fy - y0))
        a, b, c, d = g[y0 % gh][x0 % gw], g[y0 % gh][(x0 + 1) % gw], g[(y0 + 1) % gh][x0 % gw], g[(y0 + 1) % gh][(x0 + 1) % gw]
        return (a + (b - a) * tx) * (1 - ty) + (c + (d - c) * tx) * ty
    return at


def tone(ramp_, k): return ramp_[max(0, min(len(ramp_) - 1, int(k * len(ramp_))))]


def giant(name, seed):
    im, rnd = Image.new('RGBA', (128, 128)), random.Random(seed)
    cloud, fleck, eaten = noise(rnd, 32, 128, 8), noise(rnd, 32, 128, 4), noise(rnd, 128, 128, 4)
    for y in range(128):
        nick = fleck(3, y) > 0.8
        for x in range(32):
            # the slope: a white line of edge, bright steel behind it, and grinding marks running away down the blade
            if x < 2: c = EDGE[0] if nick else EDGE[2] if x == 0 else EDGE[1]
            elif x < 4: c = EDGE[0] if x == 2 and not nick else STEEL[3]
            else: c = tone(STEEL, 0.15 + 0.55 * cloud(x, y) + (0.18 if (x * 2 + y) % 16 < 2 else 0))
            flat = tone(FULLER, 0.1 + 0.6 * cloud(x, (y + 40) % 128) + (0.2 if (x + y) % 32 < 3 else 0))
            if name == 'bloody':
                # it ran down from the edge and dried
                run = 5 + 15 * fleck(9, y) * cloud(3, y)
                if x < run: c = tone(BLOOD, 0.95 - x / run * 0.8) if x > 0 or nick else (188, 84, 78, 255)
                if eaten(x, y) > 0.78: flat = BLOOD[0]
            if name == 'rusted':
                k = eaten(x, y)
                if k > 0.52 and x > 1: c = tone(RUST, (k - 0.5) * 2.2)
                if k > 0.8: c = RUST[1]
                if eaten(x + 32, y) > 0.55: flat = tone(RUST, (eaten(x + 32, y) - 0.52) * 1.6)
            im.putpixel((x, y), c)
            im.putpixel((x + 32, y), flat)
    metal, grain = noise(rnd, 64, 64, 8), noise(rnd, 64, 64, 4)
    for y in range(64):
        for x in range(64):
            c = tone(BRASS, 0.05 + 0.5 * metal(x, y) + 0.45 * grain(x, y))
            if grain((x + 20) % 64, y) > 0.86: c = (70, 92, 76, 255)
            im.putpixel((x + 64, y), c)
            # leather wound round
            im.putpixel((x + 64, y + 64), LEATHER[(0, 1, 2, 3, 2, 1)[(y * 2 + x // 2) // 2 % 6]])
    path = OUT / f'entity/gevurah/great_sword_{name}.png'
    path.parent.mkdir(parents=True, exist_ok=True)
    im.save(path)


def small():
    """Three skins of blade, four pixels each from the edge to the ridge; brass and leather on the right."""
    im, rnd = Image.new('RGBA', (32, 32), (0, 0, 0, 0)), random.Random(5)
    for y in range(32):
        for skin in range(3):
            row = [EDGE[0] if rnd.random() < 0.7 else EDGE[1] if rnd.random() < 0.6 else (164, 174, 184, 255), tone(STEEL, 0.5 + rnd.random() * 0.4), tone(STEEL, 0.2 + rnd.random() * 0.5), FULLER[1 + (rnd.random() < 0.3)]]
            if skin == 1:
                for x in range(1 + (math.sin(y * 0.9) + rnd.random() > 0.3) + (math.sin(y * 0.45) > 0.4)): row[x] = rnd.choice(BLOOD[1:] if x else BLOOD[2:] + EDGE[:1])
            if skin == 2:
                for x in range(4):
                    if rnd.random() < 0.5: row[x] = rnd.choice(RUST)
            for x in range(4): im.putpixel((skin * 4 + x, y), row[x])
        for x in range(16): im.putpixel((16 + x, y), rnd.choice(BRASS[1:]) if y < 16 else LEATHER[(0, 1, 3, 2)[(y * 2 + x) // 2 % 4]])
    im.save(OUT / 'block/abyss/swordgrass.png')
    rows = ['...........#....', '..........#w....', '....#.....#w....', '....w#....#w..#.', '....w#...#sw.#w.', '....ws#..#sw.#w.', '..#..w#..#sw#sw.', '..w#.ws#.#sw#sw.', '..ws#.w#.#swsw..', '...w#.ws#swrsw..', '...ws#.w#swrw...', '....w#.wsswsw...', '....ws#.wswsw...', '.....wsswswsw...', '......wswssw....', '................']
    held = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.': held.putpixel((x, y), {'#': FULLER[1], 's': STEEL[1], 'w': EDGE[1], 'r': BLOOD[2]}[ch])
    held.save(OUT / 'item/abyss/swordgrass.png')


for i, n in enumerate(('steel', 'bloody', 'rusted')): giant(n, 40 + i)
small()
