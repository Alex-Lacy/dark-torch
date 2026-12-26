"""The Battery: nine guns on a pack, after the Bofors 40 mm (the recoil spring, the flared flash hider) and the 2 cm Flakvierling (the holed jacket, the slotted muzzle)."""
from sculpt import *
from worn import Worn

OLIVE = hexes('23261d 383d2c 50573d 6a7250 868e68')
IRON = hexes('14171b 262b32 3b434c 59636d 8b959e')
BLUED = hexes('11151c 222a35 37424f 566473 8b9aa6')
SPRING = hexes('2a2f36 5a646d 98a2a9 d3dade')
BRASS = hexes('3d2a10 6d4d1c a0762c cfa348 f4d68a')
CANVAS = hexes('33301f 4b4730 686243 857e5a a09a74')
HIDE = hexes('2c1a10 47291a 6d4327 8d5c36')
RUST = hexes('4a2a18 6e3d20')
BORE = (4, 4, 6)
canvas = cloth(CANVAS, folds=.35, down=.6)
iron_ = iron(IRON, worn=.9, rust=RUST)
drab = iron(OLIVE, worn=.8, rust=RUST)      # Painted, and rubbed to the metal along the edges.
brass = metal(BRASS)
OVER = (0, 0, 1)


def tube(s):
    """Blued steel, turned on a lathe: one bright line down each side of it, darker at the edge."""
    if s.face in ('top', 'bottom'): return BLUED[1]
    return pick(BLUED, 1.4 + s.light + (1.5 if s.x == (s.w - 1) // 2 else 0) + s.r.uniform(-.2, .2))

def spring(s):
    """The recoil spring wound round the root of the barrel: a bright coil and a dark gap, climbing a step on each side."""
    if s.face in ('top', 'bottom'): return SPRING[0]
    side = {'front': 0, 'left': 1, 'back': 2, 'right': 3}[s.face]
    return pick(SPRING, 2.2 + s.light) if (s.y + side // 2) % 2 == 0 else (16, 18, 22)

def jacket(s):
    """A cooling jacket with a row of holes in it."""
    if s.face in ('top', 'bottom'): return BLUED[2]
    return (7, 8, 11) if s.x == 1 and s.y % 3 == 1 else pick(BLUED, 2.3 + s.light + (s.x == 0) * .6 + s.r.uniform(-.2, .2))

def cone(s):
    """The flash hider: burnt brown at the root, worn bright round the lip."""
    if s.face == 'top': return BORE if 0 < s.x < s.w - 1 and 0 < s.y < s.h - 1 else pick(IRON, 3.4)
    if s.face == 'bottom': return IRON[0]
    return pick(IRON, 3.6) if s.y == 0 else pick(BLUED, 1.6 + s.light)
burnt = lambda s: pick(hexes('2b1d1c 4a3230 5f4a4c 6a6470'), 1.4 + s.light + s.r.uniform(-.4, .4))

def fire(s):
    """A tongue of fire on a flat sheet, white at the muzzle and ragged at the tip."""
    if s.face != ('front' if s.box['size'][0] > 1 else 'left'): return None
    up = (s.h - 1 - s.y) / s.h; off = abs(s.x - (s.w - 1) / 2) / (s.w / 2)
    wide = (.62 + 1.1 * up if up < .28 else .98 * (1 - (up - .28) / .72) ** .8) * (.72 + .28 * math.cos(s.y * 2.1 + s.x))
    heat = wide - off
    return None if heat < 0 else ((255, 250, 226) if heat > .42 else (255, 220, 120) if heat > .2 else (246, 146, 48), 250)

def star(s):
    """And the burst round the lip, seen end on."""
    if s.face != 'top': return None
    x, y = s.x - (s.w - 1) / 2, s.y - (s.h - 1) / 2; q = math.hypot(x, y) / (s.w / 2); a = abs(math.cos(2 * math.atan2(y, x)))
    return None if q > .45 + .55 * a ** 3 else ((255, 244, 200) if q < .5 else (250, 170, 66), 250)

def slotted(s):
    if s.face == 'top': return BORE if 0 < s.x < s.w - 1 and 0 < s.y < s.h - 1 else pick(IRON, 3.2)
    if s.face == 'bottom': return IRON[0]
    return BORE if s.y in (1, 3) and 0 < s.x < s.w - 1 else pick(IRON, 2.3 + s.light)

w = Worn('battery', 186)
# The pack: short, and set low, so that a head can lean right back over it.
w.on('body', (0, 5.2, 2.3), (-7, 0, 0, 14, 17, 7, canvas), over=OVER)
w.on('body', (0, 5.2, 2.3), (-8, -1, -.4, 16, 2, 9, drab), (-8, 15, -.4, 16, 3, 9, drab), (-8, 1, 6.4, 2, 14, 2, drab), (6, 1, 6.4, 2, 14, 2, drab), over=OVER)
# The shelf the guns stand on, held off the pack by two struts: a round plate, and the ring it turns on.
DECK = 9.2
w.on('body', (0, 7.8, DECK), (-8, -1, -4, 16, 2, 9, drab), (-7, -1, -5, 14, 2, 11, drab), (-5, -2, -4, 10, 1, 8, iron_), over=OVER)
for x in (-6.5, 4.5): w.on('body', (x / 2, 8.8, 6.4), (0, 0, 0, 2, 8, 2, iron_), over=OVER, rot=(24, 0, 0))
# The drum under it, ribbed, with two hoops; and in the middle of it, behind glass, the eye that does the aiming. It weeps oil.
def drum(s):
    c = pick(IRON, 1.9 + s.light + s.r.uniform(-.25, .25))
    if s.face in ('top', 'bottom'): return IRON[1]
    return OLIVE[3 if s.y in (1, 6) else 1] if s.y in (1, 2, 6, 7) else IRON[0] if s.round % 3 == 0 else c
d = w.on('body', (0, 9, 5.8), (-5, 1, 0, 10, 9, 6, drum), (-4, 0, .5, 8, 11, 4, flat(IRON[1])), (-3, 2, 6, 6, 6, 2, brass), over=OVER)
w.paint(d, 2, 'back', 0, 0, ['bBBBbb', 'B.vw.b', 'Bwi#ub', 'bui#wb', 'b.wv.a', 'bb#aaa'], {'B': BRASS[4], 'b': BRASS[2], 'a': BRASS[1], '.': (38, 26, 26), 'w': (196, 184, 156), 'u': (166, 142, 118), 'v': (172, 104, 86), 'i': (150, 104, 34), '#': (9, 7, 9)})
w.paint(d, 0, 'back', 4, 7, ['#', '#'], {'#': (10, 8, 12)})
# Straps.
w.on('body', (0, 0, 0), (-8, 0, -4, 16, 20, 8, lambda s: pick(HIDE, 1.6 + s.r.uniform(-.4, .4)) if s.face in ('front', 'top', 'back') and s.x in (2, 3, 12, 13) else None, {'grow': .35}))
# The belt: out of the drum at its right, down in a loop, and up to the shelf.
for i in range(9):
    t = i / 8; a = math.pi * t
    x, y = -4.3 - 1.0 * math.sin(a), 9.0 + 4.6 * math.sin(a * .5)
    w.on('body', (x, y, 8.6 - 1.6 * t), (-1, -.7, -2.6, 1.5, 1.3, 3.6, brass), (-.9, -.55, 1, 1.3, 1, 1.4, flat((128, 52, 34), 8)), over=OVER, sway=1 + 2 * math.sin(a))

# Nine guns, fanned out. Every third is the heavy kind.
r = random.Random(3)
GUNS = []
for i in range(9):
    row = i % 3
    side = ((i - 4) * 15 + r.uniform(-6, 6)) * .74
    heavy = i % 3 == 1
    x, z = (i - 4) * .95, DECK - .7 + (2 if heavy else .9)
    back = (-9, -11, -16, -19, -21, -22, -17, -12, -8)[i]      # As upright as each can stand and still be clear of a head tipped back: see clear().
    long = (2, 4, 1, 3, 7, 2, 4, 5, 0)[i]
    GUNS.append((x, 7.2, z, back, side, heavy, long))
for i, (x, y, z, back, side, heavy, long) in enumerate(GUNS):
    if heavy:
        a, b = 9, 11 + long
        boxes = [(-2.5, -4, -2.5, 5, 6, 5, drab), (-2, -4 - a, -2, 4, a, 4, spring), (-1.5, -4 - a - b, -1.5, 3, b, 3, tube),
                 (-1.5, -5.6 - a - b, -1.5, 3, 2, 3, burnt), (-2, -7.6 - a - b, -2, 4, 2, 4, cone), (-2.5, -9.6 - a - b, -2.5, 5, 2, 5, cone)]
    else:
        a, b = 10, 8 + long
        boxes = [(-2, -4, -2, 4, 6, 4, drab), (-1.5, -4 - a, -1.5, 3, a, 3, jacket), (-1, -4 - a - b, -1, 2, b, 2, tube), (-1.5, -8 - a - b, -1.5, 3, 5, 3, slotted)]
    w.on('body', (x, y, z), *boxes, over=OVER, rot=(back, 0, side), sway=1.2 + i % 3 * .4, gun=i + 1)
    top, a, b = boxes[-1][1], *((9, 14) if heavy else (7, 10))
    w.on('body', (x, y, z), (-a / 2, top - b, 0, a, b, 1, fire), (-1, top - b, -a / 2, 1, b, a, fire), (-a / 2, top - 1, -a / 2, a, 1, a, star), over=OVER, rot=(back, 0, side), sway=1.2 + i % 3 * .4, gun=i + 1, flash=True)

def clear():
    """How near each gun comes to a head turned and tipped every way it goes, in pixels. Below 0 it's in it."""
    out = []
    for i, p in enumerate(w.pieces):
        if p.get('rot') is None or p['on'] != 'body' or p.get('flash'): continue
        rx, ry, rz = (math.radians(v) for v in p['rot']); worst = (9, 0, 0)
        for b in w.parts[f'p{i}']['boxes']:
            X, Y, Z = b['at']; W, H, D = b['size']
            for fy in [k / 8 for k in range(9)]:
                for fx in (0, .5, 1):
                    for fz in (0, .5, 1):
                        x, y, z = (X + W * fx) / 2, (Y + H * fy) / 2, (Z + D * fz) / 2
                        y, z = y * math.cos(rx) - z * math.sin(rx), y * math.sin(rx) + z * math.cos(rx)
                        x, z = x * math.cos(ry) + z * math.sin(ry), -x * math.sin(ry) + z * math.cos(ry)
                        x, y = x * math.cos(rz) - y * math.sin(rz), x * math.sin(rz) + y * math.cos(rz)
                        x, y, z = x + p['at'][0], y + p['at'][1], z + p['at'][2]
                        for yaw in range(-50, 51, 25):
                            for pitch in range(-90, 91, 15):
                                a, c = math.radians(yaw), math.radians(pitch)   # back into the head's own room
                                u, v_ = x * math.cos(a) - z * math.sin(a), x * math.sin(a) + z * math.cos(a)
                                yy, zz = y * math.cos(c) + v_ * math.sin(c), -y * math.sin(c) + v_ * math.cos(c)
                                g = max(abs(u) - 4.5, abs(yy + 4) - 4.5, abs(zz) - 4.5)
                                if g < worst[0]: worst = (g, yaw, pitch)
        out.append((i, [round(v, 1) for v in worst]))
    return out
