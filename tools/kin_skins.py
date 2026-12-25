"""
The skins of the creatures in kin.py: vanilla's, recoloured when the mod is built, with what each of them has on it drawn over the top, and a
second sheet of whatever shines. Called by dark_assets.py.
"""
import io
import math
import random
import zlib

from PIL import Image

from abyss_mobs import grey, png

NS = 'darktorch'
EMBER = [(150, 40, 12), (226, 88, 20), (252, 150, 44), (255, 214, 120)]
SOOT = [(7, 7, 9), (16, 16, 20), (29, 28, 33), (46, 44, 50), (72, 69, 76)]
TAR = [(6, 5, 7), (16, 13, 16), (30, 24, 27), (48, 38, 40), (78, 64, 64)]
CLAY = [(22, 18, 15), (44, 36, 28), (74, 61, 46), (106, 90, 68), (146, 126, 98)]
BURNT = [(24, 11, 9), (52, 26, 20), (88, 46, 34), (122, 68, 50), (164, 102, 78)]
OLDBONE = [(34, 30, 27), (70, 63, 54), (108, 99, 84), (146, 135, 114), (186, 174, 148)]
TIMBER = [(8, 7, 8), (18, 15, 16), (32, 27, 26), (50, 42, 39), (74, 63, 57)]
MOURN = [(20, 17, 24), (42, 37, 48), (70, 62, 76), (104, 93, 108), (146, 134, 148)]
CINDER = [(10, 9, 10), (24, 20, 21), (42, 34, 34), (64, 51, 49), (94, 76, 70)]

BLACKWATER = [(8, 11, 13), (24, 30, 31), (48, 56, 53), (84, 90, 80), (134, 136, 118)]
RIMED = [(30, 44, 62), (58, 82, 106), (96, 126, 150), (142, 170, 188), (200, 220, 228)]
DEWY = [(26, 32, 46), (56, 62, 78), (150, 118, 62), (212, 176, 98), (246, 226, 170)]
VELLUM = [(74, 58, 40), (132, 112, 82), (182, 162, 126), (214, 198, 164), (236, 226, 200)]
INKED = [(6, 7, 20), (14, 18, 44), (26, 34, 78), (46, 58, 120), (96, 112, 176)]
SMOKE = [(16, 13, 13), (32, 27, 26), (54, 46, 43), (80, 69, 62), (116, 102, 90)]


def solid(im, x, y):
    return 0 <= x < im.width and 0 <= y < im.height and im.getpixel((x, y))[3] > 200


def cracks(im, glow, r, n, long, colours=EMBER):
    """Fire showing through where the surface has split."""
    for _ in range(n):
        x, y = r.randrange(im.width), r.randrange(im.height)
        dx, dy = r.choice(((1, 0), (0, 1), (1, 1), (-1, 1)))
        for k in range(r.randrange(2, long)):
            if solid(im, x, y):
                c = colours[min(3, r.choice((0, 1, 1, 2)) + (k == 1))]
                im.putpixel((x, y), (*c, 255))
                glow.putpixel((x, y), (*c, 255))
                if solid(im, x + 1, y) and r.random() < 0.6:
                    im.putpixel((x + 1, y), (10, 8, 8, 255))
            x, y = x + dx * (r.random() < 0.8), y + dy * (r.random() < 0.8)


def streaks(im, r, n, colours, long=(2, 7)):
    for _ in range(n):
        x, y = r.randrange(im.width), r.randrange(im.height)
        for k in range(r.randrange(*long)):
            if solid(im, x, y + k):
                im.putpixel((x, y + k), (*r.choice(colours), 255))


def grain(im, r, dark, light):
    """Long lines up and down, as in old timber."""
    phase = [r.random() * 6 for _ in range(im.width)]
    for y in range(im.height):
        for x in range(im.width):
            if not solid(im, x, y):
                continue
            t = math.sin(x * 2.4 + phase[x] * 0.3 + 0.6 * math.sin(y * 0.35 + phase[x]))
            if t > 0.75:
                im.putpixel((x, y), (*dark, 255))
            elif t < -0.86:
                im.putpixel((x, y), (*light, 255))


def draw(im, glow, x0, y0, rows, colours, shines=''):
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in colours:
                im.putpixel((x0 + x, y0 + y), (*colours[ch], 255))
                if ch in shines:
                    glow.putpixel((x0 + x, y0 + y), (*colours[ch], 255))


def snuffer(im, glow, r):
    streaks(im, r, 60, [(5, 5, 6), (10, 10, 12)], (3, 9))
    streaks(im, r, 26, [(104, 100, 106), (84, 80, 88)], (1, 3))
    # Two wet holes and a mouth pursed to blow.
    draw(im, glow, 8, 8, ('........', '........', '.##..##.', '.#a..a#.', '...oo...', '..o##o..', '..o##o..', '...oo...'), {'#': (3, 3, 4), 'a': (124, 132, 146), 'o': (62, 58, 64)}, 'a')


def pitch_creeper(im, glow, r):
    cracks(im, glow, r, 26, 6)
    draw(im, glow, 8, 8, ('........', '........', '.##..##.', '.ab..ba.', '...##...', '..#bc#..', '..acba..', '..#..#..'), {'#': (4, 3, 4), 'a': EMBER[1], 'b': EMBER[2], 'c': EMBER[3]}, 'abc')


def lamp_bearer(im, glow, r):
    streaks(im, r, 60, [(34, 27, 20), (52, 42, 31)], (3, 9))
    draw(im, glow, 8, 8, ('', '', '', '.d....d.', '.ya..ay.', '...dd...', '..d##d..', '..####..'), {'#': (16, 11, 9), 'd': (40, 32, 25), 'y': (255, 226, 150), 'a': (150, 108, 58)}, 'y')


def torch_eater(im, glow, r):
    streaks(im, r, 70, [(20, 12, 11), (32, 18, 15)], (2, 7))
    # Soot round the mouth and down the front, and the eyes gone small.
    draw(im, glow, 8, 8, ('', '', '........', '.#....#.', '.a#..#a.', '..####..', '.#oooo#.', '#oocboo#'), {'#': (18, 10, 9), 'a': EMBER[2], 'o': (58, 18, 10), 'b': EMBER[2], 'c': EMBER[1]}, 'abc')
    for y in range(20, 27):
        for x in range(20, 28):
            if r.random() < 0.75 - (y - 20) * 0.1:
                im.putpixel((x, y), (*r.choice(((14, 9, 9), (22, 14, 13))), 255))


def blind_archer(im, glow, r):
    streaks(im, r, 24, [(58, 50, 42), (76, 66, 55)], (2, 5))
    draw(im, glow, 8, 8, ('', '', '........', '........', '........', '...##...', '........', '.#.#.#..'), {'#': (24, 20, 18)})


def pitch_bow(im, glow, r):
    # Dipped to the elbow and the knee, and splashed above it.
    for y in range(16, 32):
        for x in [*range(0, 16), *range(40, 56)]:
            if solid(im, x, y) and (y >= 25 or y >= 22 and r.random() < 0.5 or y >= 19 and r.random() < 0.15):
                im.putpixel((x, y), (*r.choice(TAR[:3]), 255))
    streaks(im, r, 16, TAR[:2], (2, 6))
    draw(im, glow, 8, 8, ('', '', '........', '.##..##.', '.#b..b#.', '...##...', '........', '.#.#.#..'), {'#': (10, 7, 7), 'b': EMBER[2]}, 'b')


def shade_spider(im, glow, r):
    for y in range(im.height):
        for x in range(im.width):
            if solid(im, x, y):
                im.putpixel((x, y), (9, 7, 12, 255))


def dark_walker(im, glow, r):
    grain(im, r, (8, 7, 8), (92, 80, 72))
    # A knot-hole for a mouth, and two for eyes. The eyes shut when there's light.
    draw(im, glow, 8, 8, ('', '', '........', '.##..##.', '.yy..yy.', '........', '...##...', '..####..'), {'#': (6, 5, 6), 'y': (232, 236, 244)}, 'y')


def night_hag(im, glow, r):
    streaks(im, r, 60, [(26, 21, 31), (52, 45, 58)], (2, 6))
    # Holes worn through the wings, with a rag of an edge.
    for x0, y0, w, h in ((25, 33, 13, 9), (38, 33, 13, 9)):
        for _ in range(4):
            x, y = x0 + r.randrange(2, w - 3), y0 + r.randrange(4, h - 1)
            for dx, dy in ((0, 0), (1, 0), (0, 1)):
                if y + dy < y0 + h:
                    im.putpixel((x + dx, y + dy), (12, 9, 14, 255))


def cinder_mite(im, glow, r):
    cracks(im, glow, r, 40, 5)


def bogged(im, glow, r):
    streaks(im, r, 34, [(12, 16, 17), (20, 27, 25), (34, 44, 38)], (3, 9))
    # The skull's washed pale, or from any way off it hasn't got one.
    for y in range(8, 16):
        for x in range(0, 32):
            if solid(im, x, y):
                im.putpixel((x, y), (*r.choice(((168, 168, 150), (154, 155, 138), (182, 181, 164))), 255) if y < 14 else (*r.choice(((128, 132, 114), (112, 118, 102))), 255))
    # Water still behind the eyes, and standing in the mouth.
    draw(im, glow, 8, 8, ('', '', '........', '.##..##.', '.#a..a#.', '...##...', '........', '.#.#.#..'), {'#': (5, 7, 9), 'a': (150, 190, 186)}, 'a')


def frozen(im, glow, r):
    streaks(im, r, 60, [(206, 226, 234), (168, 196, 210), (62, 88, 112)], (1, 4))
    draw(im, glow, 8, 8, ('', '', '........', '........', '.##..##.', '.wa..aw.', '...##...', '..####..'), {'#': (30, 44, 62), 'a': (24, 36, 54), 'w': (226, 240, 246)})


def dew_bee(im, glow, r):
    for y in range(10, 17):
        for x in range(10, 17):
            im.putpixel((x, y), (*r.choice(((226, 194, 122), (212, 176, 98), (236, 208, 142))), 255))
    # Wings like wet glass.
    for y in range(18, 24):
        for x in range(0, 24):
            if im.getpixel((x, y))[3]:
                im.putpixel((x, y), (206, 226, 236, 150) if (x + y) % 3 else (150, 184, 206, 210))
    # Big dark eyes with one light in each, set low on the face.
    draw(im, glow, 10, 10, ('.......', '.......', '#w...w#', '##...##', '##...##', '...o...', '.......'), {'#': (22, 26, 38), 'w': (214, 232, 240), 'o': (120, 88, 44)})


def city_cat(im, glow, r):
    # Bands over the back and legs a shade darker than the rest, and a line drawn out from each eye.
    for y in range(6, 22):
        for x in range(20, 40):
            if solid(im, x, y) and (y + (x // 5) % 2) % 4 == 0:
                c = im.getpixel((x, y))
                im.putpixel((x, y), (*(int(v * 0.6) for v in c[:3]), 255))
    draw(im, glow, 5, 5, ('.....', 'ga.ag', '##.##', '.....'), {'a': (12, 9, 9), 'g': (238, 190, 78), '#': (14, 11, 11)}, 'g')


def paper_skeleton(im, glow, r):
    # Written on, every line of it, and the writing has run where the eyes were.
    for y in range(16, 32):
        for x in range(im.width):
            if solid(im, x, y) and y % 3 == 1 and r.random() < 0.62:
                im.putpixel((x, y), (*r.choice(((92, 74, 58), (70, 54, 46), (116, 96, 74))), 255))
    for y in range(9, 16, 2):
        for x in [*range(0, 8), *range(16, 32)]:
            if solid(im, x, y) and r.random() < 0.6:
                im.putpixel((x, y), (92, 74, 58, 255))
    draw(im, glow, 8, 8, ('', '........', '........', '.##..##.', '.##..##.', '.i.##.i.', '.i......', '.#-#-#-.'), {'#': (22, 18, 28), 'i': (40, 34, 52), '-': (116, 96, 74)})


def ink_silverfish(im, glow, r):
    # Wet: a hard light along its back and a drip or two.
    for _ in range(26):
        x, y = r.randrange(im.width), r.randrange(im.height)
        if solid(im, x, y):
            im.putpixel((x, y), (*r.choice(((168, 184, 236), (120, 136, 204))), 255))
    streaks(im, r, 14, [(4, 4, 14)], (2, 4))


# name: vanilla's, its colours, what's drawn on it.
SKINS = {
    'snuffer': ('creeper/creeper', SOOT, snuffer), 'pitch_creeper': ('creeper/creeper', TAR, pitch_creeper), 'lamp_bearer': ('zombie/zombie', CLAY, lamp_bearer), 'torch_eater': ('zombie/zombie', BURNT, torch_eater),
    'blind_archer': ('skeleton/skeleton', OLDBONE, blind_archer), 'pitch_bow': ('skeleton/skeleton', OLDBONE, pitch_bow), 'shade_spider': ('spider/spider', SOOT, shade_spider),
    'dark_walker': ('enderman/enderman', TIMBER, dark_walker), 'night_hag': ('phantom/phantom', MOURN, night_hag), 'cinder_mite': ('silverfish/silverfish', CINDER, cinder_mite),
    'blackwater_bogged': ('skeleton/bogged', BLACKWATER, bogged), 'frozen': ('zombie/zombie', RIMED, frozen), 'dew_bee': ('bee/bee', DEWY, dew_bee), 'dew_bee_nectar': ('bee/bee_nectar', DEWY, dew_bee), 'city_cat': ('cat/cat_tabby', SMOKE, city_cat),
    'paper_skeleton': ('skeleton/skeleton', VELLUM, paper_skeleton), 'ink_silverfish': ('silverfish/silverfish', INKED, ink_silverfish),
    'city_cat_baby': ('cat/cat_tabby_baby', SMOKE, lambda *_: None),
}


def build(b, src):
    for name, (path, ramp, on) in SKINS.items():
        raw = src.read(f'assets/minecraft/textures/entity/{path}.png')
        if raw is None:
            raise SystemExit(f'missing vanilla skin {path}')
        im = grey(Image.open(io.BytesIO(raw)).convert('RGBA'), name, ramp)
        glow = Image.new('RGBA', im.size)
        on(im, glow, random.Random(zlib.crc32(name.encode())))
        b.write(f'assets/{NS}/textures/entity/kin/{name}.png', png(im))
        b.write(f'assets/{NS}/textures/entity/kin/{name}_glow.png', png(glow))
