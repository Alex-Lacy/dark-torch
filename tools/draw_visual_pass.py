"""
Visual pass, batch 1: item and block textures redrawn so they stop passing for vanilla ones or for each other
(review findings 5 to 8 and 16). Run: python3 tools/draw_visual_pass.py <vanilla ref dir> [out dir]
The vanilla ref dir is an unpacked vanilla-ref branch (it has assets/minecraft/textures). Writes into the mod's
textures unless an out dir is given. Nothing from Minecraft is stored in the repository.
"""
import math, os, random, sys
from PIL import Image

REF = os.path.join(sys.argv[1], 'assets/minecraft/textures')
OUT = sys.argv[2] if len(sys.argv) > 2 else 'src/main/resources/assets/darktorch/textures'

VOID, DEEP, PURPLE, VIOLET, GLOW, STAR = (6, 2, 12), (20, 8, 38), (52, 20, 92), (110, 52, 186), (176, 120, 255), (230, 214, 255)
WHITE_HOT, GOLD, AMBER, EMBER = (255, 250, 222), (255, 214, 90), (232, 140, 34), (150, 78, 16)


def load(path):
    return Image.open(os.path.join(REF, path + '.png')).convert('RGBA')


def save(img, path):
    full = os.path.join(OUT, path + '.png')
    os.makedirs(os.path.dirname(full), exist_ok=True)
    img.save(full)


def lum(c):
    return (0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]) / 255


def ramp(stops, t):
    t = max(0.0, min(1.0, t)) * (len(stops) - 1)
    i = min(int(t), len(stops) - 2); f = t - i
    return tuple(int(round(a + (b - a) * f)) for a, b in zip(stops[i], stops[i + 1]))


def art(rows, key):
    """A sprite from rows of characters; '.' is clear."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row.ljust(16, '.')[:16]):
            if ch != '.':
                px[x, y] = key[ch] + (255,)
    return img


DARK_KEY = {'k': VOID, 'd': DEEP, 'p': PURPLE, 'v': VIOLET, 'g': GLOW, 's': STAR}


def darkness_matter():
    """Raw matter: a cluster of three void shards with violet edges, unlike the round cores made from it."""
    return art(["................",
                ".......g........",
                "......vpd.......",
                "......vkd..g....",
                ".....vpkd..vd...",
                ".....vkkd.vpd...",
                "..g..vkkd.vkd...",
                ".vpd.vkkdvpkd...",
                ".vkd.vkskdkkd...",
                ".vkdvpkkkkkkd...",
                ".vkkpkkkkkkdd...",
                ".vpkkkkkkkkd....",
                "..dpkkkkkkdd....",
                "...ddpkkddd.....",
                ".....dddd.......",
                "................"], DARK_KEY)


def solar_blade():
    """A sword of sunlight: white-hot core, gold edge, and a sun for a guard, its rays breaking the outline."""
    key = {'w': WHITE_HOT, 'y': GOLD, 'o': AMBER, 'e': EMBER, 'r': (214, 60, 36)}
    return art([".............ww.",
                "............wwy.",
                "...........wwyo.",
                "..........wwyo..",
                ".........wwyo...",
                "........wwyo....",
                "..o....wwyo.....",
                "...o.owwyo......",
                "....oyyyo.o.....",
                "...oywwyo.......",
                "....yywyyo.o....",
                "...eooyyo.......",
                "..ee.o.o.o......",
                ".ee.............",
                "re..............",
                "rr.............."], key)


def abyssal_blade():
    """Vanilla's netherite sword sunk into the void, its cutting edge a line of violet so it shows on a dark slot."""
    img = load('item/netherite_sword')
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = px[x, y]
            if c[3]:
                px[x, y] = ramp([VOID, DEEP, PURPLE, (70, 30, 124)], lum(c) ** 0.9) + (c[3],)
    # The upper-left edge of the blade and guard: the first drawn pixel of each rising diagonal.
    for y in range(16):
        for x in range(16):
            if px[x, y][3] and (x == 0 or y == 0 or not px[x - 1, y][3]) and (y == 0 or not px[x, y - 1][3]):
                px[x, y] = (GLOW if (x + y) % 2 == 0 else VIOLET) + (255,)
    return img


def angel_core():
    """A white-gold core under a halo, between two feathered wings in the Divine Wings' cream."""
    key = {'y': GOLD, 'o': AMBER, 'w': (255, 255, 244), 'c': (240, 232, 208), 't': (198, 182, 140), 'h': WHITE_HOT}
    return art(["................",
                "................",
                ".....oyyyyo.....",
                "....y......y....",
                ".....oyyyyo.....",
                "................",
                ".tt...oyyo...tt.",
                "tcct.oyhhyo.tcct",
                "tcwctyhwwhytcwct",
                "tccctyhwwhytccct",
                ".tcctoyhhyotcct.",
                ".tctc.oyyo.ctct.",
                "..t.t......t.t..",
                "................",
                "................",
                "................"], key)


def bucket(fill):
    """Vanilla's water bucket with its water repainted by `fill(x, y, luminance)`."""
    img = load('item/water_bucket')
    px = img.load()
    for y in range(16):
        for x in range(16):
            c = px[x, y]
            if c[3] and max(c[:3]) - min(c[:3]) > 40:
                px[x, y] = fill(x, y, lum(c)) + (255,)
    return img


def brightwater_bucket():
    """Liquid light: a white-hot pool with a gold edge and a sparkle rising off it, so it can't be taken for milk."""
    def fill(x, y, l):
        if y == 3: return GOLD if x in (4, 5, 10, 11) else WHITE_HOT
        if y == 4: return WHITE_HOT if 5 <= x <= 10 else GOLD
        return AMBER if x in (5, 10) else GOLD
    img = bucket(fill)
    px = img.load()
    for x, y, c in ((12, 0, GOLD), (11, 1, GOLD), (12, 1, WHITE_HOT), (13, 1, GOLD), (12, 2, GOLD), (3, 1, GOLD), (8, 0, AMBER)):
        px[x, y] = c + (255,)
    return img


def dark_water_bucket():
    """Ink with a violet meniscus: plainly full, where the old near-black fill read as an empty bucket."""
    def fill(x, y, l):
        if y == 3: return (120, 96, 220) if x in (6, 7) else (64, 44, 150)
        if y == 4: return (30, 18, 84) if (x + y) % 3 else (64, 44, 150)
        return (14, 8, 44)
    return bucket(fill)


def dark_wool():
    """Vanilla's wool weave in deep violet with brighter violet flecks: no longer a match for black wool."""
    img = load('block/white_wool')
    px = img.load()
    rnd = random.Random(5)
    for y in range(16):
        for x in range(16):
            l = lum(px[x, y])
            px[x, y] = ramp([DEEP, (34, 14, 62), PURPLE, (78, 34, 132)], (l - 0.72) / 0.28) + (255,)
    for _ in range(9):
        x, y = rnd.randrange(16), rnd.randrange(16)
        px[x, y] = VIOLET + (255,)
    return img


def abyssal_wool():
    """Void wool: the same weave almost black, scattered with single stars, where the old threads read as crying obsidian."""
    img = load('block/white_wool')
    px = img.load()
    rnd = random.Random(23)
    for y in range(16):
        for x in range(16):
            l = lum(px[x, y])
            px[x, y] = ramp([(3, 1, 6), VOID, (12, 5, 22), DEEP], (l - 0.72) / 0.28) + (255,)
    spots = []
    while len(spots) < 6:
        x, y = rnd.randrange(16), rnd.randrange(16)
        if all(abs(x - a) + abs(y - b) > 4 for a, b in spots):
            spots.append((x, y))
    for i, (x, y) in enumerate(spots):
        px[x, y] = (STAR if i < 2 else GLOW if i < 4 else VIOLET) + (255,)
    return img


def striker(abyssal):
    """
    Vanilla's flint and steel itself, so it reads as one at a glance: the same steel striker and the same flint
    shape, but the flint is a shard of darkness. Dark: grey steel and a violet shard. Abyssal: violet-black steel,
    a void shard with a glowing edge, and sparks flying off the strike.
    """
    img = load('item/flint_and_steel')
    px = img.load()
    for y in range(16):
        for x in range(16):
            r, g, b, a = px[x, y]
            if a < 20: continue
            t = lum((r, g, b))
            if x + y >= 17 or (x >= 7 and y >= 7):      # the flint
                edge = any(not (0 <= x + i < 16 and 0 <= y + j < 16) or px[x + i, y + j][3] < 20 for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)))
                if abyssal: c = ((176, 120, 255) if x + y < 22 else (110, 52, 186)) if edge else ramp([(3, 1, 6), (6, 2, 12), (20, 8, 38)], t / 0.66)
                else: c = ramp([(34, 14, 62), (52, 20, 92), (110, 52, 186), (176, 120, 255)], t / 0.66)
            elif abyssal: c = ramp([(14, 8, 24), (30, 22, 46), (62, 44, 98), (126, 92, 190)], (t - 0.19) / 0.54)
            else: c = (r, g, b)
            px[x, y] = tuple(c) + (255,)
    sparks = (((8, 5), (230, 214, 255)), ((10, 4), (176, 120, 255)), ((11, 7), (176, 120, 255)), ((9, 7), (110, 52, 186))) if abyssal else (((9, 6), (176, 120, 255)),)
    for (x, y), c in sparks:
        px[x, y] = c + (255,)
    return img


def egg(mob, abyssal):
    """Vanilla's spawn egg darkened. The abyssal egg is near black inside a violet outline, the dark one a dusky violet."""
    img = load('item/%s_spawn_egg' % mob)
    px = img.load()
    solid = [[px[x, y][3] > 0 for x in range(16)] for y in range(16)]
    for y in range(16):
        for x in range(16):
            c = px[x, y]
            if not c[3]:
                continue
            l = lum(c)
            edge = any(not (0 <= x + a < 16 and 0 <= y + b < 16 and solid[y + b][x + a]) for a, b in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if abyssal:
                px[x, y] = ((VIOLET if (x + y) % 2 else GLOW) if edge else ramp([VOID, DEEP, PURPLE], l)) + (c[3],)
            else:
                px[x, y] = (DEEP if edge else ramp([(34, 16, 58), (74, 44, 110), (128, 96, 164)], l)) + (c[3],)
    return img


def essence(kind):
    """One orb frame for all four essences, each with its own emblem: ores, wood, lands, the cosmos."""
    img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = img.load()
    c = 7.5
    rnd = random.Random({'world': 1, 'grove': 2, 'terra': 3, 'universal': 4}[kind])
    ores = [(92, 226, 226), (250, 214, 60), (226, 40, 40), (46, 204, 96), (52, 92, 214), (226, 136, 96)]
    for y in range(16):
        for x in range(16):
            dx, dy = x - c, y - c - (1 if kind == 'grove' else 0)
            r = math.hypot(dx, dy)
            R = 5.6 if kind in ('grove', 'universal') else 6.4
            if r > R + 0.5:
                continue
            light = 0.78 + 0.34 * max(-1, min(1, (-dx - dy) / (R * 1.3)))
            if kind == 'world':      # stone studded with ore
                base = (124, 124, 128) if (x * 7 + y * 13) % 5 else (104, 104, 110)
            elif kind == 'grove':    # end grain: rings of heartwood
                base = (176, 132, 80) if int(r * 1.15) % 2 == 0 else (120, 84, 46)
            elif kind == 'terra':    # the lands in layers: snow, grass, sand, clay, stone
                base = [(238, 244, 250), (238, 244, 250), (96, 168, 72), (96, 168, 72), (72, 132, 56), (226, 206, 140), (226, 206, 140),
                        (190, 104, 60), (190, 104, 60), (150, 80, 50), (124, 124, 128), (104, 104, 110), (88, 88, 94), (88, 88, 94)][max(0, min(13, y - 1 + (1 if (x // 3) % 2 else 0)))]
            else:                    # night sky
                base = (16, 12, 44) if r < R - 2 else (34, 22, 84)
            col = tuple(int(min(255, ch * light)) for ch in base)
            if r > R - 0.5:
                col = tuple(int(ch * 0.5) for ch in base)
            px[x, y] = col + (255,)
    if kind == 'world':
        for i, (x, y) in enumerate(((5, 4), (9, 3), (11, 7), (9, 11), (4, 9), (7, 7))):
            o = ores[i]
            px[x, y] = o + (255,); px[x + 1, y] = tuple(int(ch * 0.75) for ch in o) + (255,); px[x, y + 1] = tuple(int(ch * 0.75) for ch in o) + (255,)
            px[x + 1, y + 1] = tuple(int(ch * 0.55) for ch in o) + (255,)
        px[5, 4] = (236, 255, 255, 255)
    elif kind == 'grove':
        px[7, 8] = px[8, 8] = (88, 58, 30, 255)
        leaf, vein = (84, 176, 64), (40, 110, 40)
        for x, y, col in ((7, 3, vein), (8, 2, vein), (9, 1, leaf), (10, 0, leaf), (11, 0, leaf), (10, 1, leaf), (11, 1, vein), (12, 1, leaf), (9, 2, leaf), (10, 2, leaf), (11, 2, leaf),
                          (6, 2, leaf), (5, 1, leaf), (4, 1, leaf), (5, 2, vein), (4, 2, leaf)):
            px[x, y] = col + (255,)
    elif kind == 'universal':
        for x, y, col in ((6, 5, (255, 255, 255)), (9, 8, (200, 220, 255)), (7, 10, (255, 230, 170)), (10, 5, (255, 170, 220)), (5, 8, (150, 240, 220))):
            px[x, y] = col + (255,)
        # a tilted ring in the seven colours, passing in front of the orb below and behind it above
        ring = [(255, 90, 90), (255, 180, 70), (250, 246, 110), (100, 240, 130), (90, 200, 255), (140, 110, 255), (240, 120, 240)]
        phi = math.radians(-20)
        for i in range(96):
            a = i / 96 * 2 * math.pi
            ex, ey = 7.4 * math.cos(a), 2.3 * math.sin(a)
            xi = int(round(c + ex * math.cos(phi) - ey * math.sin(phi))); yi = int(round(c + ex * math.sin(phi) + ey * math.cos(phi)))
            behind = math.sin(a) < 0 and math.hypot(xi - c, yi - c) < 5.9
            if 0 <= xi < 16 and 0 <= yi < 16 and not behind:
                px[xi, yi] = ring[int(i / 96 * 7) % 7] + (255,)
    return img


def wool_layer(abyssal, baby):
    """The sheep's wool layer: dark wool's violet with flecks, or abyssal wool's starry void."""
    img = load('entity/sheep/sheep_wool_baby' if baby else 'entity/sheep/sheep_wool')
    rnd = random.Random((7 if abyssal else 3) + (20 if baby else 0)); px = img.load()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = px[x, y]
            if a < 25: continue
            t = ((0.299 * r + 0.587 * g + 0.114 * b) / 255 - 0.6) / 0.4
            if abyssal: c = ramp([(3, 1, 6), (6, 2, 12), (12, 5, 22), (20, 8, 38)], t)
            else: c = ramp([(20, 8, 38), (34, 14, 62), (52, 20, 92), (78, 34, 132)], t)
            k = rnd.random()
            if abyssal and k < 0.035: c = (176, 120, 255) if k < 0.02 else (230, 214, 255)
            if not abyssal and k < 0.05: c = (110, 52, 186)
            px[x, y] = tuple(int(v) for v in c[:3]) + (a,)
    return img


def glow_layer(size, texels, colour):
    """An emissive layer: transparent except for the texels that glow."""
    img = Image.new('RGBA', size, (0, 0, 0, 0))
    for x, y in texels: img.putpixel((x, y), colour + (255,))
    return img


def creeper_face(abyssal):
    """The face texels of our creeper skin (head front, u and v 8..16): the violet ones."""
    skin = Image.open(os.path.join(OUT, 'entity/%s/creeper/creeper.png' % ('abyssal' if abyssal else 'dark'))).convert('RGBA')
    return [(x, y) for y in range(8, 16) for x in range(8, 16)
            if skin.getpixel((x, y))[2] > 150 and skin.getpixel((x, y))[2] > skin.getpixel((x, y))[1] * 1.5]


def mobs():
    for abyssal in (False, True):
        kind = 'abyssal' if abyssal else 'dark'
        save(wool_layer(abyssal, False), 'entity/%s/sheep/sheep_wool' % kind)
        save(wool_layer(abyssal, True), 'entity/%s/sheep/sheep_wool_baby' % kind)
        eye = (176, 120, 255) if abyssal else (110, 52, 186)
        save(glow_layer((64, 32), [(8, 10), (13, 10)], eye), 'entity/%s/sheep/sheep_eyes' % kind)
        save(glow_layer((64, 32), [(5, 7), (9, 7)], eye), 'entity/%s/sheep/sheep_baby_eyes' % kind)
        save(glow_layer((64, 32), creeper_face(abyssal), (196, 140, 255) if abyssal else (150, 84, 230)), 'entity/%s/creeper/creeper_eyes' % kind)


def singularity_orb():
    """
    The Darkness Singularity's orb (only texels 5..10 show, on every face): a black face inside a violet event
    horizon, brightest at one corner, so the orb has an outline in the dark it makes instead of being a black hole
    in a black room.
    """
    img = Image.open(os.path.join(OUT, 'block/darkness_singularity.png')).convert('RGBA')
    rows = ['dvgvpd',
            'v....p',
            'g....p',
            'v....d',
            'p....d',
            'dppddd']
    key = {'.': (0, 0, 0), 'd': (20, 8, 38), 'p': (52, 20, 92), 'v': (110, 52, 186), 'g': (176, 120, 255)}
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            img.putpixel((5 + x, 5 + y), key[ch] + (255,))
    return img


def main():
    save(darkness_matter(), 'item/darkness_matter')
    save(solar_blade(), 'item/solar_blade')
    save(abyssal_blade(), 'item/abyssal_blade')
    save(angel_core(), 'item/angel_core')
    save(brightwater_bucket(), 'item/brightwater_bucket')
    save(dark_water_bucket(), 'item/dark_water_bucket')
    save(dark_wool(), 'block/dark_wool')
    save(abyssal_wool(), 'block/abyssal_wool')
    save(striker(False), 'item/dark_striker')
    save(striker(True), 'item/abyssal_striker')
    for mob in ('sheep', 'creeper'):
        save(egg(mob, False), 'item/dark_%s_spawn_egg' % mob)
        save(egg(mob, True), 'item/abyssal_%s_spawn_egg' % mob)
    for kind in ('world', 'grove', 'terra', 'universal'):
        save(essence(kind), 'item/%s_essence' % kind)
    mobs()
    save(singularity_orb(), 'block/darkness_singularity')


main()
