"""What stands in the King of Tithes' hall: the Tithe Coffer, the stones of his throne, the windows round it, the rack of lightning rods, and the bread and
wine. Writes their models and the pictures they need. Run from the repository root: python3 tools/draw_throne_hall.py (tools/abyss_assets.py points the blocks at them)."""
import json
import math
from pathlib import Path
from random import Random

from PIL import Image

RES = Path('src/main/resources/assets/darktorch')
AT = 'darktorch:block/abyss/'
SIDES = ('north', 'south', 'east', 'west')
FACES = SIDES + ('up', 'down')


def ramp(text):
    return [tuple(bytes.fromhex(c)) for c in text.split()]


WHITE = ramp('8593a6 9dabba b3bfca c6d0d8 d5dde2 e3e9eb f1f4f3')
GOLD = ramp('6b4420 956337 c39350 e6bd74 f7da95 fff2c2')
STORM = ramp('0b1a30 10264a 183a63 235180 3c78a8')
BOLT = ramp('239ec2 62deef d4fbff')
CRUST = ramp('6b3a18 8f5423 b5752f d39a4b ebc37c f8e4b4')
LINEN = ramp('a9b6c6 c8d2dc e4eaee f6f8f7')


def paint(name, at):
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            c = at(x, y)
            if c:
                im.putpixel((x, y), (*c, 255))
    im.save(RES / f'textures/block/abyss/{name}.png')


def write(name, textures, elements, **more):
    first = next(iter(textures.values()))
    data = {'parent': 'minecraft:block/block', 'textures': {'particle': first, **textures}, 'elements': elements, **more}
    (RES / f'models/block/abyss/{name}.json').write_text(json.dumps(data, indent=1) + '\n')


def box(a, b, side, top=None, faces=FACES, glow=0, turn=None, **uv):
    """A box, its pictures laid on by where it stands unless uv names a face's own corner of the picture."""
    out = {'from': list(a), 'to': list(b), 'faces': {f: {'texture': '#' + (top or side if f in ('up', 'down') else side), **({'uv': uv[f]} if f in uv else {})} for f in faces}}
    if glow:
        out['light_emission'] = glow
    if turn:
        out['rotation'] = {'origin': [(a[0] + b[0]) / 2, a[1], (a[2] + b[2]) / 2], 'axis': 'y', 'angle': turn}
    return out


def brushed(seed, base=2.6):
    """Old gold, rubbed along its length."""
    r = Random(seed)
    streak = [r.choice((-0.6, 0, 0, 0.6)) for _ in range(16)]
    grain = [[r.choice((0, 0, 0, 0.7, -0.7)) for _ in range(16)] for _ in range(16)]
    return lambda x, y: GOLD[max(1, min(4, round(base + streak[y] + grain[y][x])))]


paint('tithe_gold', brushed(4))
paint('tithe_gold_lit', lambda x, y: GOLD[min(5, 3 + (x * 5 + y * 3) % 7 // 3)])


# ---- The Coffer ----

def plaque(lit):
    """On its front, ten coins stacked four, three, two and one. The tenth is the bright one."""
    def at(x, y):
        row = min(3, y // 3)
        left = 6 - row * 2
        cell, inside = divmod(x - left, 4)
        if y < 12 and 0 <= cell <= row and inside < 3 and x >= left:
            k = 5 - inside - y % 3 if row == 0 else 3 - (inside + y % 3) // 2
            return GOLD[min(5, max(4 if lit else 1, k + lit))]
        return GOLD[2] if lit and (x + y) % 3 == 0 else STORM[1 + (x * 3 + y * 5) % 7 // 5]
    return at


for name, lit in (('tithe_coffer', 0), ('tithe_coffer_lit', 1)):
    paint(name + '_front', plaque(lit))
    glow = 15 if lit else 0
    e = [box((1, 0, 1), (15, 1.5, 15), 'marble'), box((1.8, 1.5, 1.8), (14.2, 2.5, 14.2), 'gold'),
         box((2.6, 2.5, 3), (13.4, 9, 13), 'marble', faces=SIDES),
         box((1.5, 9, 1.8), (14.5, 10.2, 14.2), 'gold', glow=glow),
         box((2.2, 10.2, 2.6), (13.8, 11.4, 13.4), 'marble'), box((3.6, 11.4, 4), (12.4, 12.2, 12), 'marble'),
         # the slot, between two lips
         box((4.5, 12.2, 6.3), (11.5, 13.2, 7.4), 'gold', glow=glow), box((4.5, 12.2, 8.6), (11.5, 13.2, 9.7), 'gold', glow=glow),
         box((3.7, 12.2, 6.3), (4.5, 13.2, 9.7), 'gold', glow=glow), box((11.5, 12.2, 6.3), (12.3, 13.2, 9.7), 'gold', glow=glow),
         box((4.5, 12.2, 7.4), (11.5, 12.4, 8.6), 'light' if lit else 'dark', faces=('up',), glow=glow),
         # the hand and the coin, set in the front
         box((4, 2.8, 2.4), (12, 8.8, 3), 'gold', faces=('up', 'down', 'east', 'west')),
         box((4, 2.8, 2.4), (12, 8.8, 3), 'front', faces=('north',), glow=glow, north=[0, 0, 16, 12])]
    for x in (1.8, 12):
        for z in (2.1, 11.7):
            e += [box((x, 2.5, z), (x + 2.2, 9, z + 2.2), 'gold'), box((x + 0.3, 10.2, z + 0.3), (x + 1.9, 12, z + 1.9), 'gold'), box((x + 0.2, 12, z + 0.2), (x + 2, 13.8, z + 2), 'gold', glow=glow, turn=45)]
    # straps over the lid, and ribs on the back and sides
    e += [box((2, 10.2, 7), (14, 11.7, 9), 'gold'), box((6.9, 2.5, 12.8), (9.1, 9, 13.5), 'gold'), box((2.1, 2.5, 6.9), (2.8, 9, 9.1), 'gold'), box((13.2, 2.5, 6.9), (13.9, 9, 9.1), 'gold')]
    write(name, {'marble': AT + 'smooth_palace_marble', 'gold': AT + ('tithe_gold_lit' if lit else 'tithe_gold'), 'front': AT + name + '_front', 'dark': AT + 'storm_palace_marble', 'light': AT + 'tithe_gold_lit'}, e)


# ---- The throne ----

def capital(x, y):
    """The head of a pillar: a gold collar, and leaves curling out over it."""
    if y < 3:
        return WHITE[(6, 5, 2)[y]]
    if y in (11, 12, 13):
        return GOLD[(4, 3, 1)[y - 11]]
    if y > 13:
        return WHITE[[5, 6, 4, 2][x % 4]]
    a = abs(x % 8 - 3.5)
    if y == 3:
        return GOLD[4] if a < 3 else STORM[1]
    return GOLD[3 if a < .6 else 2] if a < 1 + (10 - y) * 0.4 and a > (9 - y) * .3 - .9 else GOLD[4] if abs(a - 1 - (10 - y) * 0.4) < .5 else WHITE[2 if a > 2 else 3]


paint('throne_capital', capital)
cube = lambda name, side, top: write(name, {'side': side, 'top': top}, [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#side' if f in SIDES else '#top', 'cullface': f} for f in FACES}}])
MARBLE = AT + 'polished_palace_marble'
cube('throne_marble', MARBLE, MARBLE)
for piece in ('gilded', 'crowned', 'storm', 'bolt'):
    cube('throne_' + piece, AT + piece + '_palace_marble', MARBLE)
# The bolt itself shows in the dark. It lights nothing.
bolt = Image.open(RES / 'textures/block/abyss/bolt_palace_marble.png').convert('RGBA')
paint('bolt_palace_marble_glow', lambda x, y: bolt.getpixel((x, y))[:3] if bolt.getpixel((x, y))[:3] in BOLT else None)
write('throne_bolt', {'side': AT + 'bolt_palace_marble', 'top': MARBLE, 'glow': AT + 'bolt_palace_marble_glow'}, [
    {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {f: {'texture': '#side' if f in SIDES else '#top', 'cullface': f} for f in FACES}},
    {'from': [-.02, 0, -.02], 'to': [16.02, 16, 16.02], 'light_emission': 15, 'shade': False, 'faces': {f: {'texture': '#glow', 'uv': [0, 0, 16, 16], 'cullface': f} for f in SIDES}}])
cube('throne_pillar', AT + 'palace_marble_pillar', AT + 'palace_marble_pillar_top')
cube('throne_capital', AT + 'throne_capital', AT + 'palace_marble_pillar_top')
write('throne_point', {'marble': AT + 'smooth_palace_marble', 'gold': AT + 'tithe_gold'}, [
    box((0, 0, 0), (16, 3, 16), 'marble'), box((1.5, 3, 1.5), (14.5, 4.5, 14.5), 'gold'), box((3, 4.5, 3), (13, 8, 13), 'marble'), box((4.5, 8, 4.5), (11.5, 9, 11.5), 'gold'),
    box((5.5, 9, 5.5), (10.5, 13, 10.5), 'marble'), box((6.5, 13, 6.5), (9.5, 14, 9.5), 'gold'), box((6, 14, 6), (10, 18, 10), 'gold', turn=45), box((7, 18, 7), (9, 20, 9), 'gold')])


# ---- The windows: a drop of rain in leaded glass, and the storm behind it ----

def glass(lit):
    r = Random(8)
    spark = [[r.random() for _ in range(16)] for _ in range(16)]
    fall = {2: 8, 3: 8, 4: 7, 5: 7, 6: 8, 7: 9, 8: 8, 9: 7, 10: 7, 11: 8, 12: 8, 13: 7}

    def at(x, y):
        dx = abs(x - 7.5)
        # a pointed arch, cut in the stone
        if y < 7 and dx > 1 + math.sqrt(max(0, (y - 1.2) * 4.6)):
            return WHITE[5 if dx > 2 + math.sqrt(max(0, (y - 1.2) * 4.6)) else 1]
        if dx > 5:
            return WHITE[1]
        lead = dx == 2.5 and y > 6 or (y + int(dx)) % 6 == 0
        if lit:
            if x == fall.get(y):
                return BOLT[2]
            if x - 1 == fall.get(y):
                return BOLT[1]
            return GOLD[2] if lead else GOLD[max(3, min(5, round(5.4 - math.hypot(dx, y - 8) * .32 + spark[y][x] * .8 - .4)))]
        return WHITE[0] if lead else STORM[1 + (spark[y][x] > .7) + (y < 6)]
    return at


for name, lit in (('hall_window', 0), ('hall_window_lit', 1)):
    paint(name, glass(lit))
    e = [box((2, 2, 2), (14, 14, 14), 'glass', faces=SIDES, glow=15 if lit else 0, **{f: [2, 2, 14, 14] for f in SIDES}),
         box((0, 0, 0), (16, 2, 16), 'marble'), box((0, 14, 0), (16, 16, 16), 'marble')]
    for x in (0, 13.5):
        for z in (0, 13.5):
            e.append(box((x, 2, z), (x + 2.5, 14, z + 2.5), 'marble', faces=SIDES))
    write(name, {'marble': AT + 'smooth_palace_marble', 'glass': AT + name}, e)


# ---- The rack: a stepped stone with six sockets, and the rods that stand in them ----

ROD = 'minecraft:block/lightning_rod'
for n in range(7):
    e = [box((0, 0, 2), (16, 3, 14), 'marble'), box((0, 3, 8), (16, 7, 14), 'marble'), box((0, 1.2, 1.7), (16, 2, 2), 'gold', faces=('north', 'up', 'down')), box((0, 5.2, 7.7), (16, 6, 8), 'gold', faces=('north', 'up', 'down'))]
    for k in range(6):
        x, y, z = (3, 8, 13)[k % 3], (3, 7)[k // 3], (5, 11)[k // 3]
        e += [box((x - 2, y, z - 2), (x + 2, y + .8, z + 2), 'gold'), box((x - 1.2, y + .8, z - 1.2), (x + 1.2, y + .82, z + 1.2), 'dark', faces=('up',))]
        if k < n:
            e += [{'from': [x - 1, y, z - 1], 'to': [x + 1, y + 10, z + 1], 'faces': {f: {'texture': '#rod', 'uv': [0, 4, 2, 14]} for f in SIDES}},
                  {'from': [x - 2, y + 10, z - 2], 'to': [x + 2, y + 14, z + 2], 'faces': {f: {'texture': '#rod', 'uv': [0, 0, 4, 4]} for f in FACES}}]
    write(f'rod_rack_{n}', {'marble': AT + 'smooth_palace_marble', 'gold': AT + 'tithe_gold', 'dark': AT + 'storm_palace_marble', 'rod': ROD}, e)


# ---- Bread and wine ----

def cloth(x, y):
    d = min(x - 1, y - 1, 14 - x, 14 - y)
    if d < 0:
        return LINEN[1]
    return STORM[4] if d == 1 else LINEN[1 if (x * 2 + y) % 9 == 0 else 3 if (x + y * 3) % 5 else 2]


def loaf(x, y):
    """Its top: a round, floured, and cut across twice."""
    if abs(x - y) < 1 or abs(x + y - 15) < 1:
        return CRUST[5]
    if abs(x - y) == 1 or abs(x + y - 15) == 1:
        return CRUST[1]
    r = Random(x * 17 + y * 5)
    return CRUST[max(1, min(4, round(3.6 - math.hypot(x - 7.5, y - 7.5) * .28 + r.choice((-.5, 0, .5)))))]


paint('bread_cloth', cloth)
paint('bread_crust', lambda x, y: CRUST[max(0, min(3, round(3 - (y % 8) * .35 + Random(x * 13 + y * 7).choice((-.6, 0, .6)))))])
paint('bread_top', loaf)
paint('wine', lambda x, y: ramp('3c0a18 5e1022 8a1c30 c04a50')[3 if (x, y) in ((6, 6), (7, 6)) else 1 + (x * 3 + y) % 5 // 3])
bread = [box((1, 0, 1), (15, .4, 15), 'cloth'), box((2.2, .4, 4.2), (9.8, 1, 11.8), 'gold')]
for low, high, half in ((1, 3, 3.4), (3, 4.2, 2.8), (4.2, 4.8, 1.9)):
    for turn in (0, 45):
        lift = .02 if turn else 0
        bread.append(box((6 - half, low, 8 - half), (6 + half, high + lift, 8 + half), 'crust', 'top', glow=8, turn=turn, faces=SIDES + ('up',),
                         up=[8 - half * 2, 8 - half * 2, 8 + half * 2, 8 + half * 2]))
for low, high, half in ((.4, 1, 1.5), (1, 1.5, 1), (1.5, 3, .5), (3, 3.6, 1.1), (3.6, 4.2, 1.6), (4.2, 6.6, 1.9)):
    bread.append(box((12.2 - half, low, 6 - half), (12.2 + half, high, 6 + half), 'gold', glow=8))
bread.append(box((10.9, 6.6, 4.7), (13.5, 6.62, 7.3), 'wine', faces=('up',), glow=6, up=[4, 4, 9, 9]))
write('bread_and_wine', {'cloth': AT + 'bread_cloth', 'gold': AT + 'tithe_gold', 'crust': AT + 'bread_crust', 'top': AT + 'bread_top', 'wine': AT + 'wine'}, bread)
