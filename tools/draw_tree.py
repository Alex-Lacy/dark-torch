"""
Draws what the Tree is on each floor of the Abyss: its bark, and what ends or hangs from its boughs (16x16).
Run from the repository: python3 tools/draw_tree.py
"""
import math, random, sys
from pathlib import Path
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
from draw_abyss_blocks import (BONEW, CHARRED, CLEAR, EBON, HEARTIN, MOLTEN, S, SILVER, STAR, canvas, check, grain, over, pick, put, ramp, ringed, scatter, shine)

OUT = Path('src/main/resources/assets/darktorch/textures/block/abyss')
ART = {}

LEAF = ramp('1d4744', '2a605a', '3b7b70', '539684', '74b19c', 'a3d0bc')
MOSS = ramp('2c3b2a', '3d5036', '52683f', '6d8350')
LEAFN = ramp('1b2616', '2a3a1f', '3b5029', '506936', '6a8546', '8da65f')
HALLB = ramp('1f120c', '2f1c12', '40281a', '543622', '6b472e')
PLANE = ramp('8a5a34', 'a87444', 'b98552', 'c99762')
TIDE = ramp('6a6f86', '848aa0', '979db2', 'a8aec1', 'bac0d0', 'd2d7e4')
PITCHR = ramp('08070a', '100e13', '18151b', '221e26', '302a35', '5d5568')
LINEN = ramp('6d6a66', '8f8b84', 'aeaaa1', 'c9c5bb', 'dfdcd4')
CORAL = ramp('9aa0b6', 'bcc2d4', 'd9dde9', 'f3f5fb')
INK = ramp('241a14')[0]


def save(name, im):
    ART[name] = im


def foliage(colours, seed, n=34, holes=True):
    """Leaves laid over leaves, the lowest darkest. Each is a small pointed oval with its light half up, and gaps are left right through between them."""
    rnd = random.Random(seed)
    im = canvas()
    for x in range(S):
        for y in range(S):
            if not holes or rnd.random() < 0.62: put(im, x, y, colours[0])
    shapes = (((0, 0, 1), (1, 0, 2), (2, 0, 1), (0, 1, 0), (1, 1, 1)), ((1, 0, 1), (0, 1, 1), (1, 1, 2), (0, 2, 0), (1, 2, 0)), ((0, 0, 1), (1, 0, 1), (1, 1, 2), (2, 1, 0), (2, 2, 0)), ((2, 0, 2), (1, 1, 1), (2, 1, 1), (0, 2, 0), (1, 2, 0)))
    for i in range(n):
        x, y, low = rnd.randrange(S), rnd.randrange(S), 1 + i * (len(colours) - 3) // n
        for dx, dy, t in rnd.choice(shapes): put(im, x + dx, y + dy, colours[min(len(colours) - 1, low + t - (1 if i < n / 3 else 0))])
    if holes:
        for x, y in scatter(seed + 1, 9, 3.2):
            for dx, dy in ((0, 0), (1, 0)) if (x + y) % 2 else ((0, 0),): put(im, x + dx, y + dy, CLEAR)
    return im


def bloom(im, x, y, petals, heart):
    for dx, dy, c in ((0, -1, petals[2]), (-1, 0, petals[2]), (1, 0, petals[1]), (0, 1, petals[0]), (0, 0, heart)): put(im, x + dx, y + dy, c)


def keter():
    # Crownwood here and there has cracked, and what is inside it is gold.
    trunk = grain(BONEW[1:6], 31, (2, 1, 2, 3, 2, 2, 1, 2, 3, 2, 2, 1, 2, 2, 3, 2), lens=(7, 9, 12, 16))
    for path in (((5, 14), (5, 15), (5, 0), (6, 1), (6, 2), (5, 3), (5, 4), (4, 5), (4, 6), (5, 7)), ((6, 3), (7, 4), (7, 5)), ((12, 6), (12, 7), (11, 8), (11, 9), (12, 10), (12, 11), (12, 12))):
        for k, (x, y) in enumerate(path):
            put(trunk, x, y, ramp('a8792c', 'd9a441', 'f2cb6a')[0 if k in (0, len(path) - 1) else 1 + (k % 4 == 2)])
    save('crownwood_log_gilt', trunk)
    # A bough's end, broken off clean: a stump with the splinters standing.
    save('splintered_crownwood', pick([
        '................', '.........a......', '...a.....ab.....', '...ab....ab.....', '...ab...aab..a..', '..aabb..abb..ab.', '..abbb..abbc.ab.', '..abbbc.abbc.abc',
        '..aabbc.abbccabc', '..aabbbaabbccbbc', '...aabbaabbcbbcc', '...aabbbabbbbbc.', '...aabbbabbbbbc.', '...aabbbbbbbbcc.', '...aabbbabbbbcc.', '...aabbbabbbbcc.'],
        {'a': BONEW[5], 'b': BONEW[3], 'c': BONEW[1]}))


def chokmah():
    twig = pick([
        '................', '........d.......', '.......dbd......', '........d.......', '........a.......', '...a....a....a..', '....a...a...a...', '....ab..a..ab...',
        '.....a..ab.a....', '.....ab.abab....', '......aaaab.....', '.......aabb.....', '........ab......', '.......aab......', '.......aabb.....', '.......aabb.....'],
        {'a': SILVER[4], 'b': SILVER[1], 'd': STAR[1]})
    put(twig, 8, 2, STAR[2]); put(twig, 7, 2, STAR[2])
    lit = shine([(x, y, STAR[1]) for x, y in ((8, 1), (9, 2), (8, 3), (3, 5), (13, 5))] + [(8, 2, STAR[2]), (7, 2, STAR[1])])
    save('star_twig', over(twig, lit)); save('star_twig_glow', lit)


def binah():
    # Black, furrowed and wet, and mossed where the damp stays.
    bark = grain(EBON[1:5], 219, (1, 0, 1, 2, 0, 1, 1, 0, 2, 1, 0, 1, 1, 2, 0, 1))
    for x, y, n in ((1, 6, 7), (6, 0, 6), (10, 9, 6), (14, 3, 7)): check(bark, EBON, x, y, n, EBON[4])
    rnd = random.Random(77)
    for x, top, n in ((2, 1, 5), (3, 0, 7), (4, 2, 6), (5, 4, 3), (8, 10, 5), (9, 8, 7), (10, 9, 4), (12, 15, 3), (13, 14, 4)):
        for d in range(n): put(bark, x, top + d, MOSS[2 if d == 0 else 0 if d == n - 1 else rnd.choice((0, 1, 1))])
    save('ebonwood_log_moss', bark)
    # A strip of grave linen, tied to the bough by somebody. It frays to its end.
    def strip(tail):
        im = canvas()
        for y in range(S):
            left = 5 + round(1.2 * math.sin(y * math.pi / 8)); right = left + 6
            if tail: right -= max(0, y - 8) * 2 // 3 if y < 14 else 5
            for x in range(left, right + 1):
                t = 1 if x == left else 0 if x == right else 3 if x == left + 2 else 2
                if (y * 5 + x * 3) % 11 == 0: t = max(0, t - 1)
                put(im, x, y, LINEN[t])
        for x, y in ((8, 3), (8, 4), (7, 11)): put(im, x, y, LINEN[0])
        if tail:
            for x, y in ((10, 9), (8, 13)): put(im, x, y, CLEAR)
        return im
    save('grave_cloth', strip(False)); save('grave_cloth_tail', strip(True))


def chesed():
    # Broad cool leaves, the only ones on the Tree that rain has ever fallen on.
    save('mercy_leaves', foliage(LEAF, 340))
    flowered = foliage(LEAF, 341)
    petals = ramp('86b0d8', 'c4def4', 'f0f8ff')
    for x, y in ((3, 4), (11, 2), (8, 9), (14, 12), (2, 13)): bloom(flowered, x, y, petals, ramp('f2cf62')[0])
    save('mercy_leaves_blossom', flowered)
    # A wild comb hung under a bough: bands of wax, a dark door, and honey standing at the foot of it.
    W = ramp('8a5518', 'b0741f', 'd0922c', 'e6b04a', 'f7d27c')
    nest = canvas()
    for y in range(S):
        for x in range(S): put(nest, x, y, W[(3, 2, 2, 1)[(y + (x // 5) % 2) % 4]] if (x * 7 + y * 3) % 13 else W[4 if y % 4 < 2 else 0])
    side = nest.copy()
    for x, y, c in ((7, 7, 0), (8, 7, 0), (7, 8, 0), (8, 8, 0), (6, 8, 0), (9, 8, 0), (7, 9, 0), (8, 9, 0)): put(side, x, y, ramp('2a1507')[0])
    for x in (6, 7, 8, 9): put(side, x, 6, W[4]); put(side, x, 10, W[0])
    full = side.copy()
    for x, n in ((2, 3), (3, 5), (4, 4), (5, 2), (9, 2), (10, 4), (11, 6), (12, 4), (13, 2)):
        for d in range(n): put(full, x, 15 - d, ramp('ffb52a', 'ffd86a', 'e08a12')[1 if d == n - 1 else 2 if d == 0 else 0])
    save('bough_nest', side); save('bough_nest_full', full); save('bough_nest_end', nest)


def gevurah():
    twig = pick([
        '................', '.......e........', '.......ed.......', '......ede....e..', '..e....d.....d..', '..de...cb...dc..', '...d...cb...cb..', '...cb..cb..cb...',
        '....cb.cbb.cb...', '....ccbcbbcbb...', '.....cccbbbb....', '......ccbbb.....', '......ccbbb.....', '......cccbb.....', '.....ccccbbb....', '.....ccccbbb....'],
        {'e': MOLTEN[3], 'd': MOLTEN[2], 'c': CHARRED[4], 'b': CHARRED[1]})
    lit = canvas()
    for y in range(S):
        for x in range(S):
            c = twig.getpixel((x, y))
            if c in MOLTEN: put(lit, x, y, c)
    for x, y in ((8, 9), (8, 10), (7, 13)): put(twig, x, y, MOLTEN[1]); put(lit, x, y, MOLTEN[1])
    save('ember_twig', twig); save('ember_twig_glow', lit)


def tiferet():
    # The boughs, carved along their length as a city would: two stems crossing, with a leaf in every eye.
    im = canvas(HEARTIN[2])
    base = grain(HEARTIN[1:4], 1044, (1,) * 16)
    im.paste(base)
    for y in range(S):
        for x, t in ((0, 0), (1, 4), (2, 1), (13, 4), (14, 1), (15, 0)): put(im, x, y, HEARTIN[t])
        for turn in (0, math.pi):
            x = round(7.5 + 3.6 * math.sin(y * math.pi / 8 + turn))
            put(im, x - 1, y, HEARTIN[4]); put(im, x, y, HEARTIN[4]); put(im, x + 1, y, HEARTIN[0])
    for cy in (4, 12):
        for dx, dy, t in ((0, -2, 4), (-1, -1, 4), (0, -1, 3), (1, -1, 0), (-1, 0, 4), (0, 0, 1), (1, 0, 0), (0, 1, 0)): put(im, 7 + dx, cy + dy, HEARTIN[t])
    save('carved_heartwood', im)
    # Mistletoe: a loose ball of forked twigs, paired leaves, white berries.
    G = ramp('5c6b2c', '7d8c3a', 'a3ad52', 'c6cb77')
    save('mistletoe', pick([
        '.......aa.......', '.......ab.......', '....c..ab..c....', '...ccb.ab.bcc...', '..c..bbabbb..c..', '.ddb..babb..bdd.', '..dcb.bab..bcd..', 'dd..bbwabwbb..dd',
        '.dcbb..ab..bbcd.', '..c..bbabbb..c..', '.dd.bwbabbwb.dd.', '..dcb..ab..bcd..', '....dc.ab.cd....', '...dd.cwwc.dd...', '.....dd..dd.....', '................'],
        {'a': G[0], 'b': G[1], 'c': G[2], 'd': G[3], 'w': (246, 246, 232, 255)}))


def netzach():
    # The bark hasn't been seen in an age. Leaves over leaves, a creeper's stem or two, and flowers open on it.
    def green(seed):
        im = foliage(LEAFN, seed, 40, False)
        for path in (((3, 0), (3, 1), (4, 2), (4, 3), (4, 4), (3, 5), (3, 6), (2, 7), (2, 8), (3, 9), (3, 10), (4, 11), (4, 12), (4, 13), (3, 14), (3, 15)), ((11, 5), (12, 6), (12, 7), (11, 8), (11, 9), (10, 10))):
            for k, (x, y) in enumerate(path):
                if k % 5 != 3: put(im, x, y, ramp('6b5a34', '8a7646')[k % 2]); put(im, x + 1, y, LEAFN[0])
        return im
    save('overgrown_laurelwood', green(1310))
    flowers = green(1311)
    for x, y in ((8, 3), (13, 10), (7, 13)): bloom(flowers, x, y, ramp('b23a4a', 'd65a62', 'f08a86'), ramp('f4d27a')[0])
    save('overgrown_laurelwood_red', flowers)
    flowers = green(1312)
    for x, y in ((9, 6), (5, 9), (13, 14)): bloom(flowers, x, y, ramp('b9b48e', 'dedabd', 'f8f5e4'), ramp('e6a93c')[0])
    save('overgrown_laurelwood_white', flowers)
    save('laurel_leaves', foliage(LEAFN[1:] + [LEAFN[5]], 1320))
    red = foliage(LEAFN[1:] + [LEAFN[5]], 1321)
    for x, y in ((4, 3), (12, 7), (6, 12)): bloom(red, x, y, ramp('b23a4a', 'd65a62', 'f08a86'), ramp('f4d27a')[0])
    save('laurel_leaves_bloom', red)
    # The fruit that hangs under them: a dusky skin with a flush on one side.
    F = ramp('4a1f3a', '6e2c4a', '95405a', 'bd5f66', 'e39a7c')
    skin = canvas()
    for y in range(S):
        for x in range(S):
            d = math.hypot((x % 8) - 2.5, (y % 8) - 2) + 0.35 * ((x * 3 + y * 5) % 3)
            put(skin, x, y, F[4 if d < 1.2 else 3 if d < 2.4 else 2 if d < 3.9 else 1 if d < 5.4 else 0])
    save('bough_fruit', skin)
    save('bough_fruit_stem', pick(['.......ab.......', '.......ab.......', '....cd.ab.......', '...ccddab.......', '....ccdabee.....', '......dabdee....', '.......ab.d.....', '.......ab.......'] + ['.' * 16] * 8,
                                  {'a': ramp('8a7646')[0], 'b': ramp('5c4b2a')[0], 'c': LEAFN[5], 'd': LEAFN[3], 'e': LEAFN[4]}))
    save('bough_fruit_item', pick([
        '................', '.........aa.....', '........ab.cc...', '........abccde..', '.....ooobcde....', '....ohhhooo.....', '...ohHHhhkko....', '...ohHhhhkko....',
        '..ohhhhhkkkso...', '..ohhhhkkkkso...', '..okhhkkkksso...', '..okkkkkksso....', '...okkkssso.....', '....oosooo......', '................', '................'],
        {'a': ramp('8a7646')[0], 'b': ramp('5c4b2a')[0], 'c': LEAFN[5], 'd': LEAFN[4], 'e': LEAFN[2], 'o': ramp('30122a')[0], 'h': F[3], 'H': F[4], 'k': F[2], 's': F[1]}))


def hod():
    bark = grain(HALLB[1:5], 1340, (0, 1, 1, 2, 1, 0, 1, 1, 2, 1, 0, 1, 2, 1, 1, 0))
    for x, y, n in ((2, 3, 6), (7, 10, 6), (12, 1, 7)): check(bark, HALLB, x, y, n, HALLB[4])
    save('hallwood_bark', bark)
    # A flat planed in the bark, and somebody's hand all down it.
    planed = bark.copy()
    for y in range(1, 15):
        inset = 1 if y in (1, 14) else 0
        for x in range(2 + inset, 14 - inset): put(planed, x, y, PLANE[1 + (x * 3 + y // 5) % 2 + (1 if (x + y * 2) % 9 == 0 else 0)])
        put(planed, 2 + inset, y, HALLB[0]); put(planed, 13 - inset, y, PLANE[3])
    for y, line in ((3, '##.###.##'), (5, '###.##.##.'), (7, '#.####.###'), (9, '###.#.###'), (11, '##.##')):
        for x, ch in enumerate(line):
            if ch == '#': put(planed, 3 + x + (y in (3, 9)), y, INK)
    for x, y in ((5, 4), (9, 6), (7, 8), (10, 10)): put(planed, x, y, INK)
    save('hallwood_bark_written', planed)
    save('hallwood_bark_top', ringed(ramp('6b4428', '855a36', '9c6c42', 'b48152', 'c9986a'), (0, 2, 3, 2, 3, 1, 2), (HALLB[1], HALLB[2], HALLB[0], HALLB[3]), (1, 0)))


def yesod():
    # Silver-grey, bleached like driftwood, with a line for every tide that has stood against it.
    def drift(seed):
        return grain(TIDE[1:5], seed, (1, 2, 1, 1, 2, 2, 1, 2, 1, 2, 2, 1, 1, 2, 1, 2), lens=(6, 8, 10, 14))
    bark = drift(1350)
    for x, y, n in ((3, 2, 5), (12, 9, 5)): check(bark, TIDE, x, y, n, TIDE[5])
    save('tidewood', bark)
    lined = drift(1351)
    for y, t in ((3, 0), (4, 5), (9, 1), (10, 4), (13, 1)):
        for x in range(S): put(lined, x, y + (1 if x % 16 in (5, 6, 7, 8) else 0), TIDE[t if (x * 7) % 11 else 1])
    save('tidewood_lined', lined)
    shells = drift(1352)
    for x in range(S):
        for y in range(S):
            if (x * 5 + y * 11) % 23 < 2: put(shells, x, y, ramp('56607a', '64707e')[(x + y) % 2])
    for x, y, big in ((2, 2, 1), (6, 4, 0), (10, 1, 1), (13, 5, 0), (4, 8, 1), (9, 7, 1), (1, 12, 0), (7, 12, 1), (12, 11, 1), (14, 14, 0), (4, 14, 0)):
        if big:
            for dx, dy, t in ((0, -1, 3), (1, -1, 3), (-1, 0, 3), (2, 0, 1), (-1, 1, 2), (2, 1, 1), (0, 2, 1), (1, 2, 0)): put(shells, x + dx, y + dy, CORAL[t])
            for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)): put(shells, x + dx, y + dy, ramp('2b2f45')[0] if dx + dy < 2 else ramp('454b66')[0])
        else:
            for dx, dy, t in ((0, -1, 3), (-1, 0, 2), (1, 0, 1), (0, 1, 0)): put(shells, x + dx, y + dy, CORAL[t])
            put(shells, x, y, ramp('2b2f45')[0])
    save('tidewood_barnacled', shells)
    save('tidewood_top', ringed(ramp('8c91a6', 'a2a7ba', 'b8bdcd', 'cdd1de', 'e4e7f0'), (1, 3, 2, 3, 2, 3, 1), (TIDE[2], TIDE[1], TIDE[0], TIDE[3]), (-1, 0)))
    save('coral_twig', pick([
        '.d....d......d..', '.dc...dc....dc..', '..c..d.c.d..c...', '..cb.c.cdc..c...', 'd..c.ccb.c.cb.d.', 'dc.cb.cb.cbc..d.', '.cb.c.c..cb..cb.', '..cbcbc.cb..cb..',
        '...ccbcccb.cb...', '....ccbccbcb....', '.....ccccbb.....', '......cccb......', '......cccb......', '......cccb......', '.....ccccbb.....', '.....cccccb.....'],
        {'b': CORAL[0], 'c': CORAL[2], 'd': CORAL[3]}))


def malkuth():
    # Root, not trunk: fibres twisted about each other, black with pitch, and wet with it.
    def root(seed):
        im = canvas()
        for y in range(S):
            for x in range(S):
                u = (x + 1.6 * math.sin(y * math.pi / 8 + seed)) % 16
                rope = u % 5.334
                t = 1 if rope < 1 else 4 if rope < 2 else 3 if rope < 3.2 else 2
                if (x * 7 + y * 5 + seed) % 13 == 0: t -= 1
                put(im, x, y, PITCHR[max(0, t)])
        return im
    plain = root(1)
    for x, y in ((4, 3), (4, 4), (9, 10), (9, 11)): put(plain, x, y, PITCHR[5])
    save('pitch_root', plain)
    seep = root(4)
    for x, top, n in ((3, 2, 9), (4, 1, 6), (10, 7, 8), (11, 8, 4)):
        for d in range(n): put(seep, x, top + d, PITCHR[0 if d < n - 2 else 1])
        put(seep, x, top + n - 2, ramp('8f86a0')[0])
    put(seep, 3, 4, PITCHR[5]); put(seep, 10, 9, PITCHR[5])
    save('pitch_root_seeping', seep)
    save('pitch_root_top', ringed(ramp('1b171f', '27222c', '342d3a', '433b4a', '574d60'), (0, 2, 1, 3, 1, 2, 1), (PITCHR[1], PITCHR[2], PITCHR[0], PITCHR[3]), (1, 1)))
    H = ramp('241d1a', '3c302a', '58483d', '7a6654')
    for name, tail in (('root_hair', False), ('root_hair_tail', True)):
        im = canvas()
        for x, ends, c, lean in ((3, 9, 1, 1), (5, 15, 2, -1), (8, 13, 3, 1), (10, 7, 1, 0), (12, 14, 2, -1)):
            for y in range(S):
                if tail and y > ends: continue
                put(im, x + (lean if y % 8 in (2, 3, 4, 5) else 0), y, H[c if (x + y) % 6 else c - 1])
        save(name, im)
    # Bracket fungus. Its caps are dull; the light is in the gills under them.
    F = ramp('4a3a2c', '6b543c', '8d714e', 'b39566')
    cap = canvas()
    for y in range(S):
        for x in range(S): put(cap, x, y, F[(y // 2 + (1 if (x * 3 + y) % 7 == 0 else 0)) % 4])
    save('lamp_fungus', cap)
    G = ramp('5fae8a', '8fd8a8', 'c8f6cf', 'f2ffe6')
    gill = canvas()
    for y in range(S):
        for x in range(S): put(gill, x, y, G[(2 if y % 5 else 3) if x % 2 else 1 if (x + y) % 6 else 0])
    save('lamp_fungus_gills', gill)
    save('lamp_fungus_item', pick([
        '................', '................', '.....aaaaa......', '...aabbcbbaa....', '..abbccccbbba...', '..aggghggghga...', '...agghgghga....', '.....aaaaa......',
        '........aaaaaa..', '......aabbccbba.', '.....abbccccbba.', '.....aghgghggga.', '......aghgghga..', '.......aaaaaa...', '................', '................'],
        {'a': F[0], 'b': F[2], 'c': F[3], 'g': G[2], 'h': G[0]}))


def wells():
    # The rope down a well: three dark hemp strands laid round each other, and where it stops they have come apart.
    H = ramp('241a12', '3b2b1c', '55402a', '6f5638', '8c7049')
    def laid(ends):
        im = canvas()
        for y in range(S):
            if ends and y > 9: break
            for x in range(6, 10):
                t = (3, 4, 2, 1)[x - 6]
                if (x + y) % 4 == 0: t = 0 if x > 6 else 1
                elif (x + y) % 4 == 1: t = min(4, t + 1)
                put(im, x, y, H[t])
        return im
    save('well_rope', laid(False))
    end = laid(True)
    for path, t in ((((6, 10), (5, 11), (5, 12), (4, 13)), 3), (((7, 10), (7, 11), (7, 12), (6, 13), (6, 14)), 4), (((8, 10), (8, 11), (9, 12), (9, 13), (9, 14), (10, 15)), 2), (((9, 10), (10, 11), (10, 12), (11, 13)), 1)):
        for x, y in path: put(end, x, y, H[t])
    for x in range(5, 11): put(end, x, 8, H[1 if x % 2 else 2]) if 5 < x < 10 else None
    save('well_rope_end', end)


if __name__ == '__main__':
    keter(); chokmah(); binah(); chesed(); gevurah(); tiferet(); netzach(); hod(); yesod(); malkuth(); wells()
    for name, im in ART.items(): im.save(OUT / f'{name}.png')
    print(f'{len(ART)} textures in {OUT}')
