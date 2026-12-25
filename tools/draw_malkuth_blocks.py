"""
Draws the blocks of Malkuth, the last floor (16x16). It is all seen by firelight, so the tones are middling and the shapes are plain.
Run from the repository: python3 tools/draw_malkuth_blocks.py
"""
import json, math, random, sys
from pathlib import Path
from PIL import Image
sys.path.insert(0, str(Path(__file__).parent))
from draw_abyss_blocks import (S, CLEAR, bond, boards, canvas, check, field, glass, grain, laid, lay, nudge, over, pick, put, ramp, ringed,
                               runs, scatter, stamp, step, stone)

OUT = Path('src/main/resources/assets/darktorch/textures/block/abyss')
ART, MOVING = {}, {}

KING = ramp('322a25', '463b34', '574a40', '65574b', '746457', '8c7a69')
KINGB = ramp('2c2521', '51453c', '66594d', '7a6b5c', '958371')
EARTH = ramp('1f1917', '342b27', '453a34', '54483f', '67594d', '9c8a76')
RUST = ramp('7c3d22', '94502d', 'a55d36', 'b46b41', 'c37b4e', 'd59567')
RUSTR = ramp('4e2417', '6c3521', '81432a', '935135', 'a56243', 'bd7b58')
FEN = ramp('26261a', '38371f', '46442a', '545236', '646142', '8d8b62')
MOSS = ramp('35381d', '484b27', '5a5d31', '6c6e3b', '81814a', 'a09c63')
CIT = ramp('6b5a2a', '8b773c', 'a08b4b', 'b29c5b', 'c4af6e', 'd9c78b')
TURF = ramp('86742e', 'a28f3c', 'b9a54c', 'ccb95f', 'ddcc78', 'eee09a')
OLIVE = ramp('2f2a22', '4d463a', '6a6151', '807663', '978c77', 'b0a68f')
OWOOD = ramp('4e3c22', '8a6d3f', 'a08250', 'b49663', 'c8ac79')
LEAF = ramp('343a26', '4c5538', '657049', '838d63', 'a9b18a')
MUD = ramp('513a28', '7c5c40', '94704f', 'a98360', 'c09b76')
PLASTER = ramp('8f7a5e', 'a89374', 'baa586', 'c9b698', 'd8c8ac')
OLD = ramp('4a4540', '69625a', '7f776d', '938a7f', 'a89f92', 'bfb6a8')
CLEAN = ramp('b9b6ae', 'd8d5cd', 'e6e3dc', 'f0eee8', 'faf9f5')
GILT = ramp('8a6426', 'b98d3c', 'dcb55c', 'f3dc94')
PITCH = ramp('100e11', '1a171c', '26222a', '37323c', '544d59', '877f8c')
FIRE = ramp('5a1608', 'a02c0c', 'dc5a16', 'ff9a34', 'ffdc86')
COAL = ramp('1a1310', '2a1d18', '3d2a21', '55382a')


def save(name, im):
    ART[name] = im


def flow(name, frames, ticks):
    im = Image.new('RGBA', (S, S * len(frames)))
    for k, f in enumerate(frames): im.paste(f, (0, S * k))
    ART[name] = im
    MOVING[name] = {'animation': {'frametime': ticks, 'interpolate': True}}


def crack(im, colours, path, light=None):
    """A line that wanders: dark, with its lower lip catching the light."""
    for x, y in path: put(im, x, y, colours[0])
    if light is not None:
        for x, y in path:
            if (x % S, (y + 1) % S) not in {(a % S, b % S) for a, b in path}: put(im, x, y + 1, colours[light])
    return im


def walk(x, y, moves):
    out = [(x, y)]
    for m in moves:
        x += {'r': 1, 'l': -1, 'e': 1, 'q': -1, 'c': 1, 'z': -1}.get(m, 0)
        y += {'d': 1, 'u': -1, 'e': -1, 'q': -1, 'c': 1, 'z': 1}.get(m, 0)
        out.append((x, y))
    return out


def rock():
    # Beds laid down one on another and tipped since: every run climbs a little to the right.
    im = runs(KING[1:5], 1101, (14, 38, 34, 14), (3, 4, 4, 5, 6), thick=8)
    tipped = canvas()
    for y in range(S):
        for x in range(S): put(tipped, x, y + (-1 if 5 <= x < 11 else 0), im.getpixel((x, y)))
    for x, y in ((1, 3), (9, 6), (4, 10), (12, 13)):
        for d in range(4): put(tipped, x + d, y - d // 2, KING[0 if d < 3 else 1]); put(tipped, x + d, y - d // 2 + 1, KING[4 if d else 3])
    save('kingdomstone', tipped)

    # Blocks a cart could hardly carry, their edges rubbed round by an age of weather.
    im = laid(KINGB, 1102, bond(16, 8, 8), lift=(0, 1), weights=(16, 66, 18), worn=0.45)
    for x, y in ((14, 0), (0, 0), (14, 6), (0, 6), (6, 8), (8, 8), (6, 14), (8, 14)): put(im, x, y, KINGB[1])
    for x, y in ((4, 3), (10, 4), (11, 11), (3, 12)): put(im, x, y, KINGB[1]); put(im, x, y + 1, KINGB[4])
    save('kingdomstone_bricks', im)
    broken = im.copy()
    crack(broken, KINGB, walk(4, 0, 'dcdrcdcddzdcd'), 4)
    crack(broken, KINGB, walk(13, 1, 'zdz'), 4)
    save('cracked_kingdomstone_bricks', broken)
    im = laid(KINGB, 1103, lambda x, y: (x // 16, y // 16), lift=(0,), weights=(18, 64, 18), worn=0.35)
    for x, y in ((14, 0), (0, 14), (14, 14), (0, 0)): put(im, x, y, KINGB[1])
    crack(im, KINGB[1:], walk(3, 14, 'uuee'), None)
    save('polished_kingdomstone', im)
    # A crown, worn almost flat: only its lower lip and three points still catch the light.
    im = im.copy()
    stamp(im, 2, 3, ('2....22....2', '24...244..24', '224..244.224', '22242222422.', '.2222222222.', '.2222222222.', '.4444444444.', '.1111111111.', '.2222222222.', '..44444444..'),
          {'1': KINGB[0], '2': KINGB[1], '4': KINGB[4]})
    save('chiseled_kingdomstone', im)

    for name, tones, seed in (('iron', ramp('6e4a36', 'a8765a', 'd8a684', 'f4d6bc'), 1), ('gold', ramp('7c5414', 'c08c24', 'f0c444', 'fff0a0'), 2), ('diamond', ramp('1c5a5c', '2f9c9a', '62e0d6', 'd6fffa'), 3)):
        im = tipped.copy()
        spots = {1: ((1, 1), (9, 3), (3, 8), (10, 11)), 2: ((8, 1), (1, 4), (9, 8), (2, 11)), 3: ((2, 2), (10, 5), (1, 9), (8, 12))}[seed]
        for i, (x, y) in enumerate(spots):
            shape = ('.011.', '02321', '12210', '.010.') if i % 2 else ('..0..', '0121.', '13220', '0210.')
            stamp(im, x, y, shape, {str(k): t for k, t in enumerate(tones)})
        save(f'kingdomstone_{name}_ore', im)


def ground():
    # Black earth, dried in plates. The cracks are lined with salt, so that a light finds them.
    seeds = scatter(1111, 7, 5.2)
    def plate(x, y):
        return min((min(abs(x % S - a), S - abs(x % S - a)) ** 2 + min(abs(y % S - b), S - abs(y % S - b)) ** 2, k) for k, (a, b) in enumerate(seeds))[1]
    im = runs(EARTH[1:4], 1112, (22, 50, 28), (2, 3, 3, 4), thick=8)
    for y in range(S):
        for x in range(S):
            here = plate(x, y)
            if plate(x + 1, y) != here or plate(x, y + 1) != here: put(im, x, y, EARTH[0])
            elif plate(x - 1, y) != here or plate(x, y - 1) != here: put(im, x, y, EARTH[4 if (x * 3 + y * 5) % 3 else 5 if (x + y) % 4 == 0 else 3])
    for x, y in scatter(1113, 3, 6): put(im, x, y, EARTH[5]); put(im, x + 1, y, EARTH[4]); put(im, x, y + 1, EARTH[1])
    save('black_earth', im)

    # Sand in long low ripples.
    im = canvas()
    rnd, base = random.Random(1121), runs(RUST[1:5], 1121, (10, 44, 36, 10), (3, 4, 5, 6), thick=8)
    for y in range(S):
        for x in range(S):
            put(im, x, y, base.getpixel((x, y)))
            at = (y + round(1.3 * math.sin((x + 2) * math.pi / 8))) % 8
            if at == 2: nudge(im, RUST, x, y, 1)
            if at == 3: nudge(im, RUST, x, y, -1)
    for x, y in scatter(1122, 4, 6): put(im, x, y, RUST[0])
    save('russet_sand', im)
    # Rock in flat bands, a hard one standing out over each soft one.
    im = canvas()
    base = runs(RUSTR[1:5], 1123, (16, 40, 32, 12), (4, 5, 6, 8), thick=5)
    band = [3, 1, 0, 0, -1, -2, 1, 0, 0, -2, 2, 0, 0, 0, -1, -3]
    for y in range(S):
        for x in range(S):
            k = band[(y + (1 if 6 <= x < 12 else 0)) % S]
            put(im, x, y, step(RUSTR, base.getpixel((x, y)), k if abs(k) < 3 else k // 3 * 2))
    save('russet_rock', im)

    im = runs(FEN[1:5], 1131, (18, 42, 30, 10), (3, 4, 5, 6), thick=12)
    for x, y, n in ((2, 3, 5), (10, 7, 4), (4, 11, 6), (13, 14, 4)):  # wet: a flat shine lies in each hollow
        for d in range(n): put(im, x + d, y, FEN[5 if 0 < d < n - 1 else 4]); put(im, x + d, y + 1, FEN[0])
    save('fen_mud', im)
    im = lay(MOSS[:5], field(1132, ((4, 4, 0.7), (8, 8, 1.0), (16, 16, 0.6))), (8, 24, 34, 24, 10))
    for x, y in scatter(1133, 9, 4): put(im, x, y, MOSS[5]); put(im, x + 1, y + 1, MOSS[1])
    for x, y in ((3, 6), (12, 12)): put(im, x, y, FEN[2]); put(im, x + 1, y, FEN[1]); put(im, x, y + 1, FEN[1])
    save('fen_moss', im)

    im = runs(CIT[1:5], 1141, (12, 40, 36, 12), (2, 3, 4, 5), thick=10)
    for x, y in ((2, 3), (10, 10)):
        crack(im, CIT, walk(x, y, 'rrcrc'), 4)
    save('citrine_rock', im)
    # Turf combed by a wind that has only ever blown one way: strokes that all lean down to the right.
    im = canvas()
    rnd = random.Random(1142)
    for y in range(S):
        for x in range(S): put(im, x, y, TURF[2])
    for k in range(46):
        x, y, n, t = rnd.randrange(S), rnd.randrange(S), rnd.choice((3, 4, 5)), rnd.choice((1, 1, 2, 3, 3, 4))
        for d in range(n): put(im, x + d, y + d // 2, TURF[min(5, t + (1 if d == n - 1 and t > 2 else 0))])
    for x, y in scatter(1143, 5, 5): put(im, x, y, TURF[0]); put(im, x + 1, y, TURF[1])
    save('citrine_turf', im)
    side = ART['citrine_rock'].copy()
    deep = (3, 4, 3, 5, 4, 3, 3, 4, 6, 5, 3, 4, 3, 5, 4, 4)
    for x in range(S):
        for y in range(deep[x]): put(side, x, y, TURF[4 if y == 0 else 3 if y < deep[x] - 2 else 2 if (x + y) % 3 else 4])
        put(side, x, deep[x] - 1, TURF[1]); put(side, x, deep[x], CIT[0])
    save('citrine_turf_side', side)


def rivers():
    # Pitch creeps in ropes. Each rope bows out the way it is going, so a standing picture of it already says which way that is.
    ropes = ((0, 5), (6, 3), (11, 4))
    def picture(turn, fire=None):
        im, glow = canvas(), canvas()
        for y in range(S):
            for x in range(S):
                bow = ((x - 7.5) / 7.5) ** 2 * 3.6
                at = (y + turn - bow) % S
                k = max((r for r in range(3) if ropes[r][0] <= at), default=0)
                into = at - ropes[k][0]
                t = 5 if into < 1 and k == 0 else 4 if into < 1 else 3 if into < 2 else 2 if into < 3.4 else 1
                if abs(x - 7.5) > 5.5 and t > 2: t -= 1
                if into >= (5, 4, 4)[k] - 0.6: t = 0
                put(im, x, y, PITCH[t])
                if fire is not None and into > (2.8, 2.2, 2.6)[k]:
                    heat = fire[y][x] + (into - 3) * 0.22
                    if heat > 0.86:
                        c = FIRE[min(4, int((heat - 0.86) * 9))]
                        put(im, x, y, c); put(glow, x, y, c)
        return im, glow
    flow('pitch', [picture(k)[0] for k in range(S)], 5)
    # The fire keeps its place in the hollows and flickers there.
    a, b = field(1151, ((4, 4, 1.0), (8, 8, 0.4))), field(1152, ((4, 4, 1.0), (8, 8, 0.4)))
    shown, glows = [], []
    for k in range(S):
        w = 0.5 + 0.5 * math.sin(k * math.pi / 8)
        heat = [[(a[(y + k) % S][x] * w + b[(y + k) % S][x] * (1 - w)) / 1.4 for x in range(S)] for y in range(S)]
        im, glow = picture(k, heat)
        shown.append(im); glows.append(glow)
    flow('burning_pitch', shown, 5); flow('burning_pitch_glow', glows, 5)


def olives():
    # An old olive's trunk is a rope of separate stems, twisted round each other.
    im = canvas()
    for y in range(S):
        for x in range(S):
            a = (x + y * 0.5 + 0.9 * math.sin(y * math.pi / 8)) % 8
            put(im, x, y, OLIVE[(4, 5, 4, 3, 3, 2, 1, 0)[int(a)]])
    rnd = random.Random(1161)
    for _ in range(34): nudge(im, OLIVE, rnd.randrange(S), rnd.randrange(S), rnd.choice((-1, -1, 1)))
    stamp(im, 9, 5, ('.32.', '3001', '4002', '.45.'), {str(k): c for k, c in enumerate(OLIVE)})
    save('olive_log', im)
    top = ringed(OWOOD, (0, 3, 2, 4, 2, 3, 1), OLIVE[1:4], squash=(-2.2, 1.6), marks=((10, 3, OWOOD[0]), (11, 4, OWOOD[0]), (12, 4, OWOOD[0]), (3, 11, OWOOD[0]), (3, 12, OWOOD[1])))
    save('olive_log_top', top)
    im = boards(OWOOD, 1162, ((0, 4), (5, 8), (9, 13), (14, 15)), (11, 4, 13, None), (2, 1, 2, 1))
    for path in (walk(2, 2, 'rrcrre'), walk(6, 11, 'rrercr')):  # its dark figure runs across the boards
        for x, y in path: put(im, x, y, OWOOD[1])
    save('olive_planks', im)
    im = canvas()
    rnd = random.Random(1163)
    for x, y in scatter(1163, 34, 2.1):
        t, lean = rnd.choice((1, 2, 2, 3, 3)), rnd.choice((1, -1))
        for d in range(3): put(im, x + d * lean, y + d, LEAF[max(0, min(4, t + (1 if d == 0 else -1 if d == 2 else 0)))])
    for x, y in ((4, 9), (12, 3)): put(im, x, y, ramp('2b2230')[0]); put(im, x, y - 1, ramp('5d4a66')[0])
    for path in (walk(1, 13, 'eerere'), walk(9, 8, 'eer')):
        for x, y in path: put(im, x, y, OLIVE[1])
    save('olive_leaves', im)


def stem(im, x, y, moves, tones):
    """From the root up. tones: root to tip."""
    path = walk(x, y, moves)
    for k, (a, b) in enumerate(path):
        if 0 <= a < S and 0 <= b < S: im.putpixel((a, b), tones[min(len(tones) - 1, k * len(tones) // len(path))])
    return path


def plants():
    dry = ramp('33261f', '4c3a2e', '6a5341', '8a7059', 'ab8f73')
    im = canvas()
    # Long bare canes that arch over and root again, with a thorn at every joint.
    canes = ((3, 15, 'ueuueeueerrccrcd', 0), (12, 15, 'uuquuqquqqlqll', 1), (8, 15, 'uueuuueueue', 1), (6, 15, 'uquuqqulqz', 0))
    for x, y, moves, lift in canes:
        path = stem(im, x, y, moves, dry[lift:4 + (lift and 1)])
        for k, (a, b) in enumerate(path[2:-1:3]):
            way = 1 if k % 2 else -1
            if 0 <= a + way < S and 0 < b and im.getpixel((a + way, b - 1))[3] == 0:
                im.putpixel((a + way, b - 1), dry[4])
    for x, y in ((14, 6), (1, 4), (13, 2)): im.putpixel((x, y), ramp('a83a28')[0])
    save('edom_thorn', im)

    green = ramp('2c3318', '435024', '5d6d30', '7f8d45', 'a9b268')
    im = pick(['.......34.......', '......3443......', '.......23...4...', '....43.23.343...', '.3...4323432....', '..343.223...3...', '...2233232344.4.', '4....2.12.2.343.', '3443...12.322...', '.22343.1223.....', '..1.2331132.....', '......211..343..', '.343...11.332...', '..22331112211...', '.....2.11.1.....', '.......01.......'],
              {str(k): c for k, c in enumerate(green)})
    for x, y in ((6, 4), (9, 6), (6, 8), (9, 9)): im.putpixel((x, y), ramp('c9b98a')[0])
    save('edom_nettle', im)

    reed, head = ramp('33351b', '4c4f26', '6a6d36', '8c8c4c', 'b0ab6c'), ramp('3a2416', '5a3a22', '7d5534')
    im = canvas()
    for x, moves in ((2, 'uuuuuuuuuueu'), (5, 'uuuuuuuuuuuuuu'), (8, 'uuuuuuuuquu'), (10, 'uuuuuuuuuuuuu'), (13, 'uuuuuuueue'), (7, 'uuuuuquq'), (12, 'uuuuuuuuuuuq')):
        stem(im, x, 15, moves, reed[x % 2:4 + x % 2])
    for x, y in ((5, 1), (10, 2)):
        for d in range(5): im.putpixel((x, y + d), head[1]); im.putpixel((x + 1, y + d), head[0 if d == 4 else 2 if d < 2 else 1])
    save('fen_reeds', im)

    im = canvas()
    for x, moves in ((1, 'uuueueer'), (3, 'uuuuueueerr'), (5, 'uueueer'), (6, 'uuuuuueueerr'), (8, 'uuueeer'), (9, 'uuuuueeer'), (11, 'uueer'), (12, 'uuuuee'), (4, 'uuueer')):
        path = stem(im, x, 15, moves, TURF[x % 2:5 + x % 2])
    save('citrine_grass', im)

    bone = ramp('6e3b25', '9a6a4a', 'c4a07c', 'dcc4a2', 'f0e2c8')
    im = canvas()
    for x, moves in ((3, 'uuquuuq'), (5, 'uuuuuuuquu'), (8, 'uuuueuuuuue'), (10, 'uuuuueue'), (12, 'uueuue')):
        path = stem(im, x, 15, moves, bone)
        a, b = path[-1]
        for i, j in ((-1, 1), (1, 1), (0, -1)):  # each ends in a dry little claw
            if 0 <= a + i < S and 0 <= b + j < S: im.putpixel((a + i, b + j), bone[3])
    save('russet_bone_grass', im)


def camps():
    im = laid(MUD, 1181, bond(8, 4, 4), lift=(0, 0, 1, -1), weights=(14, 68, 18), worn=0.4)
    for x, y in scatter(1182, 7, 4): put(im, x, y, MUD[4]); put(im, x + 1, y, MUD[4])  # chopped straw
    save('fire_temple_brick', im)
    im = runs(PLASTER[1:4], 1183, (18, 58, 24), (4, 5, 6, 8), thick=10)
    for path in (walk(2, 0, 'dcdcd'), walk(11, 8, 'zdzdd')):
        for x, y in path: put(im, x, y, PLASTER[0]); nudge(im, PLASTER, x + 1, y, 1)
    save('fire_temple_plaster', im)
    sooty = canvas()
    haze = field(1184, ((4, 2, 1.0), (8, 4, 0.5)))
    for y in range(S):
        for x in range(S):
            k = 0.36 + 0.26 * haze[y][x] / 1.5
            put(sooty, x, y, tuple(int(c * k + d * (0.10)) for c, d in zip(im.getpixel((x, y))[:3], (60, 40, 30))) + (255,))
    # As few tones as the clean one has.
    small = sooty.convert('RGB').quantize(7).convert('RGBA')
    save('fire_temple_plaster_sooty', small)

    im = laid(OLD, 1185, lambda x, y: (x // 16, y // 16), lift=(0,), weights=(20, 60, 20), worn=0.3)
    for x in range(S):
        for y, t in ((0, 4), (1, 3), (2, 3), (3, 1), (4, 0)): put(im, x, y, OLD[t])
        for y, t in ((13, 0), (14, 3), (15, 1)): put(im, x, y, OLD[t])
    for x in range(S):  # tongues of flame cut round it, lit on their right side
        high = (1, 2, 4, 6, 4, 2, 1, 0)[x % 8]
        for y in range(12 - high, 12): put(im, x, y, OLD[1])
        put(im, x, 11 - high, OLD[4 if x % 8 > 3 else 0]); put(im, x, 12, OLD[4])
    save('fire_bowl', im)
    im = lay(COAL, field(1186, ((5, 5, 1.0), (8, 8, 0.8))), (26, 34, 26, 14))
    for x, y in scatter(1187, 9, 3.4):
        put(im, x, y, FIRE[3]); put(im, x + 1, y, FIRE[2]); put(im, x, y + 1, FIRE[1])
    for i in range(S):
        for d, t in ((0, 4), (1, 3)):
            for x, y in ((i, d), (d, i), (i, 15 - d), (15 - d, i)): put(im, x, y, OLD[t if x <= y or d == 0 and y == 0 else t - 1])
    for i in range(2, 14): put(im, i, 2, OLD[0]); put(im, 2, i, OLD[0])
    save('fire_bowl_top', im)


def altar():
    # Unhewn: "thou shalt not build it of hewn stone". Nothing on it is straight.
    im = stone(OLD, 1191, lens=(2, 3, 4, 5), weights=(16, 40, 32, 12), pits=6)
    for x, y in ((1, 4), (8, 9), (4, 13), (12, 2)): crack(im, OLD, walk(x, y, 'rrcr'), 5)
    save('offering_stone', im)
    im = im.copy()
    for y in range(S):
        for x in range(S):
            d = math.hypot(x - 7.6, (y - 7.6) * 1.05)
            if d < 4.6: put(im, x, y, OLD[0] if d > 3.6 and x + y < 15 else OLD[4] if d > 3.6 else OLD[2 if x + y > 17 else 1])
            elif d < 5.5: put(im, x, y, OLD[3] if x + y < 15 else OLD[1])
    for x, y in ((6, 7), (8, 8), (7, 9)): put(im, x, y, OLD[0])  # old soot, where the lamp stood
    save('offering_stone_top', im)

    im = runs(CLEAN[2:5], 1192, (12, 70, 18), (5, 6, 8), thick=6)
    for path in (walk(0, 3, 'rrcrrcrrrcrrrrr'), walk(6, 12, 'rrrerrr')):
        for x, y in path: put(im, x, y, CLEAN[1])
    for i in range(S): put(im, i, 15, CLEAN[1]); put(im, 15, i, CLEAN[1])
    save('clean_marble', im)
    im = im.copy()
    for x in range(S):
        for y, c in ((3, CLEAN[1]), (4, GILT[2]), (5, GILT[1]), (6, CLEAN[1]), (12, CLEAN[1]), (13, GILT[2])): put(im, x, y, c)
        put(im, x, 4, GILT[3 if x % 8 == 2 else 2])
    for c in (3, 11): stamp(im, c - 1, 8, ('.1.', '132', '.2.'), {'1': GILT[1], '2': GILT[2], '3': GILT[3]})
    save('clean_marble_trim', im)


def door():
    """The way to the garden: two leaves of cedar with one tree carved over both, and nothing to open them by. 3 blocks by 6, cut into its squares."""
    W, H = 48, 96
    cedar = ramp('24130c', '3b2115', '512f1e', '663e28', '7d5036', '9a6a4a')
    gold = ramp('4e3316', '7d5723', 'ac8038', 'd3ab5a', 'f0d48c')
    im = Image.new('RGBA', (W, H))
    rnd = random.Random(1201)
    for x in range(W):
        y = 0
        tone = 2 + (x % 8 in (1, 2, 5)) - (x % 8 == 7)
        while y < H:
            n = rnd.choice((7, 9, 12, 15))
            t = max(1, min(4, tone + rnd.choice((0, 0, 0, 1, -1))))
            for d in range(n):
                if y + d < H: im.putpixel((x, y + d), cedar[t])
            y += n
    for y in range(H):
        im.putpixel((23, y), cedar[0]); im.putpixel((24, y), cedar[0]); im.putpixel((22, y), cedar[1]); im.putpixel((25, y), cedar[5])
        for x in (7, 15, 31, 39): im.putpixel((x, y), cedar[0]); im.putpixel((x + 1, y), cedar[4])
    relief = {}
    def line(x, y, tx, ty, wide):
        n = int(max(abs(tx - x), abs(ty - y)) * 2) + 1
        for k in range(n + 1):
            a, b, w = x + (tx - x) * k / n, y + (ty - y) * k / n, wide * (1 - 0.5 * k / n)
            for i in range(-4, 5):
                for j in range(-4, 5):
                    if math.hypot(i, j) <= w: relief[round(a) + i, round(b) + j] = 'wood'
    def grow(x, y, angle, long, wide, deep):
        tx, ty = x + math.cos(angle) * long, y + math.sin(angle) * long
        line(x, y, tx, ty, wide)
        if deep == 0:
            for k in range(6):
                a = angle + (k - 2.5) * 0.75
                for d in (2, 3, 4, 5): relief.setdefault((round(tx + math.cos(a) * d), round(ty + math.sin(a) * d)), 'leaf')
            return
        for turn in (-0.62, 0.62) if deep < 4 else (-0.85, -0.05, 0.85):
            grow(tx, ty, angle + turn * (0.9 + 0.08 * deep), long * 0.76, wide * 0.68, deep - 1)
    grow(23.5, 78, -math.pi / 2, 21, 3.0, 4)
    for side in (-1, 1):
        for a, l in ((0.5, 13), (1.0, 12), (0.12, 15)): line(23.5 + side, 77, 23.5 + side * (1 + math.cos(a) * l), 77 + math.sin(a) * l, 1.7)
    relief = {(x, y): v for (x, y), v in relief.items() if 2 <= x < 46 and 4 <= y < 92}
    for (x, y), v in relief.items():
        lit, shade = (x - 1, y - 1) not in relief, (x + 1, y + 1) not in relief
        im.putpixel((x, y), gold[4 if lit and v == 'leaf' else 3 if lit else 1 if shade else 2])
    for (x, y) in relief:
        if (x + 1, y + 1) not in relief and x + 1 < W and y + 1 < H: im.putpixel((x + 1, y + 1), cedar[0])
    for y in range(H):  # the seam runs through the tree as well
        im.putpixel((23, y), cedar[0]); im.putpixel((24, y), cedar[0] if (24, y) not in relief else gold[1])
    for i in range(W):
        for y, t in ((0, 1), (1, 3), (2, 2), (93, 3), (94, 2), (95, 0)): im.putpixel((i, y), gold[t])
    for y in range(H):
        for x, t in ((0, 1), (1, 3), (46, 2), (47, 0)): im.putpixel((x, y), gold[t])
    im.save('/tmp/door.png') if Path('/tmp').exists() and '--look' in sys.argv else None
    for row in range(6):
        for column in range(3): save(f'shut_door_leaf_{row * 3 + column}', im.crop((column * S, row * S, column * S + S, row * S + S)))
    im = laid(OLD, 1202, lambda x, y: (x // 16, y // 8), lift=(0,), weights=(16, 66, 18), worn=0.2)
    for y in range(S):  # wings folded one on another, all the way up
        for x in range(S):
            a = (y - abs(x - 7.5) * 0.7) % 8
            if 2 <= x <= 13: put(im, x, y, OLD[(5, 4, 3, 3, 2, 2, 1, 0)[int(a)]] if x != 7 or a > 5 else OLD[4])
        put(im, 1, y, OLD[0]); put(im, 14, y, OLD[1])
    save('shut_door_frame', im)


def torch():
    im = canvas()
    wood = ramp('3c2f1c', '5c4a2e', '7b6540')
    for y in range(8, 16): im.putpixel((7, y), wood[1 if y % 3 else 0]); im.putpixel((8, y), wood[2 if y % 4 else 1])
    for x, y, c in ((7, 6, '3a3634'), (8, 6, '56504c'), (7, 7, '1c1918'), (8, 7, '2a2523'), (7, 8, '2b211a'), (8, 8, '3a2d22')): im.putpixel((x, y), ramp(c)[0])
    save('spent_torch', im)


if __name__ == '__main__':
    rock(); ground(); rivers(); olives(); plants(); camps(); altar(); door(); torch()
    for name, im in ART.items(): im.save(OUT / f'{name}.png')
    for name, meta in MOVING.items(): (OUT / f'{name}.png.mcmeta').write_text(json.dumps(meta, indent=2) + '\n')
    print(f'{len(ART)} textures in {OUT}')
