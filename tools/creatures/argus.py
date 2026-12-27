"""Argus: a heavy, tired herdsman with eyes everywhere but where a face would be. The eyes of each side of him are parts of their own over shut lids in the
same places, so the fight can put him to sleep a side at a time: eyes_front, eyes_left, eyes_right, eyes_back, eyes_crown, and the same with the name of
whatever else they're on after it."""
import math

from limbs import Limbs, smooth
from sculpt import *

SKIN = hexes('2e2528 4a3b3c 685350 866c64 a4887c c0a698')
LID = hexes('2a1c22 4a3238 6e4e50 946e6a')
WOOL = hexes('45413f 67615b 8b847a aca593 ccc5b0 e4dfcc')
CLOTH = hexes('1c1e28 2c303e 404656 5a6072')
WOOD = hexes('241a14 3c2c20 574230 755c42 96785a')
BRONZE = hexes('2a2014 4c3a20 7a5e30 a8864a')
flesh = skin(SKIN, base=2.7, rough=.8)
fleece = fur(WOOL, base=2.9, shag=1.7, ragged=3)

CELL = 6, 5


# The great ones, which are those to count from a way off: where the corner of each is, by what it's on.
GREAT = {('head', 0, 'front'): (5, 1), ('head', 0, 'left'): (1, 6), ('head', 0, 'right'): (5, 5), ('chest', 0, 'front'): (1, 5), ('chest', 0, 'back'): (12, 6), ('chest', 1, 'back'): (2, 1), ('arm_left', 0, 'left'): (0, 3), ('arm_right', 0, 'right'): (1, 3)}
STARES, SWOLLEN = ['..kkkk..', '.kwwwwk.', 'kwwwwwwk', '.kwwwwk.', '.llllll.'], ['.mmmmmm.', 'mlllllll', 'kkkkkkkk', 'dkkkkkkd', '.mddddm.']


def great(p, margin=0):
    """The same, of eight by five, for a great one."""
    at = GREAT.get((*WHOSE[p.box['at']], p.face))
    if not at: return None
    x, y = p.x - at[0], p.y - at[1]
    return (x, y) if -margin <= x < 8 + margin and -margin <= y < 5 + margin else None


def eye(p):
    """Which pixel of an eye this is, if there's one here: (across, down), of four by three."""
    if great(p, 1): return None
    row = (p.y - 1) // CELL[1]
    along = max(0, (p.w - 4) // CELL[0]) * CELL[0] + 4
    if p.w < 4 or p.h < 4: return None
    off = (p.w - along) // 2 + (3 if row % 2 and p.w - along >= 2 or row % 2 and along > 9 else 0)
    x, y = p.x - off, (p.y - 1) % CELL[1]
    if y > 2 or p.y - 1 < 0 or (row + 1) * CELL[1] - 1 > p.h: return None
    k = x // CELL[0]
    if x < 0 or x % CELL[0] > 3 or off + k * CELL[0] + 4 > p.w: return None
    # A few of the places have none.
    if (k * 7 + row * 5 + sum(map(ord, WHOSE[p.box['at']][0])) * 3) % 11 == 0: return None
    return x % CELL[0], y


SHUT = ['mmmm', 'kddk', 'lllm']
OPEN = ['kddk', 'wypw', 'llll']
TONE = {'m': LID[2], 'k': LID[0], 'd': LID[1], 'l': LID[3], 'w': (226, 214, 190), 'y': (255, 206, 108), 'p': (26, 16, 24)}


def lids(base, faces):
    def at(p):
        g = great(p) if p.face in faces else None
        if g and SWOLLEN[g[1]][g[0]] != '.': return TONE[SWOLLEN[g[1]][g[0]]]
        e = eye(p) if p.face in faces else None
        return TONE[SHUT[e[1]][e[0]]] if e else base(p)
    return at


def awake(faces):
    def at(p):
        g, e = (great(p), eye(p)) if p.face in faces else (None, None)
        if not g and not e: return None
        c = STARES[g[1]][g[0]] if g else OPEN[e[1]][e[0]]
        if c == '.': return None
        return (TONE[c], True) if c in 'wy' else TONE[c]
    return at


s = Sculpt('Argus', 'binah/argus', seed=85, note='His eyes sleep in shifts.')


def eyed(part, box, faces, base=flesh):
    """A box with eyes on some of its sides: {side: field}. Gives the box, and hangs the open ones over it afterwards."""
    todo.append((part, box, faces))
    # The open ones and the shut lids under them have to agree about which places have none.
    WHOSE[box[:3]] = part, sum(1 for t in todo if t[0] == part) - 1
    return (*box, lids(base, faces))


todo, WHOSE = [], {}
ALL = {'front': 'front', 'left': 'left', 'right': 'right', 'back': 'back', 'top': 'crown'}
s.part('body', None, (0, -6, 0), (-9, -6, -5.5, 18, 10, 11, flesh), (-10, -1, -6.5, 20, 15, 13, fleece), (-9.6, -3.4, -6.2, 19.2, 3, 12.4, cloth(WOOD, folds=.3)), (-1.5, -4, -7, 3, 4, 1.4, metal(BRONZE)))
s.part('chest', 'body', (0, -5, 0), eyed('chest', (-11, -19, -6, 22, 14, 13), {'front': 'front', 'back': 'back', 'left': 'left', 'right': 'right'}), eyed('chest', (-9.5, -6, -6.4, 19, 7, 12), {'front': 'front', 'back': 'back'}), (-8, -21, -4, 16, 3, 10, flesh))
# His fleece goes over the one shoulder and under the other arm.
s.part('mantle', 'chest', (0, 0, 0), (1.5, -20.6, -6.8, 10.5, 6, 14.8, fleece), (-12, -8, -6.9, 14, 6, 14.6, fleece), rot=(0, 0, 0))
s.part('sash', 'chest', (0, -11, 0), (-14.6, -2.6, -6.6, 27, 5.4, 14, fur(WOOL, base=2.5, shag=1.6, ragged=2)), rot=(0, 0, -41))
s.part('neck', 'chest', (0, -19, -1), eyed('neck', (-4.5, -4, -4.5, 9, 6, 9), {'front': 'front', 'left': 'left', 'right': 'right', 'back': 'back'}))
s.part('head', 'neck', (0, -3, -.5), eyed('head', (-7, -14, -7, 14, 14, 14), ALL), (-7.8, -9, -2, 1, 5, 4, skin(SKIN, base=2)), (6.8, -9, -2, 1, 5, 4, skin(SKIN, base=2)), (-5, -1.4, -7.6, 10, 2.4, 8, flesh))
for q, k in (('left', 1), ('right', -1)):
    side = {q: q, 'front': 'front', 'back': 'back'}
    s.part(f'arm_{q}', 'chest', (12.5 * k, -16, 0), eyed(f'arm_{q}', (-3 if k > 0 else -5, -4, -4.5, 8, 15, 9), {**side, 'top': 'crown'}))
    s.part(f'fore_{q}', f'arm_{q}', (k, 13, 0), eyed(f'fore_{q}', (-3.5, -2, -3.8, 7, 13, 7.6), side), (-4, 9, -4.2, 8, 4, 8.4, cloth(WOOD, folds=.4)))
    s.part(f'hand_{q}', f'fore_{q}', (0, 13, 0), (-3, -1, -3.5, 6, 6, 7, flesh), (-1.2 if k > 0 else -1.8, 0, -5, 3, 3, 3, flesh))
    s.part(f'thigh_{q}', 'body', (5 * k, 3, 0), (-4, 0, -4, 8, 13, 8, flesh), (-4.6, -1, -4.8, 9.2, 9, 9.6, fur(WOOL, base=2.3, shag=1.5, ragged=4)))
    s.part(f'shin_{q}', f'thigh_{q}', (0, 12, 0), (-3.4, -1, -3.6, 7, 13, 7, flesh), (-3.8, 4, -4, 7.8, 7, 7.8, cloth(CLOTH, folds=.5)))
    s.part(f'foot_{q}', f'shin_{q}', (0, 12, 0), (-4, 0, -7, 8, 3, 11, skin(SKIN, base=2)))
made = {}
for i, (part, box, faces) in enumerate(todo):
    for field in dict.fromkeys(faces.values()):
        made.setdefault((field, part), []).append((*box, awake([f for f, to in faces.items() if to == field]), {'grow': .15}))
# The great ones stand out from him: a ball that bulges, a heavy brow over it and a bag under. Brow and bag are there asleep and awake.
BALL = ['.wyyw.', 'wyppyw', 'wyppyw', '.wyyw.']


def bulge(p):
    if p.face not in ('front', 'left', 'right', 'back') or (p.w, p.h) != (6, 4): return TONE['w']
    c = BALL[p.y][p.x]
    return TONE['k'] if c == '.' else (TONE[c], True) if c in 'wy' else TONE[c]


for (part, box, face), (ex, ey) in GREAT.items():
    (x, y, z, w, h, d), faces = [(b[:6], f) for q, b, f in todo if q == part][box]

    def out(across, down, wide, high, thick, sink=.5):
        """A box standing out of that side of him, by where it is on the side as one looks at it."""
        top = y + down
        if face == 'front': return x + across, top, z - thick + sink, wide, high, thick
        if face == 'back': return x + w - across - wide, top, z + d - sink, wide, high, thick
        if face == 'left': return x + w - sink, top, z + across, thick, high, wide
        return x - thick + sink, top, z + d - across - wide, thick, high, wide
    s.part(f'brow_{part}_{box}_{face}', part, (0, 0, 0), (*out(ex - .5, ey - 1, 9, 2, 2.2), skin(SKIN, base=3.4, rough=.6)), (*out(ex + .5, ey + 4, 7, 1.4, 1.5), skin(LID + [SKIN[4]], base=2.6, rough=.5)))
    made[(faces[face], part)].append((*out(ex + 1, ey + .4, 6, 4, 1.4), bulge))
for (field, part), boxes in made.items(): s.part(f'eyes_{field}' if part == 'head' else f'eyes_{field}_{part}', part, (0, 0, 0), *boxes)
staff = wood(WOOD, base=2.6)
s.part('crook', 'hand_right', (0, 2.5, -1), (-1, -44, -1, 2, 74, 2, staff), (-1, -47, -8, 2, 3, 9, wood(WOOD, along='z', base=3)), (-1, -46, -10, 2, 9, 2.4, staff), (-1, -39, -8.4, 2, 2, 4, staff), (-1.3, -34, -1.3, 2.6, 3, 2.6, metal(BRONZE)), (-1.3, 27, -1.3, 2.6, 3, 2.6, metal(BRONZE)))
s.part('clapper', 'crook', (0, -37, -7), (-.4, 0, -.4, .8, 3, .8, flat(BRONZE[2])), (-2.5, 3, -2, 5, 7, 4, wood(WOOD, base=3.2)), (-3, 4, -.7, 1, 5, 1.4, flat(WOOD[1])), (2, 4, -.7, 1, 5, 1.4, flat(WOOD[1])), (-.6, 9, -.6, 1.2, 3, 1.2, flat(BRONZE[3])))

R = Limbs(s, {
    'left': ('arm_left', 'fore_left', 'hand_left', 13, 13, (1, -.4, -.8), False), 'right': ('arm_right', 'fore_right', 'hand_right', 13, 13, (-1, -.4, -.8), True),
    'leg_left': ('thigh_left', 'shin_left', 'foot_left', 12, 12, (.2, 0, 1), True), 'leg_right': ('thigh_right', 'shin_right', 'foot_right', 12, 12, (-.2, 0, 1), True),
}, dict(left=(0, 0, 0), right=(0, 0, 0), leg_left=(6, 3, 1), leg_right=(-6, 3, -1)))
H = lambda x, y, z, *turned, **k: {'to': (x, y, z), 'turn': (*turned, 0, 0, 0)[:3], **k}


def P(left=(15, 27, 5), right=(-16, 31, 11), crook=(0, 0, 0), body=(0, 0, 0), by=(0, 0, 0), chest=(5, 0, 0), neck=(6, 0, 0), head=(4, 0, 0), swing=0, rp=None, **k):
    """crook: how it leans in the world: forward, round, sideways. swing: the clapper."""
    r = H(*right, *crook)
    if rp: r['pole'] = rp
    l = left if isinstance(left, dict) else {'to': left}
    p = R.pose(left=l, right=r, body={'r': body, 'p': by}, chest=chest, neck=neck, **k)
    p['head'] = head
    p['clapper'] = (max(-100, min(100, -crook[0])) + swing, 0, -crook[2] + swing * .3)
    return p


def go(name, seconds, keys, **more):
    s.move(name, seconds, smooth([(t, P(**k)) for t, k in keys]), **more)


sin, cos, tau = math.sin, math.cos, 2 * math.pi
count = lambda x, y, z=20: dict(left=(x, y, z))
go('IDLE', 7, [(0, {}), (.8, dict(count(9, 36), head=(2, -18, 0))), (1.2, dict(count(10, 33), head=(6, -18, 0), chest=(6, 0, 0))), (1.7, dict(count(13, 36, 18), head=(2, -28, 0))), (2.1, dict(count(14, 33, 18), head=(6, -28, 0), swing=6)), (2.6, dict(count(17, 36, 15), head=(2, -38, 0), chest=(5, -6, 0))), (3, dict(count(18, 33, 15), head=(6, -40, 0), chest=(6, -6, 0), swing=-5)), (3.6, dict(count(17, 34, 13), head=(8, -34, 4), chest=(8, -4, 0))), (4.4, dict(count(15, 26, 8), head=(16, -10, 0), chest=(10, 0, 0), neck=(12, 0, 0), swing=4)), (5.4, dict(head=(10, 14, 0), chest=(8, 2, 0), neck=(10, 0, 0))), (7, {})], loop=True)


def step(t):
    a = tau * t
    def foot(f, x):
        u = (t + f) % 1
        if u < .6: return H(x, 3, 11 * (1 - 2 * u / .6), 26 * max(0, (u - .45) / .15), 0, 0)
        v = (u - .6) / .4
        return H(x, 3 + 5 * sin(math.pi * v), -11 * cos(math.pi * v), 28 * cos(math.pi * v) if v < .75 else -10, 0, 0)
    c = (t + .55) % 1
    # The crook's planted for as long as the left foot is, and swung forward with the other.
    planted = c < .6
    v = c / .6 if planted else (c - .6) / .4
    z, y = (17 - 16 * v, 31) if planted else (1 + 16 * (1 - cos(math.pi * v)) / 2, 31 + 5 * sin(math.pi * v))
    return dict(leg_left=foot(0, 6), leg_right=foot(.5, -6), by=(1.2 * sin(a), -1.4 + 1 * cos(2 * a), 0), body=(5, -5 * sin(a + .5), -2 * sin(a)), chest=(8, 7 * sin(a + .5), 0), neck=(2, 0, 0), head=(-2, -3 * sin(a), 0), right=(-17, y, z), crook=((8 - z) * 1.1 if planted else -8 + 16 * v * .2, 0, 0), left=(15.5, 27, 4 - 7 * sin(a)), swing=12 * sin(a + 1))


go('MOVE', 1.7, [(1.7 * i / 12, step(i / 12)) for i in range(13)], loop=True)
WIDE = dict(leg_left=(8, 3, 6), leg_right=(-8, 3, -6))
# Overhead, straight up, and straight down.
go('CROOK', 2.3, [(0, {}), (.35, dict(WIDE, right=(-15, 42, 13), crook=(-14, 0, 0), chest=(0, 10, 0), left=(-8, 40, 17), by=(0, -1, 0))), (.75, dict(WIDE, right=(-7, 65, 8), left=(-3, 58, 12), crook=(-16, 0, 0), chest=(-12, 4, 0), neck=(0, 0, 0), head=(-6, 0, 0), by=(0, 0, -2), swing=20)), (1.08, dict(WIDE, right=(-6, 68, 1), left=(-3, 61, 6), crook=(-38, 0, 0), chest=(-20, 2, 0), body=(-6, 0, 0), neck=(8, 0, 0), head=(4, 0, 0), by=(0, .6, -4), leg_left=H(8, 5, 8, -16, 0, 0))),
                  (1.18, dict(WIDE, right=(-6, 42, 27), left=(2, 38, 25), crook=(74, 0, 0), chest=(22, 0, 0), body=(14, 0, 0), by=(0, -4, 4), leg_left=(8, 3, 13), head=(-20, 0, 0), swing=-40)), (1.24, dict(WIDE, right=(-6, 30, 27), left=(2, 27, 24), crook=(98, 0, 0), chest=(34, 0, 0), body=(22, 0, 0), by=(0, -7, 5), leg_left=(8, 3, 13), head=(-30, 0, 0), swing=30)), (1.34, dict(WIDE, right=(-6, 31, 26), left=(2, 28, 24), crook=(95, 0, 0), chest=(32, 0, 0), body=(20, 0, 0), by=(0, -6, 5), leg_left=(8, 3, 13), head=(-28, 0, 0), swing=-16)), (1.65, dict(WIDE, right=(-6, 30, 26), left=(4, 28, 22), crook=(97, 0, 0), chest=(32, 0, 0), body=(20, 0, 0), by=(0, -6.6, 5), leg_left=(8, 3, 13), head=(-26, 0, 0))), (2.3, {})])
# The same, over his shoulder, at someone behind him. The rest of him goes on looking where it was looking.
OVER = dict(WIDE, neck=(2, 0, 0), leg_left=(8, 3, 5), leg_right=(-8, 3, -8))
go('CROOK_BACK', 2.3, [(0, {}), (.4, dict(OVER, right=(-16, 46, 13), crook=(12, 0, 0), chest=(10, 0, 0), by=(0, -2, 1))), (.8, dict(OVER, right=(-13, 62, 13), crook=(24, 0, 0), chest=(16, 0, 0), body=(6, 0, 0), by=(0, -3, 3), head=(-10, 0, 0), left=(17, 30, 9), swing=20)), (1.08, dict(OVER, right=(-12, 63, 16), crook=(34, 0, 0), chest=(20, 0, 0), body=(8, 0, 0), by=(0, -3.6, 4), head=(-14, 0, 0), left=(18, 32, 12))),
                       (1.18, dict(OVER, right=(-14, 60, -12), crook=(-74, 0, 0), chest=(-22, -8, 0), body=(-10, 0, 0), by=(0, -3, -3), head=(18, 0, 0), left=(20, 36, 10), rp=(-1, .4, .2), swing=-40)), (1.24, dict(OVER, right=(-16, 41, -21), crook=(-104, 0, 0), chest=(-28, -16, -6), body=(-14, 0, 0), by=(0, -5, -4), head=(26, 10, 0), left=(21, 36, 12), rp=(-1, .4, -.2), swing=30)), (1.35, dict(OVER, right=(-16, 42, -21), crook=(-101, 0, 0), chest=(-27, -16, -6), body=(-13, 0, 0), by=(0, -4.6, -4), head=(25, 10, 0), left=(21, 35, 11), rp=(-1, .4, -.2), swing=-14)), (1.7, dict(OVER, right=(-16, 41, -20), crook=(-103, 0, 0), chest=(-26, -14, -6), body=(-12, 0, 0), by=(0, -5, -4), head=(26, 8, 0), left=(20, 32, 9), rp=(-1, .4, -.2))), (2, dict(right=(-20, 36, -4), crook=(-40, 0, 0), chest=(-8, 0, 0))), (2.3, {})])
FLATLY = dict(WIDE, by=(0, -4, 0), head=(0, 0, 0))
go('CROOK_SIDE', 2.1, [(0, {}), (.4, dict(FLATLY, right=(-19, 44, 8), crook=(20, 20, -40), chest=(4, 14, 0))), (.95, dict(FLATLY, right=(-19, 48, -4), crook=(0, 0, -66), chest=(2, 26, -6), head=(0, -22, 4), left=(12, 34, 12), by=(-3, -4.6, 0), swing=16)), (1.05, dict(FLATLY, right=(-3, 40, 23), crook=(82, 0, 0), chest=(12, -6, 0), head=(-8, 4, 0), left=(19, 30, -2), swing=-30)), (1.13, dict(FLATLY, right=(15, 33, 15), crook=(94, -84, 0), chest=(14, -36, 8), head=(-6, 34, 0), left=(21, 32, -10), by=(3, -6, 0), swing=20)), (1.28, dict(FLATLY, right=(15, 33, 13), crook=(94, -98, 0), chest=(14, -40, 8), head=(-6, 38, 0), left=(21, 32, -10), by=(3, -6, 0))), (1.6, dict(FLATLY, right=(13, 33, 15), crook=(90, -84, 0), chest=(12, -32, 6), head=(-4, 28, 0), left=(20, 30, -6), by=(2, -5, 0))), (2.1, {})])
# Every eye at once. He's taller than you'd thought.
ROSE = dict(chest=(-14, 0, 0), neck=(-6, 0, 0), head=(-4, 0, 0), left=(31, 56, 2), right=(-30, 54, 4), crook=(0, 0, -8), by=(0, 1, 0), leg_left=(7, 3, 1), leg_right=(-7, 3, -1), body=(-3, 0, 0))
go('REGARD', 3.8, [(0, {}), (.5, dict(chest=(24, 0, 0), neck=(20, 0, 0), head=(20, 0, 0), by=(0, -5, 0), left=(11, 27, 14), right=(-14, 31, 13))), (.9, dict(chest=(28, 0, 0), neck=(22, 0, 0), head=(24, 0, 0), by=(0, -7, 0), left=(9, 28, 15), right=(-14, 31, 13), swing=8)), (1.25, {**ROSE, 'chest': (-20, 0, 0), 'by': (0, 5, 0), 'leg_left': H(7, 6, 1, 26, 0, 0), 'leg_right': H(-7, 6, -1, 26, 0, 0), 'swing': -30}), (1.5, dict(ROSE, swing=16)), (2.1, dict(ROSE, left=(31, 58, 1), right=(-30, 56, 3), chest=(-16, 4, 0), head=(-6, 0, 3), swing=-8)), (2.8, dict(ROSE, chest=(-13, -4, 0), head=(-4, 0, -3), swing=6)), (3.8, {})])
go('DRIVE', 2.2, [(0, {}), (.4, dict(WIDE, right=(-14, 46, 2), crook=(-20, 0, 0), chest=(-4, 20, 0), left=(16, 32, 8), by=(0, -1, -2))), (.62, dict(WIDE, right=(-9, 48, 25), crook=(80, 0, 0), chest=(12, -14, 0), body=(4, 0, 0), head=(-10, 8, 0), by=(0, -2, 3), left=(19, 32, -4), swing=-30)), (.8, dict(WIDE, right=(-9, 48, 25), crook=(77, 0, 0), chest=(11, -14, 0), body=(4, 0, 0), head=(-10, 8, 0), by=(0, -2, 3), left=(19, 32, -4), swing=20)), (1.2, dict(WIDE, right=(-7, 48, 25), crook=(78, -8, 0), chest=(11, -18, 0), body=(4, 0, 0), head=(-10, 10, 0), by=(0, -2, 3), left=(19, 32, -4), swing=-8)), (1.55, dict(WIDE, right=(-9, 48, 24), crook=(78, 4, 0), chest=(10, -12, 0), head=(-8, 6, 0), by=(0, -2, 2), left=(18, 30, 0))), (2.2, {})])
# A fist round the clapper.
HUSH = dict(right=(-13, 29, 14), crook=(30, -16, 0), left=(1, 57, 19), chest=(10, 8, 0), neck=(4, 0, 0))
go('SILENCE', 1.8, [(0, {}), (.3, dict(HUSH, left=(14, 48, 18), swing=26, right=(-14, 30, 13), crook=(14, -8, 0))), (.45, dict(HUSH, swing=-14)), (.52, dict(HUSH, left=(1, 55, 19))), (1.0, dict(HUSH, left=(1, 55, 19), head=(6, 20, 6), chest=(12, 10, 0))), (1.35, dict(HUSH, left=(1, 55, 19), head=(4, -16, -4))), (1.8, {})])
go('NOD', 2.4, [(0, {}), (.6, dict(chest=(10, 0, 5), neck=(12, 0, 10), head=(12, 0, 12), left=(18, 26, 5))), (1.1, dict(chest=(16, 0, 11), neck=(16, 0, 18), head=(20, 0, 18), by=(2.4, -2.4, 0), left=(21, 24, 6), body=(4, 0, 4))), (1.3, dict(chest=(18, 0, 14), neck=(16, 0, 20), head=(22, 0, 20), by=(3.4, -3.6, 0), left=(22, 23, 6), body=(5, 0, 5))), (1.42, dict(chest=(-4, 0, -6), neck=(-6, 0, -8), head=(-10, 0, -8), by=(-1, -1, 0), left=(20, 36, 14), leg_left=(9, 3, 4), swing=-24)), (1.7, dict(chest=(2, 0, -2), head=(-4, 26, 0), left=(17, 30, 9), leg_left=(9, 3, 4), swing=12)), (2.0, dict(head=(0, -22, 0), leg_left=(8, 4, 2))), (2.4, {})])
LEANS = dict(left=(-11, 45, 15), right=(-13, 39, 15), crook=(-2, 0, 0), chest=(22, 0, -4), body=(6, 0, 0), neck=(18, 0, -10), head=(26, 0, -14), by=(-1.5, -2.6, 1))
go('SLEEP', 5, [(5 * i / 8, dict(LEANS, chest=(22 - 2.4 * sin(i * tau / 8), 0, -4 + cos(i * tau / 8)), head=(26 + 2 * sin(i * tau / 8 - .6), 0, -14), by=(-1.5 + .4 * cos(i * tau / 8), -2.6 + .5 * sin(i * tau / 8), 1), swing=2 * sin(i * tau / 8))) for i in range(9)], loop=True)
# He goes down on his knees along his own crook, and then the eyes shut, one side after another; that's the game's to do.
KNELT = dict(leg_left=H(7, 4, -13, 74, 0, 0), leg_right=H(-7, 4, -13, 74, 0, 0), by=(0, -15.4, 0))
LAID = dict(body=(0, -4, 88), by=(9, -21, 0), chest=(16, 0, -6), neck=(18, 0, -14), head=(20, 0, -10), leg_left=H(33, 5, 8, 0, 0, 88), leg_right=H(31, 12, 14, 0, 0, 88), left=(-17, 3, 14), right=(-12, 8, 24), crook=(88, 30, 0))
go('DEATH', 3, [(0, {}), (.4, dict(chest=(18, 0, 6), neck=(14, 0, 0), head=(16, 0, 0), by=(0, -3, 0), left=(-6, 40, 16))), (.9, dict(KNELT, chest=(20, 0, 0), neck=(10, 0, 0), head=(14, 0, 0), right=(-13, 30, 15), left=(-9, 37, 16), crook=(4, 0, 0))), (1.35, dict(KNELT, chest=(24, 0, 4), neck=(16, 0, 4), head=(20, 0, 6), right=(-13, 26, 16), left=(-9, 33, 17), crook=(8, 0, 0))), (1.75, dict(KNELT, body=(4, 0, 26), by=(4, -16, 0), chest=(22, 0, 8), neck=(16, 0, 10), head=(16, 0, 10), left=(6, 14, 18), right=(-14, 22, 18), crook=(40, 12, 0))), (2.05, dict(LAID)), (2.2, dict(LAID, chest=(14, 0, -4), head=(16, 0, -6))), (2.4, LAID), (3, LAID)], ends=True)
s.settle(leave=('crook', 'mantle', 'hand_left', 'fore_left', 'hand_right', 'fore_right'))
MADE = [s]
