"""The Watcher. It never moves where it can be seen, so it has no movements, only moments cut out of them. It's what falls on everyone who stands
still here: ash, in the layers it came down in, with next to nothing under it. And it has walked in other people's steps for so long that it has
their soles, one trodden on to another, and no feet of its own."""
import math

from limbs import Limbs
from sculpt import *

ASH = hexes('35312d 4f4a44 706a61 938b80 b3ab9e cec7b9 e3dccf f1ebdf')
DARK = hexes('171513 231f1c 322d29 443e38')
GOLD = hexes('b98a3a e6bb62 ffdf96')


ALL_OF_IT = DARK + ASH


def ash(base=4.6, bed=1.0, rough=1.0):
    """Ash as it settled: pale where it lay down, on whatever faces up and a little way over each edge, and all but black underneath."""
    def at(p):
        n = p.noise(p.X, p.Y, p.Z, 3)
        if p.face == 'top': return pick(ASH, base + 1.4 + rough * (.6 * n + p.r.uniform(-.35, .35)))
        if p.face == 'bottom': return pick(DARK, .6 + n)
        # It has crept down over the edge, further in one place than in the next.
        over = 1.2 + 1.1 * p.noise(p.X * 1.7, 0, p.Z * 1.7, 2)
        if p.y < over and p.h > 1 or p.h == 1: return pick(ASH, base - .3 + .4 * n - .9 * (p.y > 0))
        lies = p.Y + 1.3 * p.noise(p.X, 5, p.Z, 7)
        t = 1.3 + .8 * p.light + bed * (.8 * math.sin(lies * 1.9) + .4 * math.sin(lies * .83 + 1)) + .35 * (base - 4) + rough * (.7 * n + p.r.uniform(-.35, .35))
        if p.noise(p.X * 1.4, p.Y * 2.2, p.Z * 1.4 + 30, 2) > .72: t += 2.6
        return pick(ALL_OF_IT, t)
    return at


def smooth_ash(p):
    """Where nothing has ever disturbed it. It thins toward the chin, and there's nothing under it."""
    if p.face == 'bottom': return pick(DARK, .8)
    down = max(0, p.Y + 6) / 9 if p.face != 'top' else 0
    d = math.hypot((p.x + .5) / p.w - .42, (p.y + .5) / p.h - .3)
    return pick(ALL_OF_IT, 10.8 + .7 * p.light - 1.5 * d - 7.5 * min(1, down) ** 2.2 + .35 * p.noise(p.X, p.Y, p.Z, 4))


def hollow(p):
    return pick(DARK, 1.4 + p.light + p.noise(p.X, p.Y, p.Z, 3))


def runs(base=4.4, off=.45):
    """A thin fall of ash. Each thread of it ends where it likes, and toward the end it's coming to pieces."""
    def at(p):
        if p.face in ('top', 'bottom'): return pick(ASH, base)
        if p.w < 2: return None
        i = p.x + p.box['n'] * 3 + (17 if p.face in ('left', 'back') else 0)
        long = 1 - off * (.5 + .5 * p.noise(i * 1.7, 0, p.box['n'], 1))
        down = p.y / max(1, p.h - 1)
        if down > long or down > .5 * long and p.r.random() < .42 * (down / long - .5) * 2: return None
        return pick(ALL_OF_IT, base + 3.6 + 1.2 * p.noise(i * 1.3, p.Y * .12, p.box['n'], 1) + .5 * math.sin(p.Y * .8 + i) - 6.6 * down ** .6 + p.r.uniform(-.3, .3))
    return at


def ringed(p):
    if p.face in ('front', 'back') and p.y == 1: return pick(GOLD, 1.7 + .7 * p.noise(p.X, p.Y, p.Z, 2)), True
    return pick(ASH, 3 + p.light + p.r.uniform(-.5, .5))


s = Sculpt('Watcher', 'keter/watcher', seed=107, note='I never saw it. I saw my own footprints fill in behind me.')
s.part('frame', None, (0, -9, 0))
s.part('body', 'frame', (0, 0, 0), (-2.5, -3, -1.5, 5, 4, 3, ash(3.8)))
# Its trunk is the beds themselves, and you can see between them.
BEDS = ((-2.8, 5, 4, .6, 0), (-5.8, 4, 3, -.8, .3), (-8.8, 8, 5, .9, -.2), (-11.8, 7, 5, -1, -.6), (-14.8, 10, 6, .3, -.3))
s.part('trunk', 'body', (0, -3, 0), (-1, -15, -.6, 2, 15, 2, hollow), *((-w / 2 + x, y, -d / 2 + f, w, 2, d, ash(4.4 + k * .12, bed=.4)) for k, (y, w, d, x, f) in enumerate(BEDS)))
s.part('shoulders', 'trunk', (0, -15, 0), (-6.5, -3, -2.5, 13, 3, 5, ash(5)), (-5, -4, -2, 9, 1, 4, ash(6.2, bed=.2)), (4, -3.6, -1.6, 3, 1, 3, ash(6.2, bed=.2)), (-4, -5, -1.4, 5, 1, 3, ash(6.6, bed=0)))
HANGS = ((-6.4, -2.7, 4, 19, 4), (-2.2, -3, 4, 12, 2), (2.2, -2.7, 4, 24, 3), (-5.4, 2.7, 6, 27, -4), (.8, 2.9, 5, 21, -6))
for i, (x, z, w, long, r) in enumerate(HANGS):
    s.part(f'fall_{i}', 'shoulders', (x, -.4, z), (0, 0, -.5, w, long, 1, runs(4.8 - .4 * (z > 0))), rot=(-r, 0, (i % 3 - 1) * 2))
for i, (x, z, w, long, r) in enumerate(((-2.8, -1.7, 2, 15, 5), (.6, -1.9, 3, 19, 3), (-1.8, 1.8, 4, 21, -6))):
    s.part(f'hem_{i}', 'body', (x, -1, z), (0, 0, -.5, w, long, 1, runs(4)), rot=(-r, 0, 0))
s.part('neck', 'shoulders', (0, -3, -.4), (-1, -5, -1, 2, 6, 2, ash(3.4)), rot=(14, 0, 0))
# Long, smooth, and nothing on it at all. A little has settled on top.
s.part('head', 'neck', (0, -4.6, -.4), (-2.5, -8, -2.6, 5, 7, 6, smooth_ash), (-2, -9.2, -3.1, 4, 11, 6, smooth_ash), (-1.5, -7.4, -3.5, 3, 7, 1, smooth_ash), (-1.5, 1, -2.7, 3, 2, 4, smooth_ash), (-1.5, -10, -1.8, 3, 1, 4, ash(6.6, bed=0)), rot=(-14, 0, 0))
s.part('ring', 'head', (.6, -5.4, 4.6), rot=(-14, 0, 13))
ALL, GONE = 20, 6
BENT = {ALL - GONE - 1: (1.1, -.5, 14), ALL - GONE - 2: (.3, 0, 5)}
for k in range(ALL):
    s.part(f'gap{k - ALL + GONE}' if k >= ALL - GONE else f'ring{k}', 'ring', (*BENT.get(k, (0, 0))[:2], 0), (-1.5, -8.6, -.5, 3 if k else 2, 2 if k else 1, 1, ringed), rot=(0, 0, 122 + 360 * k / ALL + BENT.get(k, (0, 0, 0))[2]))

UP, LOW, THIGH, SHIN = 17, 18, 15, 15
# Whose they were: how wide, how long, how far round it's turned, how far forward it lies.
SOLES = {'left': ((3, 8, -9, -.4), (5, 10, 13, .2), (4, 12, -4, -.6)), 'right': ((4, 9, 11, 0), (3, 6, -17, 1), (5, 12, 5, -.6))}


def sole(p):
    if p.face in ('top', 'bottom'):
        toes = p.y < 2 if p.face == 'top' else p.y < 2
        t = 5.2 + (.6 if p.face == 'top' else -1.6) + .5 * p.noise(p.X, p.Y, p.Z, 2)
        if toes and p.x % 2: t -= 2.4
        return pick(ASH, t)
    return pick(ASH, 3.6 + p.light + p.r.uniform(-.7, .7))


for q, k in (('left', 1), ('right', -1)):
    s.part(f'{q}_arm', 'shoulders', (6 * k, -1.6, 0), (-1.5, -1, -1.5, 3, 7, 3, ash(4.8)), (-1, 5, -1, 2, 13, 2, ash(4)))
    s.part(f'fall_arm_{q}', f'{q}_arm', (0, 1, 1.3), (-2, 0, -.5, 4, 15 + 3 * (k > 0), 1, runs(4.2)), rot=(5, 0, 0))
    s.part(f'{q}_fore', f'{q}_arm', (0, UP, 0), (-1.5, -1.5, -1.5, 3, 4, 3, ash(4.8)), (-1, 2, -1, 2, 16, 2, ash(4.2)))
    s.part(f'fall_fore_{q}', f'{q}_fore', (0, 0, 1.3), (-1.5, 0, -.5, 3, 12 + 3 * (k < 0), 1, runs(4.4)), rot=(4, 0, 0))
    s.part(f'{q}_hand', f'{q}_fore', (0, LOW, 0), (-2, -.6, -.5, 4, 4, 1, ash(5, bed=.3)))
    for i in range(4):
        s.part(f'{q}_finger{i}', f'{q}_hand', (-1.6 + i * 1.06, 3, 0), (-.5, 0, -.5, 1, (5, 6, 6, 5)[i], 1, ash(5.2, bed=.4)))
        s.part(f'{q}_tip{i}', f'{q}_finger{i}', (0, (5, 6, 6, 5)[i], 0), (-.5, -.2, -.5, 1, (3, 4, 4, 3)[i], 1, ash(3.2, bed=.4)))
    s.part(f'{q}_thumb', f'{q}_hand', (-2 * k, .6, -.2), (-.5, 0, -.5, 1, 5, 1, ash(5, bed=.4)), rot=(0, 0, 34 * k))
    s.part(f'{q}_leg', 'frame', (2.2 * k, 0, 0), (-1.5, -1, -1.5, 3, 9, 3, ash(4.2)), (-1, 7, -1, 2, 9, 2, ash(3.8)))
    s.part(f'{q}_shin', f'{q}_leg', (0, THIGH, 0), (-1.5, -1.5, -1.5, 3, 5, 3, ash(4.6)), (-1, 3, -1, 2, 13, 2, ash(4)))
    s.part(f'fall_leg_{q}', f'{q}_shin', (0, -2, 1.4), (-1.5, 0, -.5, 3, 12, 1, runs(3.8)), rot=(5, 0, 0))
    s.part(f'{q}_foot', f'{q}_shin', (0, SHIN, 0))
    for i, (w, long, yaw, on) in enumerate(SOLES[q]):
        s.part(f'{q}_sole{i}', f'{q}_foot', (0, i * 1.02, 0), (-w / 2, 0, -long * .72 + on, w, 1, long, sole), rot=(0, yaw, 0))
# What it comes to in the end.
s.part('heap', None, (0, 24, 0), (-14, -2, -11, 27, 2, 23, ash(4.6, bed=.3)), (-10, -4, -9, 18, 2, 17, ash(5, bed=.3)), (-5, -6, -6, 11, 2, 12, ash(5.4, bed=.3)), (-2, -8, -4, 6, 2, 7, ash(5.8, bed=.3)))

R = Limbs(s, {'arm_left': ('left_arm', 'left_fore', 'left_hand', UP, LOW, (.6, .1, -1), False), 'arm_right': ('right_arm', 'right_fore', 'right_hand', UP, LOW, (-.6, .1, -1), False),
              'foot_left': ('left_leg', 'left_shin', 'left_foot', THIGH, SHIN, (.1, 0, 1), True), 'foot_right': ('right_leg', 'right_shin', 'right_foot', THIGH, SHIN, (-.1, 0, 1), True)}, {})
at = lambda x, y, z, turn=None, pole=None: {'to': (x, y, z), **({'turn': turn} if turn else {}), **({'pole': pole} if pole else {})}


def pose(name, left, right, feet, up=32, ahead=0, body=(0, 0, 0), trunk=(0, 0, 0), shoulders=(0, 0, 0), neck=(0, 0, 0), head=(0, 0, 0), curl=(10, 14), falls=0, heap=0, wide=1, across=0, short=1):
    """left, right and feet: where they go, across, up and ahead. curl: how far the fingers are bent, the left hand's and the right's."""
    p = R.pose(arm_left=left, arm_right=right, foot_left=feet[0], foot_right=feet[1], frame={'r': (0, 0, 0), 'p': (across, up - 33, -ahead)}, body=body, trunk=trunk, shoulders=shoulders, neck=neck, head=head)
    for q, k, c in (('left', 1, curl[0]), ('right', -1, curl[1])):
        for i in range(4):
            p[f'{q}_finger{i}'] = (-c * (1 + .12 * i), 0, (1.5 - i) * 5 * wide)
            p[f'{q}_tip{i}'] = (-c * 1.3, 0, 0)
    # What hangs, hangs straight down whatever it hangs from.
    lean = body[0] + trunk[0] + shoulders[0]
    for i in range(5): p[f'fall_{i}'] = {'r': (-lean + falls * (i % 2 * 2 - 1), 0, -(body[2] + trunk[2] + shoulders[2])), 's': (1, short * (1 - .16 * (i % 3)) if short < 1 else 1, 1)}
    for i in range(3): p[f'hem_{i}'] = {'r': (-body[0], 0, -body[2]), 's': (1, short * 1.1 if short < 1 else 1, 1)}
    for k in range(GONE): p[f'gap{k}'] = {'s': (.001, .001, .001)}
    p['heap'] = {'s': (heap or .001,) * 3}
    s.move(name, 1, [(0, p)], loop=True)


# Almost a pillar.
pose('STAND', at(8.4, 14, 1), at(-8, 12.6, 1.6), (at(2.6, 3, .6), at(-2.6, 3, -.6)), up=32.4, body=(2, 0, 0), shoulders=(4, 0, 0), neck=(4, 0, 0), head=(-2, 0, 0), curl=(4, 6), wide=.4)
# Its weight is on the right foot, and the left hasn't come down yet.
pose('STEP_LEFT', at(9, 15, -9), at(-9, 27, 17), (at(2.4, 5.2, 13, (-16, 0, 0)), at(-2.6, 3, -6)), up=29.6, ahead=0, body=(9, 6, 0), trunk=(7, 8, 0), shoulders=(8, 6, -3), neck=(14, -8, 0), head=(-26, -12, 5), curl=(8, 20))
# Nearer: it was about to put out its hands.
pose('STEP_RIGHT', at(8, 31, 30, (-58, -6, 0), (.5, -1, -.3)), at(-6.4, 42, 31, (-74, 10, 0), (-.7, -1, 0)), (at(2.6, 5.6, -13, (34, 0, 0)), at(-2.8, 3, 9)), up=27.4, ahead=3, body=(17, -8, 0), trunk=(12, -6, 0), shoulders=(12, -4, 5), neck=(16, 10, 0), head=(-34, 8, -20), curl=(16, 12), wide=2)
# Both feet together, bent over somebody a block and a half off, with a hand to each side of their crown.
pose('TAKE', at(6.4, 33, 19, (-62, 24, 0), (.45, -1, -.2)), at(-6.4, 33.6, 19.6, (-62, -24, 0), (-.45, -1, -.2)), (at(2.6, 3, 1), at(-2.6, 3, -1)), up=32, body=(5, 0, 0), trunk=(9, 0, 0), shoulders=(14, 0, 0), neck=(30, 0, 0), head=(-6, 0, 9), curl=(12, 12), wide=1.8)
CR = dict(neck=(-20, 0, 0), falls=4, short=.55)
pose('CRAWL', at(13, 4.6, 26, (-82, -8, 0), (.5, 1, -.2)), at(-14, 4.6, 14, (-82, 10, 0), (-.5, 1, -.2)), (at(9, 3, -15, (0, -20, 0), (1, .9, .4)), at(-11, 3, -5, (0, 28, 0), (-1, .9, .4))), up=13.5, ahead=-5, body=(76, 0, 4), trunk=(6, 4, 0), shoulders=(6, 4, 0), head=(-62, 6, 16), curl=(4, 4), wide=2.2, **CR)
pose('REACH', at(10, 3.6, 49, (-84, -10, 0), (.9, .35, 0)), at(-15, 3.6, 44, (-84, 16, 0), (-.9, .35, 0)), (at(17, 3, -17, (0, -40, 0), (1, .35, .5)), at(-13, 3, -25, (0, 24, 0), (-1, .3, .3))), up=8.6, ahead=-2, body=(87, 0, 0), trunk=(2, 0, 0), shoulders=(2, 0, 0), head=(-60, 0, -9), curl=(2, 2), wide=2.6, **(CR | {'short': .35}))
pose('SIT', at(4.6, 20.4, 12, (-64, 0, 8), (.7, -.2, -1)), at(-10.6, 10.6, 6, (-4, 0, -4), (-.3, 0, -1)), (at(3.4, 3, 13), at(-3.8, 3, 11.5)), up=19.2, ahead=-3, body=(3, 0, 0), trunk=(5, 0, 0), shoulders=(7, 0, 0), neck=(18, 0, 0), head=(2, 0, 6), curl=(22, 8), falls=0)
pose('FALL', at(10, 5, 24, (-78, -10, 0), (.8, .5, 0)), at(-15, 5.4, 8, (-70, 40, 0), (-1, .1, .3)), (at(6, 5, -14, (70, 0, 0), (.6, 0, 1)), at(-7, 5, -12, (70, 0, 0), (-.6, 0, 1))), up=10, ahead=-7, body=(34, 0, 7), trunk=(20, 0, 5), shoulders=(14, 0, 6), neck=(34, 0, 0), head=(16, 0, 16), curl=(4, 4), heap=1, short=.4)
MADE = [s]


def ground(name, rows):
    """What it leaves. Pale only: the game heats it and lets it cool."""
    im = Image.new('RGBA', (32, 32))
    tones = {'#': 244, '+': 206, '-': 150}
    x0, y0 = (32 - max(map(len, rows))) // 2, (32 - len(rows)) // 2
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c in tones: im.putpixel((x0 + x, y0 + y), (tones[c],) * 3 + (255,))
    im.save(ART.parent / f'block/fight/{name}.png')


ground('watcher_foot', '''
.##............
####.##........
####.##.##.....
####.##.##.#...
.###.##.##.##..
.##..##.##.##.#
.....#..##.##.#
.+.......#.##.#
#######......#.
#########......
###########....
############...
############...
+###########...
+###########...
.###########...
..##########...
...#########...
....########...
.....#######...
.....#######...
.....#######...
.....#######...
....########...
....########...
....########...
....########...
.....######+...
.....+####+....
......++++.....
'''.strip().split('\n'))
ground('watcher_hand', '''
.........##............
.........##..##........
.....#...##..##........
....##...##..##........
....##...##..##...#....
....##...##..##..##....
....###..##..##..##....
.....##..##..##..##....
.....##..##.##...##....
.....##..##.##..##.....
.....##..##.##..##.....
.....###.##.##..##.....
......##.##.##.##......
......##.##.##.##......
......##.##.##.##......
......###########......
......############.....
#.....############.....
##....############.....
###...############.....
.###..############.....
..###+############.....
...###############.....
....##############.....
.....############......
......###########......
.......#########.......
.......+#######+.......
........+++++++........
'''.strip().split('\n'))
