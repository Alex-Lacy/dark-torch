"""Worn at the throat, on the chest and at the hip."""
import math

from sculpt import *
from worn import Worn, band, cord, necklace, open_ended

ROPE = hexes('5a3f26 8b633a b98f58')
GOLD = hexes('5a3a12 a86f1f e0a93a ffe28c fff4c0')
WHITE = hexes('8fa0ae c4cdd6 e4e9ec fbfcf8')
STEEL = hexes('2c333d 4e5966 7a8794 a9b4bd dbe2e6')
IRON = hexes('16191e 2a3037 434c56 66717c 8f9aa3')
CLAY = hexes('5a2c18 8d4b2a b86c42 d59468 ecc096')
BLACK = (6, 5, 9)
HIP, OVER = (-3.4, 11, -2.6), (0, 0, -1)
FLAME = {'a': (160, 104, 30), 'b': (214, 160, 60), 'c': (240, 204, 110)}
flame = ['.b.', '.cb', 'bcb', 'acb', '.a.']


def hung(w, *boxes, at=HIP, long=3, colour=ROPE, **more):
    """At the right hip from a loop of cord."""
    w.on('body', at, (-.5, -long, -.5, 1, long + 1, 1, cloth(colour, folds=.4)), *boxes, over=OVER, sway=9, **more)


# The Albatross: head down, wings folded, and it has been dead a while.
w = Worn('albatross', 1)
necklace(w, ROPE, 6)
w.on('body', (0, 3, -2.7), (-1.5, -1, -.5, 3, 2, 1, flat((217, 146, 44), 14)), (-2.5, 1, -1.5, 5, 6, 3, feathers(WHITE, base=2.6, w=2, h=3)), (-1, 7, -1, 2, 3, 2, feathers(WHITE, base=2.4, w=2, h=3)), (-1.5, 10, -1.5, 3, 3, 3, feathers(WHITE, base=2.8, w=2, h=3)),
     (-.5, 13, -1.6, 1, 3, 1, flat((242, 193, 78), 6)), (-3.5, 2, -1, 1, 9, 3, feathers(hexes('2b3240 3f4a5a 5d6a7b 93a0ae'), w=2, h=3)), (2.5, 2, -1, 1, 9, 3, feathers(hexes('2b3240 3f4a5a 5d6a7b 93a0ae'), w=2, h=3)), over=OVER, sway=6, rot=(3, 0, 5))
w.paint('p1', 3, 'left', 0, 1, ['.#.'], {'#': (24, 24, 30)}); w.paint('p1', 3, 'right', 0, 1, ['.#.'], {'#': (24, 24, 30)})

# The Pilgrim's Badge: its lantern comes alight as it sees camps. Dull, a coal, a small flame, and full, with a little light round it from the flame on.
for step in range(4):
    w, ramp = Worn(f'pilgrims_badge/{step}' if step else 'pilgrims_badge', 2), hexes('20252b 383f47 545e67 727c84 939ca1') if step == 0 else STEEL
    w.on('body', (2.4, 2.4, -2.2), (-1, -2.6, -.6, 2, 1, 1, iron(ramp, base=2)), (-1.5, -2, -1, 3, 1, 1, iron(ramp, base=3)), (-1.5, -1, -1, 3, 3, 1, iron(ramp, base=2.2)), (-2, 2, -1, 4, 1, 1, iron(ramp, base=2)),
         (1.5, 0, -.5, 2, 1, .5, iron(ramp, base=4)), over=OVER, rot=(0, 0, 9))
    if step == 0: w.paint('p0', 2, 'front', 0, 0, ['ggh', 'gwg', 'wgg'], {'g': (34, 40, 47), 'h': (66, 77, 86), 'w': (14, 16, 19)})
    if step == 1: w.paint('p0', 2, 'front', 0, 0, ['ggg', 'gcg', 'cdc'], {'g': (38, 26, 23), 'c': (126, 48, 24), 'd': (240, 128, 48)}, 'd')
    if step == 2: w.paint('p0', 2, 'front', 0, 0, ['.b.', 'bcb', 'bdb'], {'b': (150, 88, 28), 'c': (240, 176, 76), 'd': (255, 226, 150)}, 'cd')
    if step == 3: w.paint('p0', 2, 'front', 0, 0, ['bcb', 'cdc', 'bcb'], {'b': (236, 170, 62), 'c': (252, 208, 104), 'd': (255, 244, 196)}, 'bcd')
    if step > 1:        # The light round it, on a pane of its own just before it.
        def halo(s, most=(0, 0, 46, 84)[step], wide=(0, 0, 3.4, 4.6)[step]):
            away = math.hypot(s.x - s.w / 2 + .5, s.y - s.h / 2 + .5) / wide
            return ((255, 178, 78), round(most * (1 - away) ** 1.4) + 2) if s.face == 'front' and away < .95 else None
        w.on('body', (2.4, 2.4, -2.2), (-5, -4.5, -1.3, 10, 10, 0, halo), over=OVER, rot=(0, 0, 9))

# The Lot, on its cord.
w = Worn('the_lot', 3)
BONE = hexes('7a5c34 a98a57 cdb07c e6d0a0 f8ebc8')
hung(w, (-3, 1, -1.5, 2, 5, 3, horn(BONE, ring=9)), (1, 1, -1.5, 2, 5, 3, horn(BONE, ring=9)), (-1, 2, -1, 2, 3, 2, horn(BONE, ring=9)))
w.paint('p0', 3, 'front', 0, 1, ['r.', '.r'], {'r': (190, 40, 30)})

# The Widow's Cruse, by how full it is.
for k in range(4):
    w = Worn('widows_cruse' + (f'/{k}' if k else ''), 4)
    hung(w, (-1.5, -1, -1.5, 3, 1, 3, wood(hexes('6b5230 8f7a57 c2ac80'))), (-1, 0, -1, 2, 2, 2, clay(CLAY)), (-2.5, 2, -2.5, 5, 5, 5, clay(CLAY, fingers=1)), (-1.5, 7, -1.5, 3, 1, 3, clay(CLAY, base=1)), (2.5, 2, -.5, 1, 3, 1, clay(CLAY, base=1.4)))
    if k: w.paint('p0', 3, 'front', 0, 0, [['.g...'], ['.g...', '.g..g', '.....'], ['.g.g.', '.g.gg', '.G..g', '....G']][k - 1], {'g': (245, 189, 46), 'G': (255, 236, 150)}, 'G')

# Tehom: nothing at all, and no light on it.
w = Worn('tehom', 5)
hung(w, (-3, 0, -2, 6, 8, 4, flat(BLACK)), (-4, 1, -2, 8, 6, 4, flat(BLACK)), (-2, 0, -3, 4, 8, 6, flat(BLACK)), (-3, 1, -3, 6, 6, 6, flat(BLACK)), (-2, 1, -4, 4, 6, 8, flat(BLACK)), (-3, 2, -4, 6, 4, 8, flat(BLACK)), (-4, 2, -3, 8, 4, 6, flat(BLACK)))

# The Black Sun: a flat disc, and a thin ragged rim.
w = Worn('black_sun', 6)
def rim(s):
    return BLACK if s.face in ('front', 'back') and 0 < s.x < s.w - 1 and 0 < s.y < s.h - 1 else lit(flat((206, 200, 214), 26))(s) if s.r.random() < .7 else (70, 64, 84)
hung(w, (-3, 1, -.5, 6, 8, 1, rim), (-4, 2, -.5, 8, 6, 1, rim))
w.paint('p0', 1, 'front', 1, 0, ['.....'], {})

# The Phoenix Feather, always about to catch.
w = Worn('phoenix_feather', 7)
RED = hexes('5c0f12 9a1c18 d4391f f0702a ffb347 ffe9a0')
w.on('body', HIP, (-.5, 0, 0, 1, 3, 1, flat((90, 22, 18), 8)), (-1.5, 3, 0, 3, 5, 1, feathers(RED, base=2, w=3, h=2)), over=OVER, sway=10, rot=(-6, 0, 12))
w.on('body', (-4.2, 15, -2.8), (-2, 0, 0, 4, 4, 1, feathers(RED, base=3, w=3, h=2)), (-1, 4, 0, 3, 2, 1, lit(feathers(RED, base=4.4, w=3, h=2))), over=OVER, sway=13, rot=(-10, 0, 34))
w.on('body', (-5.7, 17, -3), (-1, 0, 0, 3, 3, 1, lit(flat((255, 233, 160), 14))), (1, 2, 0, 2, 2, 1, lit(flat((255, 190, 80), 14))), over=OVER, sway=13, rot=(-12, 0, -18))

# The Peacock Feather, upright.
w = Worn('peacock_feather', 8)
GREEN = hexes('0d3a34 14594a 1f8262 43ad7c 86d8a0')
w.on('body', (-3.9, 9, -2.4), (-.5, -4, 0, 1, 8, 1, flat((46, 110, 84), 10)), (-2.5, -11, 0, 5, 7, 1, feathers(GREEN, base=2.2, w=2, h=2)), (-1.5, -13, 0, 3, 2, 1, feathers(GREEN, base=2.6, w=2, h=2)), over=OVER, sway=5, rot=(0, 0, -9))
w.paint('p0', 1, 'front', 0, 0, ['.ggg.', 'gbbbg', 'gbvbg', 'gbbbg', '.ggg.'], {'g': (226, 176, 70), 'b': (38, 74, 190), 'v': (30, 14, 60)})
w.paint('p0', 1, 'back', 0, 0, ['.ggg.', 'gbbbg', 'gbvbg', 'gbbbg', '.ggg.'], {'g': (226, 176, 70), 'b': (38, 74, 190), 'v': (30, 14, 60)})

# The Sun Disc: the sun half up, and spent.
for name in ('sun_disc', 'sun_disc/spent'):
    w, spent = Worn(name, 9), name.endswith('spent')
    necklace(w, GOLD[1:4], 5)
    def sun(s, spent=spent):
        if spent: return ((200, 40, 24), True) if s.edge and s.face == 'front' and s.y < s.h - 1 else (22, 14, 16)
        return (pick(GOLD, 2 + s.light + 2 * (s.y / max(1, s.h)) + s.r.uniform(-.3, .3)), s.face == 'front' and s.y > s.h * .4)
    w.on('body', (0, 2.9, -2.3), (-2, 0, -1, 4, 1, 1, sun), (-4, 1, -1, 8, 1, 1, sun), (-5, 2, -1, 10, 3, 1, sun), (-5.5, 5, -1.4, 11, 1, 2, metal(GOLD) if not spent else flat((40, 20, 18), 6)), over=OVER, sway=3)

# The Kindler's Light: a coal in a loose cage; and cold.
for name in ('kindlers_light', 'kindlers_light/cold'):
    w, cold = Worn(name, 10), name.endswith('cold')
    necklace(w, GOLD[1:4] if not cold else hexes('4a3a26 6b5538 8a7048'), 6)
    cage = hexes('4a3418 7c5722 b27f2e d8a94a') if not cold else hexes('33291c 4c3e2a 66553a 7d6a4a')
    coal = lit(flat((255, 150, 46), 40)) if not cold else flat((84, 80, 80), 14)
    w.on('body', (0, 3.4, -2.9), (-1.5, 1.5, -1.5, 3, 3, 3, coal), over=OVER, beat=0 if cold else .16)
    w.on('body', (0, 3.4, -2.9), (-1.5, 0, -1.5, 3, 1, 3, metal(cage)), (-2.5, 1, -2.5, 1, 4, 1, metal(cage)), (1.5, 1, -2.5, 1, 4, 1, metal(cage)), (-2.5, 1, 1, 1, 4, 1, metal(cage)), (1.5, 1, 1, 1, 4, 1, metal(cage)), (-1.5, 5, -1.5, 3, 1, 3, metal(cage)), over=OVER, sway=4)

# The Pectoral of Righteousness: white enamel, matte.
w = Worn('pectoral_of_righteousness', 11)
LEATHER = hexes('8a8172 b5aa96 d8cfbd efe8da')
w.on('body', (0, 0, 0), (-8, 0, -4, 16, 9, 8, lambda s: None if s.face in ('top', 'bottom') else pick(LEATHER, 1.8 + s.r.uniform(-.5, .5)) if s.face in ('front', 'back') and s.x in (3, 4, 11, 12) and s.y < 5 or 4 < s.y < 7 else None, {'grow': .3}))
def enamel(s):
    return pick(GOLD, 2.2 + s.light + s.r.uniform(-.4, .4)) if s.edge else pick(hexes('b9b4a8 d6d1c4 e8e4d8 f6f3ea'), 2.3 + s.light + .5 * s.noise(s.X, s.Y, s.Z, 3))
w.on('body', (0, 1.5, -2.2), (-4, 0, -1, 8, 8, 1, enamel), over=OVER)
w.paint('p1', 0, 'front', 2, 1, ['..b..', '..cb.', '.bcb.', '.acb.', '..a..'], FLAME)

# The Belt of Truth: riveted shut.
w = Worn('belt_of_truth', 12)
def belt(s):
    return pick(LEATHER, 2 + s.light - (s.y in (0, s.h - 1)) * 1.1 + .5 * s.noise(s.X, s.Y, s.Z, 4))
band(w, 'body', 9.4, 4, open_ended(belt), .5)
w.on('body', (0, 9.2, -2.5), (-2.5, 0, -1, 5, 5, 1, iron(STEEL, base=2.4)), (-3, 1.5, -1.5, 5, 2, 1, belt), over=OVER)
w.paint('p1', 0, 'front', 1, 1, ['###', '#..', '###'], {'#': (30, 28, 32)}); w.paint('p1', 1, 'front', 0, 0, ['..s..'], {'s': (219, 226, 230)})
w.on('body', (2.6, 9.4, -2.36), (-1.5, 0, 0, 3, 4, 0.01, lambda s: None), over=OVER)
w.paint('p2', 0, 'front', 0, 0, ['.b.', '.cb', 'bcb', '.a.'], FLAME)

# The Devourer: the belt plate is a mouth; fed.
for name in ('devourer', 'devourer/fed'):
    w, fed = Worn(name, 13), name.endswith('fed')
    DARK = hexes('12161f 1f2733 303c4c 49596c 6c8095')
    band(w, 'body', 9.8, 3, open_ended(iron(DARK, base=1.2)), .45)
    big = 1 if fed else 0
    throat = lit(flat((58, 120, 210), 24)) if fed else flat((8, 10, 18), 3)
    w.on('body', (0, 10.2, -2.6), (-4 - big, -2 - big, -1 - big, 8 + 2 * big, 2, 2 + big, iron(DARK, base=2)), (-4 - big, 2 + big, -1 - big, 8 + 2 * big, 2, 2 + big, iron(DARK, base=1.7)), (-3 - big, -big, 0, 6 + 2 * big, 2 + 2 * big, 1, throat), over=OVER, beat=.1 if fed else 0)
    t = {'t': (222, 214, 192), 'u': (170, 158, 132)}
    w.on('body', (0, 10.2, -3.3 - big / 2), (-4 - big, 0 - big, 0, 8 + 2 * big, 2 + 2 * big, .01, lambda s: None), over=OVER, beat=.1 if fed else 0)
    w.paint('p2', 0, 'front', 0, 0, ['t.t.ut.t', 'u.t.t.u.'] if not fed else ['t.tt.u.t.t', 't..t...t.u', '..........'[:10], 'u.t.t..t.t'], t)

# The Canary: singing, and not.
for name in ('canary', 'canary/asleep'):
    w, asleep = Worn(name, 14), name.endswith('asleep')
    BARS = hexes('17191d 2b2f35 474d55 6a727b')
    bars = lambda s: None if s.face in ('front', 'back', 'left', 'right') and s.x % 2 and s.y not in (0, s.h - 1) else pick(BARS, 1.6 + s.light + s.r.uniform(-.5, .5))
    hung(w, (-1.5, 0, -1.5, 3, 1, 3, iron(BARS)), (-2.5, 1, -2.5, 5, 6, 5, bars), (-3, 7, -3, 6, 1, 6, iron(BARS, base=1.4)), colour=BARS)
    Y = hexes('b98a14 e6b820 ffe04a fff3a0')
    if asleep: w.on('body', (HIP[0], HIP[1] + 2.2, HIP[2]), (-1, 0, -1, 2, 2, 2, feathers(Y, base=1, w=2, h=2)), over=OVER, sway=9, rot=(24, 0, 10))
    else: w.on('body', (HIP[0], HIP[1] + 1.4, HIP[2]), (-1, 0, -1, 2, 3, 2, feathers(Y, base=2, w=2, h=2)), (-.5, .5, -2, 1, 1, 1, flat((236, 130, 40))), over=OVER, sway=9)

# The Full Quiver: one arrow, always.
w = Worn('full_quiver', 15)
RUSSET = hexes('3f1d10 6b3319 964a24 bd6c38 dd9a60')
w.on('body', (-4.3, 9.6, 0), (-1.5, 0, -1.5, 3, 9, 3, cloth(RUSSET, folds=.5)), (-2, 0, -2, 4, 1, 4, metal(GOLD)), (-2, 7, -2, 4, 1, 4, cloth(RUSSET, base=1)), (-.5, -4, -.5, 1, 4, 1, wood(hexes('8a6a3c c0995a'))), (-1.5, -4, -.5, 3, 3, 1, feathers(GOLD, base=3, w=3, h=3)), over=(-1, 0, 0), rot=(26, 0, 6), sway=4)

# The Tide Stone, half full.
w = Worn('tide_stone', 16)
SEA = hexes('0c1524 14233a 203552 32506f 527490')
hung(w, (-3, 1, -1, 6, 2, 2, stone(SEA, base=2)), (-3, 5, -1, 6, 2, 2, stone(SEA, base=1.6)), (-3, 3, -1, 2, 2, 2, stone(SEA, base=2)), (1, 3, -1, 2, 2, 2, stone(SEA, base=1.6)), (-1, 4, -.5, 2, 1, 1, lit(flat((130, 214, 236), 10))))

# The Silver Swarm: "Silver, live."
w = Worn('silver_swarm', 17)
dust = lambda s: (pick(hexes('8c98a8 c0cad6 eef4f8'), 1 + s.r.uniform(-1.2, 1.4)), s.r.random() < .25) if s.noise(s.X, s.Y, s.Z, 2) > -.1 else (96, 120, 134)
hung(w, (-1, -1, -1, 2, 1, 2, wood(hexes('6b5230 8f7a57'))), (-1.5, 0, -1.5, 3, 7, 3, dust), (-2, 7, -2, 4, 1, 4, iron(STEEL)), colour=IRON)
w.on('body', (HIP[0] - 1.2, HIP[1] + .4, HIP[2] - .6), (-2, 0, 0, 3, 4, .01, flat((222, 210, 176), 8)), over=OVER, sway=14, rot=(0, 0, 14))
w.paint('p1', 0, 'front', 0, 0, ['...', '###', '##.', '...'], {'#': (60, 50, 46)})

# The Iron Road: rails and sleepers round the waist.
w = Worn('iron_road', 18)
RUST = hexes('4a2414 71381e 97502a')
def rails(s):
    if s.y in (0, 3): return pick(IRON, 2.6 + s.r.uniform(-.7, .7) - (s.y == 3) * .8)
    return pick(hexes('3a2718 5b3f27 7c5a3a'), 1 + s.r.uniform(-.6, .6)) if s.round % 3 == 1 else None
band(w, 'body', 9.4, 4, open_ended(rails), .6)
w.on('body', (0, 9.1, -2.7), (-2.5, 0, -1, 5, 5, 1, iron(IRON, base=2.6, rust=RUST)), over=OVER)
w.paint('p1', 0, 'front', 1, 1, ['###', '#.#', '###'], {'#': (14, 14, 18)})

# The Golden Chain: twice about the waist, and an end hanging.
w = Worn('golden_chain', 19)
links = lambda s: None if (s.round + s.y // 3) % 4 == 3 and s.y % 3 != 1 else pick(GOLD, 2.2 - (s.y % 3) * .7 + s.r.uniform(-.5, .5)) if s.y % 3 != 1 or (s.round % 4) in (0, 2) else (70, 42, 14)
band(w, 'body', 8.8, 6, open_ended(links), .7)
for i in range(3): w.on('body', (2.6, 11.4 + i * 1.5, -2.7), (-1, 0, -.5, 2 if i % 2 else 3, 3, 1, metal(GOLD, base=2)), over=OVER, sway=6 + 4 * i, rot=(0, 90 * (i % 2), 0))

# Saturn's Hourglass: lead at both ends, and pale sand still running, on the left of the belt.
w = Worn('saturns_hourglass', 40)
LEAD = hexes('252d38 3d4858 5c6a7c 8494a6')
w.on('body', (0, 10.4, 0), (-8, 0, -4, 16, 2, 8, open_ended(cloth(hexes('20242c 343a46 4c5462'), folds=.4)), {'grow': .4}), over=(0, 0, -.4))
GLASS = lambda s: (222, 170, 96) if s.y >= s.h - 2 else (150, 178, 196) if s.edge else (206, 224, 234)
w.on('body', (3.6, 10.8, -2.9), (-2.5, 0, -2, 5, 1, 4, iron(LEAD, base=2)), (-2.5, 9, -2, 5, 1, 4, iron(LEAD, base=2)), (-1.5, 1, -1, 3, 3, 2, GLASS), (-.5, 4, -.5, 1, 2, 1, flat((236, 190, 112), 8)), (-1.5, 6, -1, 3, 3, 2, GLASS),
     *[(x, 1, z, 1, 8, 1, iron(LEAD, base=2.4)) for x, z in ((-2.5, -2), (1.5, -2), (-2.5, 1), (1.5, 1))], over=OVER, sway=6, rot=(0, 0, -5))
